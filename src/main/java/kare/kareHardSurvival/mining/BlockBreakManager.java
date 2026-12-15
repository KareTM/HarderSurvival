package kare.kareHardSurvival.mining;

import com.jeff_media.customblockdata.CustomBlockData;
import io.papermc.paper.datacomponent.DataComponentTypes;
import kare.kareHardSurvival.KareHardSurvival;
import kare.kareHardSurvival.advancement.AdvancementManager;
import kare.kareHardSurvival.block.CustomBlocks;
import kare.kareHardSurvival.forge.ForgeBlock;
import kare.kareHardSurvival.furnace.FurnaceBlock;
import kare.kareHardSurvival.helve.HelveBlock;
import kare.kareHardSurvival.item.ItemManager;
import kare.kareHardSurvival.quern.QuernBlock;
import kare.kareHardSurvival.recipe.RecipeKeyList;
import kare.kareHardSurvival.util.FlagHelper;
import kare.kareHardSurvival.util.InventoryHelpers;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.type.Campfire;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockDropItemEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Stream;

public class BlockBreakManager implements Listener {
    static final Plugin plugin = KareHardSurvival.get();
    TreeStripper ts;

    public BlockBreakManager() {
        ts = new TreeStripper();
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent e) {
        var p = e.getPlayer();
        var tool = InventoryHelpers.getMainhand(p);
        var block = e.getBlock();

        if (Tag.LOGS.getValues().contains(block.getType())) {
            if (!FlagHelper.hasFlag(tool, FlagHelper.flagAxe)
                    && !Tag.ITEMS_AXES.getValues().contains(tool.getType())) {
                e.setCancelled(true);
                AdvancementManager.NoLog.grant(p);
                if (tool.isEmpty())
                    p.damage(1);
            } else if (FlagHelper.hasFlag(tool, FlagHelper.flagAxe) || p.isSneaking()) {
                e.setDropItems(false);
                ts.onBlockBreak(p, e);
            }
        }

        var bd = new CustomBlockData(block, plugin);
        carveTable(e, bd, tool, block);
        cutGrass(p, block, tool);
        campfire(e, block, tool, p);
        FurnaceBlock.dismantle(block, bd);
        forge(e, bd, block);
        quern(e, bd, block);
        helve(e, bd, block);
    }

    private static void forge(BlockBreakEvent e, CustomBlockData bd, Block block) {
        if (FlagHelper.hasFlag(bd, FlagHelper.flagForge)) {
            e.setDropItems(false);
            ForgeBlock.dismantle(block, bd, e.getPlayer());
        }
    }

    private static void helve(BlockBreakEvent e, CustomBlockData bd, Block block) {
        if (FlagHelper.hasFlag(bd, FlagHelper.flagHelveHead) || FlagHelper.hasFlag(bd, FlagHelper.flagHelveBase)) {
            e.setDropItems(false);
            HelveBlock.dismantle(block, bd);
        }
    }

    private static void quern(BlockBreakEvent e, CustomBlockData bd, Block block) {
        if (FlagHelper.hasFlag(bd, FlagHelper.flagQuern)) {
            e.setDropItems(false);
            QuernBlock.dismantle(block, bd);
        }
    }

    private static void campfire(BlockBreakEvent e, Block block, ItemStack tool, Player p) {
        if (block.getType().equals(Material.CAMPFIRE)) {
            if (!FlagHelper.hasFlag(tool, FlagHelper.flagAxe) && tool.getType().equals(Material.FLINT)) {
                Campfire campfire = (Campfire) block.getBlockData();
                if (!campfire.isLit()) {
                    e.setCancelled(true);
                    campfire.setLit(true);
                    block.setBlockData(campfire);
                    AdvancementManager.Campfire.grant(p);

                    p.playSound(block.getLocation(), Sound.ITEM_FIRECHARGE_USE, 1f, 1f);
                }
            }
        }
    }

    private static void cutGrass(Player p, Block block, ItemStack tool) {
        var type = block.getType();
        if (type == Material.SHORT_GRASS || type == Material.TALL_GRASS || type == Material.FERN || type == Material.LARGE_FERN) {
            if (FlagHelper.hasFlag(tool, FlagHelper.flagGrass)) {
                InventoryHelpers.damageTool(p, tool);

                if (Math.random() < 0.5) {
                    var count = 1;
                    // ferns count as large grass
                    if (type != Material.SHORT_GRASS) {
                        count = 2;
                    }

                    var item = ItemStack.of(Material.SHORT_GRASS, count);
                    block.getWorld().dropItemNaturally(block.getLocation().toCenterLocation(), item);

                    AdvancementManager.Grass.grant(p);
                    p.discoverRecipe(RecipeKeyList.twine);
                }
            }
        }
    }

    private static void carveTable(BlockBreakEvent e, CustomBlockData bd, ItemStack tool, Block block) {
        if (FlagHelper.hasByteValue(bd, FlagHelper.flagRequiresCarving)) {
            if (FlagHelper.hasFlag(tool, FlagHelper.flagCarvingTool)) {
                var carvesLeft = FlagHelper.getByteValue(bd, FlagHelper.flagRequiresCarving);
                InventoryHelpers.damageTool(e.getPlayer(), tool);
                e.setCancelled(true);
                if (carvesLeft > 0) {
                    Particle.CLOUD.builder().location(block.getLocation().toCenterLocation()).
                            offset(0.33, 0.33, 0.33).count(15).speed(0.05).
                            receivers(32, true).spawn();
                    FlagHelper.setByteValue(bd, FlagHelper.flagRequiresCarving, carvesLeft - 1);
                    AdvancementManager.Carving.incrementProgression(e.getPlayer());
                } else {
                    Particle.BLOCK.builder().data(block.getBlockData()).location(block.getLocation().toCenterLocation()).
                            offset(0.5, 0.5, 0.5).count(10).
                            receivers(32, true).spawn();
                    FlagHelper.removeFlag(bd, FlagHelper.flagRequiresCarving);
                    AdvancementManager.Carving.grant(e.getPlayer());
                    CustomBlocks.clearModel(bd, block);
                }
            } else {
                e.setDropItems(false);
                CustomBlocks.uncarvedTable(block, bd);
            }
        }
    }

    @EventHandler
    public void onBlockDropItem(BlockDropItemEvent e) {
        var p = e.getPlayer();
        var tool = InventoryHelpers.getMainhand(p);
        furnaceCheck(e);
        stickObtain(e, tool);
        handaxeObtain(e, tool, p);
        flintObtain(e, tool);
        var silk = tool.getEnchantmentLevel(Enchantment.SILK_TOUCH);
        if (silk == 0) {
            oreDrops(e, tool);
        }
    }

    // the plugin's furnaces drop through CustomBlocks, so the vanilla furnace item is removed
    private static void furnaceCheck(BlockDropItemEvent e) {
        var furnaceNames = Stream.of(ItemManager.createFurnace(), ItemManager.createFurnaceCopper(),
                ItemManager.createWroughtIronBlastFurnace(), ItemManager.createCopperOven(), ItemManager.createBlastOven())
                .map(item -> item.getData(DataComponentTypes.CUSTOM_NAME)).toList();
        var toRemove = new ArrayList<Item>();

        for (var item : e.getItems()) {
            if (item.getItemStack().getType() != Material.FURNACE && item.getItemStack().getType() != Material.BLAST_FURNACE)
                continue;
            var name = item.getItemStack().getData(DataComponentTypes.CUSTOM_NAME);
            if (name != null && furnaceNames.contains(name)) toRemove.add(item);
        }

        if (e.getItems().size() == toRemove.size()) {
            e.getItems().clear();
        } else {
            e.getItems().removeAll(toRemove);
        }
    }

    private record Range(NamespacedKey pickTier, int min, int max) {
    }

    private record OreDrop(Set<Material> ores, Material drop, List<Range> ranges) {
    }

    // the first range whose pick tier the tool has applies, the one without a tier covers everything else
    private static final List<OreDrop> ORE_DROPS = List.of(
            new OreDrop(Set.of(Material.COPPER_ORE, Material.DEEPSLATE_COPPER_ORE), Material.RAW_COPPER, List.of(
                    new Range(FlagHelper.flagPickTier1, 1, 2),
                    new Range(FlagHelper.flagPickTier2, 3, 5),
                    new Range(null, 9, 12))),
            new OreDrop(Set.of(Material.COAL_ORE, Material.DEEPSLATE_COAL_ORE), Material.COAL, List.of(
                    new Range(FlagHelper.flagPickTier1, 1, 1),
                    new Range(FlagHelper.flagPickTier2, 2, 3),
                    new Range(FlagHelper.flagPickTier3, 3, 5),
                    new Range(null, 4, 6))),
            new OreDrop(Set.of(Material.IRON_ORE, Material.DEEPSLATE_IRON_ORE), Material.RAW_IRON, List.of(
                    new Range(FlagHelper.flagPickTier1, 0, 0),
                    new Range(FlagHelper.flagPickTier2, 0, 0),
                    new Range(FlagHelper.flagPickTier3, 1, 2),
                    new Range(FlagHelper.flagPickTier4, 3, 5),
                    new Range(null, 9, 12))));

    private static void oreDrops(BlockDropItemEvent e, ItemStack tool) {
        var block = e.getBlockState();
        for (OreDrop ore : ORE_DROPS) {
            if (e.getItems().isEmpty()) return;
            if (!ore.ores().contains(block.getType())) continue;

            e.getItems().clear();
            Range range = ore.ranges().stream()
                    .filter(r -> r.pickTier() == null || FlagHelper.hasFlag(tool, r.pickTier()))
                    .findFirst().orElseThrow();
            int fortune = tool.getEnchantmentLevel(Enchantment.FORTUNE);
            int amount = applyFortune(ThreadLocalRandom.current().nextInt(range.min(), range.max() + 1), fortune);
            block.getWorld().dropItemNaturally(block.getLocation().toCenterLocation(), new ItemStack(ore.drop(), amount));
        }
    }

    private static void flintObtain(BlockDropItemEvent e, ItemStack tool) {
        var block = e.getBlockState();
        if ((block.getType() == Material.COBBLESTONE || block.getType() == Material.STONE)
                && FlagHelper.hasFlag(tool, FlagHelper.flagFlint)) {
            var item = e.getBlock().getWorld().spawn(exposedSpawnPoint(e.getBlock(), e.getPlayer()), Item.class,
                    i -> i.setItemStack(ItemStack.of(Material.FLINT)));

            e.getItems().add(item);

            if (block.getType() == Material.STONE) {
                e.getBlock().setType(Material.COBBLESTONE);
            }

            var p = e.getPlayer();
            AdvancementManager.Flint.grant(p);
            p.discoverRecipe(RecipeKeyList.flintAxeSimple);
            p.discoverRecipe(RecipeKeyList.flintKnifeSimple);
        }
    }

    private static void handaxeObtain(BlockDropItemEvent e, ItemStack tool, Player p) {
        if (e.getBlockState().getType() == Material.STONE && tool.isEmpty()) {
            var item = e.getBlock().getWorld().spawn(exposedSpawnPoint(e.getBlock(), p), Item.class,
                    i -> i.setItemStack(ItemManager.createHandaxe()));
            e.getItems().add(item);

            e.getBlock().setType(Material.COBBLESTONE);
            p.damage(1);

            AdvancementManager.Handaxe.grant(p);
        }
    }

    private static final double BARE_HAND_STICK_CHANCE = 0.10;

    private static void dropStick(BlockDropItemEvent e) {
        ItemStack stick = ItemStack.of(Material.STICK);
        var item = e.getBlock().getWorld().spawn(exposedSpawnPoint(e.getBlock(), e.getPlayer()), Item.class, i -> i.setItemStack(stick));
        e.getItems().add(item);
    }

    private static void stickObtain(BlockDropItemEvent e, ItemStack tool) {
        if (Tag.LEAVES.getValues().contains(e.getBlockState().getType())) {
            if (!FlagHelper.hasFlag(tool, FlagHelper.flagSticks)) {
                e.getItems().removeIf(item -> item.getItemStack().getType() == Material.STICK);
                if (tool.isEmpty() && Math.random() < BARE_HAND_STICK_CHANCE) dropStick(e);
            } else {
                boolean found = false;
                for (var item : e.getItems()) {
                    if (item.getItemStack().getType() == Material.STICK) {
                        found = true;
                        break;
                    }
                }

                if (!found) dropStick(e);

                AdvancementManager.Sticks.grant(e.getPlayer());
            }
        }
    }

    // drop on the open side facing the player
    private static Location exposedSpawnPoint(Block block, Player player) {
        Location center = block.getLocation().toCenterLocation();
        var toPlayer = player.getEyeLocation().toVector().subtract(center.toVector());

        BlockFace best = null;
        double bestScore = Double.NEGATIVE_INFINITY;
        for (BlockFace face : new BlockFace[]{BlockFace.UP, BlockFace.DOWN, BlockFace.NORTH, BlockFace.SOUTH, BlockFace.EAST, BlockFace.WEST}) {
            if (!block.getRelative(face).isPassable()) continue;

            double score = face.getDirection().dot(toPlayer);
            if (score > bestScore) {
                best = face;
                bestScore = score;
            }
        }
        return best == null ? center : center.add(best.getDirection().multiply(0.7));
    }

    private static int applyFortune(int base, int level) {
        if (level <= 0) return base;

        int total = level + 2;
        int roll = ThreadLocalRandom.current().nextInt(total);

        if (roll <= 1) {
            return base; // no bonus
        }

        // roll 2..L+1 multiplies the drop, 0 and 1 give nothing extra
        return base * roll;
    }
}
