package kare.kareHardSurvival.helve;

import com.jeff_media.customblockdata.CustomBlockData;
import kare.kareHardSurvival.KareHardSurvival;
import kare.kareHardSurvival.forge.ForgeBlock;
import kare.kareHardSurvival.forge.ForgeRecipes;
import kare.kareHardSurvival.pack.ModelHelper;
import kare.kareHardSurvival.pack.PackConfig;
import kare.kareHardSurvival.util.FlagHelper;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.FaceAttachable;
import org.bukkit.block.data.type.Grindstone;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPhysicsEvent;
import org.bukkit.event.block.BlockPistonExtendEvent;
import org.bukkit.event.block.BlockPistonRetractEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.bukkit.util.Vector;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HelveManager implements Listener {
    private static final int PISTON_REACH = 13;
    private static final Plugin plugin = KareHardSurvival.get();

    public static void place(BlockPlaceEvent event) {
        Player p = event.getPlayer();
        Block head = event.getBlockPlaced();
        Block forge = head.getRelative(BlockFace.DOWN);
        if (!FlagHelper.hasFlag(new CustomBlockData(forge, plugin), FlagHelper.flagForge)) {
            deny(event, "The helve hammer goes on top of a forge");
            return;
        }

        BlockFace toward = ModelHelper.towardsPlayer(p);
        Block base = head.getRelative(toward.getOppositeFace());
        if (!base.getType().isAir() && !base.isReplaceable()) {
            deny(event, "Not enough space behind for the helve hammer");
            return;
        }

        base.setType(Material.IRON_BLOCK, false);
        Grindstone data = (Grindstone) Material.GRINDSTONE.createBlockData();
        data.setAttachedFace(FaceAttachable.AttachedFace.WALL);
        data.setFacing(toward);
        head.setBlockData(data, false);

        link(head, base, FlagHelper.flagHelveHead);
        link(base, head, FlagHelper.flagHelveBase);
        if (PackConfig.enabled()) {
            headModel(head, toward);
            baseModel(base, toward);
        }
    }

    private static void deny(BlockPlaceEvent event, String message) {
        event.setCancelled(true);
        event.getPlayer().sendActionBar(Component.text(message).color(NamedTextColor.RED));
    }

    private static void link(Block block, Block partner, org.bukkit.NamespacedKey role) {
        var cbd = new CustomBlockData(block, plugin);
        FlagHelper.setFlag(cbd, role, true);
        cbd.set(FlagHelper.flagHelvePartner, PersistentDataType.INTEGER_ARRAY, new int[]{partner.getX(), partner.getY(), partner.getZ()});
    }

    private static void headModel(Block block, BlockFace toward) {
        var facing = ModelHelper.rotationFrom(toward);
        // nudge tuned facing east, turned along with the model
        var nudge = new Quaternionf(facing).mul(ModelHelper.rotationFrom(BlockFace.EAST).invert()).transform(new Vector3f(-0.015625f, -0.0625f, 0));
        var display = ModelHelper.createDisplay(block, ModelHelper.helveHead, facing, new Vector(nudge.x, nudge.y, nudge.z), new Vector3f(0.25005f));
        FlagHelper.setUUIDValue(new CustomBlockData(block, plugin), FlagHelper.flagModelDisplayUUID, display.getUniqueId());
    }

    private static void baseModel(Block block, BlockFace toward) {
        var display = ModelHelper.createDisplay(block, ModelHelper.helveBase, ModelHelper.rotationFrom(toward));
        FlagHelper.setUUIDValue(new CustomBlockData(block, plugin), FlagHelper.flagModelDisplayUUID, display.getUniqueId());
    }

    public static Block headOf(Block block, CustomBlockData cbd) {
        if (FlagHelper.hasFlag(cbd, FlagHelper.flagHelveHead)) return block;
        if (!FlagHelper.hasFlag(cbd, FlagHelper.flagHelveBase)) return null;
        return partnerOf(block, cbd);
    }

    public static Block partnerOf(Block block, CustomBlockData cbd) {
        int[] at = cbd.get(FlagHelper.flagHelvePartner, PersistentDataType.INTEGER_ARRAY);
        return at == null ? null : block.getWorld().getBlockAt(at[0], at[1], at[2]);
    }

    // rising edge only, a held signal is one action
    @EventHandler(ignoreCancelled = true)
    public void onPhysics(BlockPhysicsEvent event) {
        Block block = event.getBlock();
        Material type = block.getType();
        if (type != Material.GRINDSTONE && type != Material.IRON_BLOCK) return;

        var cbd = new CustomBlockData(block, plugin);
        Block head = headOf(block, cbd);
        if (head == null) return;
        var headData = head.equals(block) ? cbd : new CustomBlockData(head, plugin);
        Block base = partnerOf(head, headData);
        if (base == null) return;

        boolean powered = head.isBlockIndirectlyPowered() || base.isBlockIndirectlyPowered();
        if (powered == FlagHelper.hasFlag(headData, FlagHelper.flagHelvePower)) return;

        if (powered) {
            FlagHelper.setFlag(headData, FlagHelper.flagHelvePower, true);
            pulse(head, headData);
        } else {
            FlagHelper.removeFlag(headData, FlagHelper.flagHelvePower);
        }
    }

    private static final int STRIKE_DELAY = 5;
    private static final int FINISH_DELAY = 10;

    // server tick each head may strike again, pulses before it are ignored
    private final Map<Block, Integer> readyAt = new HashMap<>();

    private void pulse(Block head, CustomBlockData headData) {
        int now = Bukkit.getCurrentTick();
        if (now < readyAt.getOrDefault(head, 0)) return;

        Block forge = head.getRelative(BlockFace.DOWN);
        if (!FlagHelper.hasFlag(new CustomBlockData(forge, plugin), FlagHelper.flagForge)) return;

        HelveGUI gui = HelveGUI.getGUI(head);
        var tup = gui.getTup();
        var input = gui.getInput();
        ForgeRecipes.ForgeRecipe recipe = ForgeRecipes.helveRecipeFor(input);
        if (tup == null || tup.isEmpty() || recipe == null) return;
        if (input.getAmount() < recipe.itemsRequirement.get(0).getAmount()) return;
        if (ForgeRecipes.requiresIronForge(recipe) && !ForgeBlock.isIron(forge)) return;
        if (!gui.canStore(recipe.output)) return;

        String recipeKey = recipe.key.getKey();
        int done = recipeKey.equals(headData.get(FlagHelper.flagHelveRecipe, PersistentDataType.STRING))
                ? headData.getOrDefault(FlagHelper.flagHelveProgress, PersistentDataType.INTEGER, 0) : 0;
        done++;

        var at = head.getLocation().toCenterLocation();
        boolean last = done >= ForgeRecipes.actionsFor(recipe, ForgeRecipes.getTupReduction(tup));
        readyAt.put(head, now + (last ? FINISH_DELAY : STRIKE_DELAY));
        if (last) {
            head.getWorld().playSound(at, Sound.BLOCK_ANVIL_USE, SoundCategory.BLOCKS, 0.6f, 1.0f);
            head.getWorld().spawnParticle(Particle.ELECTRIC_SPARK, at, 15, 0.3, 0.2, 0.3, 0.1);
        } else {
            head.getWorld().playSound(at, Sound.BLOCK_ANVIL_PLACE, SoundCategory.BLOCKS, 0.4f, 1.2f);
            head.getWorld().spawnParticle(Particle.CRIT, at, 10, 0.5, 0.2, 0.5, 0.5);
        }
        gui.wear();
        // wear() saved through its own handle, reread it
        headData = new CustomBlockData(head, plugin);

        if (!last) {
            headData.set(FlagHelper.flagHelveRecipe, PersistentDataType.STRING, recipeKey);
            headData.set(FlagHelper.flagHelveProgress, PersistentDataType.INTEGER, done);
            gui.showInputLore();
            return;
        }

        headData.remove(FlagHelper.flagHelveRecipe);
        headData.remove(FlagHelper.flagHelveProgress);
        gui.consumeInput(recipe.itemsRequirement.get(0).getAmount());
        gui.showInputLore();
        gui.addOutput(recipe.output);
    }

    // a piston destroys without listing the block, check the whole line
    @EventHandler(ignoreCancelled = true)
    public void onPistonExtend(BlockPistonExtendEvent event) {
        if (movesHelve(event.getBlocks())) {
            event.setCancelled(true);
            return;
        }

        Block cursor = event.getBlock();
        for (int i = 0; i < PISTON_REACH; i++) {
            cursor = cursor.getRelative(event.getDirection());
            if (cursor.getType().isAir()) return;
            if (isHelve(cursor)) {
                event.setCancelled(true);
                return;
            }
        }
    }

    // the wither breaks blocks without an explosion
    @EventHandler(ignoreCancelled = true)
    public void onEntityChangeBlock(EntityChangeBlockEvent event) {
        if (event.getEntityType() != EntityType.WITHER) return;

        Block block = event.getBlock();
        var cbd = new CustomBlockData(block, plugin);
        if (headOf(block, cbd) != null) HelveBlock.dismantle(block, cbd);
    }

    @EventHandler(ignoreCancelled = true)
    public void onPistonRetract(BlockPistonRetractEvent event) {
        if (movesHelve(event.getBlocks())) event.setCancelled(true);
    }

    private boolean movesHelve(List<Block> blocks) {
        for (Block block : blocks) {
            if (isHelve(block)) return true;
        }
        return false;
    }

    private static boolean isHelve(Block block) {
        if (block.getType() != Material.GRINDSTONE && block.getType() != Material.IRON_BLOCK) return false;

        var cbd = new CustomBlockData(block, plugin);
        return FlagHelper.hasFlag(cbd, FlagHelper.flagHelveHead) || FlagHelper.hasFlag(cbd, FlagHelper.flagHelveBase);
    }
}
