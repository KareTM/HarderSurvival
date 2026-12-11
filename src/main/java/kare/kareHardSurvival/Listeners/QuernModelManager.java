package kare.kareHardSurvival.Listeners;

import com.jeff_media.customblockdata.CustomBlockData;
import kare.kareHardSurvival.GUI.QuernGUI;
import kare.kareHardSurvival.Helpers.InventoryHelpers;
import kare.kareHardSurvival.Helpers.FlagHelper;
import kare.kareHardSurvival.Helpers.ModelHelper;
import kare.kareHardSurvival.Helpers.Quern.QuernRecipes;
import org.bukkit.Bukkit;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.entity.Shulker;
import org.bukkit.event.Cancellable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPhysicsEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.world.EntitiesLoadEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Transformation;
import org.bukkit.util.Vector;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

// a turn is 4 quarter steps with intermediate models, resets to rest on load
public class QuernModelManager implements Listener {
    private static final int STEP_TICKS = 5;
    private static final int STEPS = 4;
    private static final int TURN_DEGREES = 90;
    private static final int[] FRAME_TICKS = {0, 1, 2, 4};
    private static final NamespacedKey[] FRAME_MODELS = {
            ModelHelper.quern, ModelHelper.quernQuarter, ModelHelper.quernHalf, ModelHelper.quernThreeQuarter
    };
    private static final NamespacedKey[] IRON_FRAME_MODELS = {
            ModelHelper.ironQuern, ModelHelper.ironQuernQuarter, ModelHelper.ironQuernHalf, ModelHelper.ironQuernThreeQuarter
    };
    private static final int IRON_CAPACITY = 3;
    private static final float IRON_VOLUME = 0.4f;

    private static final Vector OFFSET = new Vector(0, -0.375, 0);
    private static final Vector3f SCALE = new Vector3f(0.2501f);

    private static final Map<Block, BukkitTask> running = new HashMap<>();
    private static Plugin plugin;

    public QuernModelManager(Plugin plugin) {
        QuernModelManager.plugin = plugin;
    }

    public static void attach(Block block, CustomBlockData cbd) {
        ItemDisplay display = ModelHelper.createDisplay(block, framesFor(FlagHelper.hasFlag(cbd, FlagHelper.flagIronQuern))[0], new Quaternionf(), OFFSET, SCALE);
        display.getPersistentDataContainer().set(FlagHelper.flagQuernModel, PersistentDataType.BOOLEAN, true);
        FlagHelper.setUUIDValue(cbd, FlagHelper.flagModelDisplayUUID, display.getUniqueId());

        // riding the display lifts the shulker above the slab
        Shulker hitbox1 = display.getWorld().spawn(display.getLocation(), Shulker.class, shulker -> {
            shulker.setPersistent(true);
            shulker.setRemoveWhenFarAway(false);
            shulker.setSilent(true);
            shulker.setAI(false);
            shulker.setInvulnerable(true);
            shulker.setGravity(false);
            shulker.setColor(DyeColor.LIGHT_GRAY);
            shulker.getAttribute(Attribute.SCALE).setBaseValue(0.25);
            shulker.getPersistentDataContainer().set(FlagHelper.flagQuernHitbox, PersistentDataType.INTEGER_ARRAY, new int[]{block.getX(), block.getY(), block.getZ()});
        });
        Shulker hitbox2 = display.getWorld().spawn(display.getLocation(), Shulker.class, shulker -> {
            shulker.setPersistent(true);
            shulker.setRemoveWhenFarAway(false);
            shulker.setSilent(true);
            shulker.setAI(false);
            shulker.setInvulnerable(true);
            shulker.setGravity(false);
            shulker.setColor(DyeColor.LIGHT_GRAY);
            shulker.getAttribute(Attribute.SCALE).setBaseValue(0.33);
            shulker.getPersistentDataContainer().set(FlagHelper.flagQuernHitbox, PersistentDataType.INTEGER_ARRAY, new int[]{block.getX(), block.getY(), block.getZ()});
        });

        display.addPassenger(hitbox1);
        hitbox1.addPassenger(hitbox2);
    }

    // passengers stay behind when the vehicle goes
    public static void removeHitbox(CustomBlockData cbd) {
        if (!FlagHelper.hasUUIDValue(cbd, FlagHelper.flagModelDisplayUUID)) return;

        Entity display = Bukkit.getEntity(FlagHelper.getUUIDValue(cbd, FlagHelper.flagModelDisplayUUID));
        if (display == null) return;

        for (Entity passenger : List.copyOf(display.getPassengers())) {
            if (isHitbox(passenger)) {
                if (!passenger.getPassengers().isEmpty())
                    passenger.getPassengers().forEach(Entity::remove);
                passenger.remove();
            }
        }
    }

    public static void use(Player p, Block block, CustomBlockData cbd, Cancellable event, EquipmentSlot hand) {
        ModelHelper.refreshLight(block, cbd);

        if (!p.isSneaking()) {
            event.setCancelled(true);
            if (!isGrinding(block)) QuernGUI.getGUI(block).open(p);
        } else if (hand == EquipmentSlot.HAND && InventoryHelpers.getMainhand(p).isEmpty()) {
            event.setCancelled(true);
            startGrind(block, cbd);
        }
    }

    public static boolean startGrind(Block block, CustomBlockData cbd) {
        boolean iron = FlagHelper.hasFlag(cbd, FlagHelper.flagIronQuern);
        return grind(block, cbd, () -> finishGrind(block, iron));
    }

    private static void finishGrind(Block block, boolean iron) {
        var GUI = QuernGUI.getGUI(block);
        var input = GUI.getSlot();
        if (input == null || input.isEmpty()) return;
        if (FlagHelper.hasFlag(input, FlagHelper.flagPlaceholder)) return;

        var recipe = QuernRecipes.getRecipeByInput(input);
        if (recipe == null) return;
        var mult = QuernRecipes.getSim(input, recipe, iron ? IRON_CAPACITY : 1);
        if (mult == 0) return;

        var drop = QuernRecipes.getRecipeOutput(recipe, mult);
        block.getWorld().dropItem(block.getLocation().toCenterLocation().add(0, 0.75, 0), drop);
        GUI.subtractSlot(recipe.in_num * mult);
    }

    public static boolean isGrinding(Block block) {
        return running.containsKey(block);
    }

    // false if already turning
    public static boolean grind(Block block, CustomBlockData cbd, Runnable onFinished) {
        if (running.containsKey(block) || !FlagHelper.hasUUIDValue(cbd, FlagHelper.flagModelDisplayUUID)) return false;

        UUID id = FlagHelper.getUUIDValue(cbd, FlagHelper.flagModelDisplayUUID);
        boolean iron = FlagHelper.hasFlag(cbd, FlagHelper.flagIronQuern);
        NamespacedKey[] frames = framesFor(iron);
        int[] tick = {0};
        BukkitTask task = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            if (!(Bukkit.getEntity(id) instanceof ItemDisplay display) || !display.isValid()) {
                cancel(block);
                return;
            }

            int t = tick[0]++;
            if (t >= STEP_TICKS * STEPS) {
                rest(display, iron);
                cancel(block);
                block.getWorld().spawnParticle(Particle.SMOKE, block.getLocation().add(0.5, 0.75, 0.5), 10, 0.15, 0.05, 0.15, 0.01);
                onFinished.run();
                return;
            }

            int step = t / STEP_TICKS;
            int offset = t % STEP_TICKS;
            for (int frame = 0; frame < FRAME_TICKS.length; frame++) {
                if (FRAME_TICKS[frame] == offset) pose(display, frames[frame], TURN_DEGREES * step);
            }
        }, 0L, 1L);
        running.put(block, task);
        QuernGUI.closeFor(block);
        block.getWorld().playSound(block.getLocation().toCenterLocation(), Sound.BLOCK_GRINDSTONE_USE, SoundCategory.BLOCKS, iron ? IRON_VOLUME : 1f, 0.5f);
        return true;
    }

    public static void cancel(Block block) {
        BukkitTask task = running.remove(block);
        if (task != null) task.cancel();
    }

    @EventHandler
    public void onEntitiesLoad(EntitiesLoadEvent event) {
        for (Entity entity : event.getEntities()) {
            if (entity instanceof ItemDisplay display
                    && display.getPersistentDataContainer().has(FlagHelper.flagQuernModel, PersistentDataType.BOOLEAN)) {
                if (isQuern(display.getLocation().getBlock())) {
                    rest(display, isIron(display.getLocation().getBlock()));
                    display.setBrightness(ModelHelper.getBlockBrightness(display.getLocation().getBlock()));
                } else {
                    removeWithPassengers(display);
                }
            } else if (isHitbox(entity) && quernBlockOf(entity) == null) {
                removeWithPassengers(entity);
            }
        }
    }

    // a slab isn't a redstone component, watch physics, rising edge
    @EventHandler(ignoreCancelled = true)
    public void onPhysics(BlockPhysicsEvent event) {
        Block block = event.getBlock();
        if (block.getType() != Material.SMOOTH_STONE_SLAB) return;

        var cbd = new CustomBlockData(block, plugin);
        if (!FlagHelper.hasFlag(cbd, FlagHelper.flagIronQuern)) return;

        boolean powered = block.isBlockIndirectlyPowered();
        if (powered == FlagHelper.hasFlag(cbd, FlagHelper.flagQuernPowered)) return;

        if (powered) {
            FlagHelper.setFlag(cbd, FlagHelper.flagQuernPowered, true);
            startGrind(block, cbd);
        } else {
            FlagHelper.removeFlag(cbd, FlagHelper.flagQuernPowered);
        }
    }

    @EventHandler
    public void onInteractHitbox(PlayerInteractEntityEvent event) {
        if (!isHitbox(event.getRightClicked())) return;

        event.setCancelled(true);
        Block block = quernBlockOf(event.getRightClicked());
        if (block == null) {
            event.getRightClicked().remove();
            return;
        }
        use(event.getPlayer(), block, new CustomBlockData(block, plugin), event, event.getHand());
    }

    // creative hits invulnerable mobs, cancel the event
    @EventHandler
    public void onDamageHitbox(EntityDamageEvent event) {
        if (isHitbox(event.getEntity())) event.setCancelled(true);
    }

    private static boolean isHitbox(Entity entity) {
        return entity instanceof Shulker
                && entity.getPersistentDataContainer().has(FlagHelper.flagQuernHitbox, PersistentDataType.INTEGER_ARRAY);
    }

    private static Block quernBlockOf(Entity hitbox) {
        int[] key = hitbox.getPersistentDataContainer().get(FlagHelper.flagQuernHitbox, PersistentDataType.INTEGER_ARRAY);
        if (key == null) return null;

        Block block = hitbox.getWorld().getBlockAt(key[0], key[1], key[2]);
        return isQuern(block) ? block : null;
    }

    // commands can remove blocks silently, check the flag
    private static boolean isQuern(Block block) {
        return block.getType() == Material.SMOOTH_STONE_SLAB
                && FlagHelper.hasFlag(new CustomBlockData(block, plugin), FlagHelper.flagQuern);
    }

    private static void removeWithPassengers(Entity entity) {
        for (Entity passenger : List.copyOf(entity.getPassengers())) removeWithPassengers(passenger);
        entity.remove();
    }

    private static NamespacedKey[] framesFor(boolean iron) {
        return iron ? IRON_FRAME_MODELS : FRAME_MODELS;
    }

    private static boolean isIron(Block block) {
        return FlagHelper.hasFlag(new CustomBlockData(block, plugin), FlagHelper.flagIronQuern);
    }

    private static void rest(ItemDisplay display, boolean iron) {
        pose(display, framesFor(iron)[0], 0);
    }

    private static void pose(ItemDisplay display, NamespacedKey model, int degrees) {
        ModelHelper.setModel(display, model);

        Transformation current = display.getTransformation();
        display.setTransformation(new Transformation(current.getTranslation(),
                new Quaternionf().rotationY((float) Math.toRadians(degrees)), current.getScale(), current.getRightRotation()));
    }
}
