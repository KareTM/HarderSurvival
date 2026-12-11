package kare.kareHardSurvival.Listeners;

import com.jeff_media.customblockdata.CustomBlockData;
import kare.kareHardSurvival.Helpers.FlagHelper;
import kare.kareHardSurvival.Helpers.ModelHelper;
import kare.kareHardSurvival.Helpers.PackConfig;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.block.data.Directional;
import org.bukkit.block.data.Lightable;
import org.bukkit.entity.Display;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.FurnaceBurnEvent;
import org.bukkit.event.world.EntitiesLoadEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class FurnaceModelManager implements Listener {
    private static final int CHECK_TICKS = 10;
    private static final int LIT_BLOCK_LIGHT = 15;

    private record Models(NamespacedKey tier, NamespacedKey off, NamespacedKey on) {}

    private static final Map<NamespacedKey, Models> MODELS = new LinkedHashMap<>();

    static {
        register(FlagHelper.flagFurnaceTier1, ModelHelper.terracottaFurnace, ModelHelper.terracottaFurnaceOn);
        register(FlagHelper.flagFurnaceTier2, ModelHelper.copperFurnace, ModelHelper.copperFurnaceOn);
        register(FlagHelper.flagFurnaceTier3, ModelHelper.ironFurnace, ModelHelper.ironFurnaceOn);
        register(FlagHelper.flagFurnaceTier3Alt, ModelHelper.copperOven, ModelHelper.copperOvenOn);
        register(FlagHelper.flagFurnaceTier4, ModelHelper.blastOven, ModelHelper.blastOvenOn);
    }

    private final Plugin plugin;
    private final Set<UUID> lit = new HashSet<>();
    private BukkitTask task;

    public FurnaceModelManager(Plugin plugin) {
        this.plugin = plugin;
    }

    private static void register(NamespacedKey tier, NamespacedKey off, NamespacedKey on) {
        MODELS.put(tier, new Models(tier, off, on));
    }

    public static void attach(Block block, ItemStack tool, CustomBlockData cbd) {
        if (!PackConfig.enabled()) return;

        for (Models models : MODELS.values()) {
            if (!FlagHelper.hasFlag(tool, models.tier())) continue;

            var facing = ((Directional) block.getBlockData()).getFacing();
            ItemDisplay display = ModelHelper.createDisplay(block, models.off(), ModelHelper.rotationFrom(facing));
            display.getPersistentDataContainer().set(FlagHelper.flagFurnaceModel, PersistentDataType.STRING, models.tier().toString());
            FlagHelper.setUUIDValue(cbd, FlagHelper.flagModelDisplayUUID, display.getUniqueId());
            return;
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBurn(FurnaceBurnEvent event) {
        Block block = event.getBlock();
        var cbd = new CustomBlockData(block, plugin);
        if (!FlagHelper.hasUUIDValue(cbd, FlagHelper.flagModelDisplayUUID)) return;

        var id = FlagHelper.getUUIDValue(cbd, FlagHelper.flagModelDisplayUUID);
        if (!(block.getWorld().getEntity(id) instanceof ItemDisplay display)) return;

        Models models = modelsOf(display);
        if (models == null) return;

        refreshModel(display, models, block, true);
        watch(id);
    }

    @EventHandler
    public void onEntitiesLoad(EntitiesLoadEvent event) {
        for (Entity entity : event.getEntities()) {
            if (entity instanceof ItemDisplay display) reconcile(display);
        }
    }

    private void reconcile(ItemDisplay display) {
        Models models = modelsOf(display);
        if (models == null) return;

        Block block = display.getLocation().getBlock();
        if (!(block.getBlockData() instanceof Lightable furnace)) {
            display.remove();
            return;
        }

        refreshModel(display, models, block, furnace.isLit());
        if (furnace.isLit()) watch(display.getUniqueId());
    }

    private void watch(UUID display) {
        lit.add(display);
        if (task == null) task = Bukkit.getScheduler().runTaskTimer(plugin, this::check, CHECK_TICKS, CHECK_TICKS);
    }

    private void check() {
        for (Iterator<UUID> it = lit.iterator(); it.hasNext(); ) {
            if (!stillLit(Bukkit.getEntity(it.next()))) it.remove();
        }

        if (lit.isEmpty()) {
            task.cancel();
            task = null;
        }
    }

    private boolean stillLit(Entity entity) {
        if (!(entity instanceof ItemDisplay display) || !display.isValid()) return false;

        Models models = modelsOf(display);
        if (models == null) return false;

        Block block = display.getLocation().getBlock();
        if (!(block.getBlockData() instanceof Lightable furnace)) {
            display.remove();
            return false;
        }
        if (furnace.isLit()) return true;

        refreshModel(display, models, block, false);
        return false;
    }

    private static Models modelsOf(ItemDisplay display) {
        String tier = display.getPersistentDataContainer().get(FlagHelper.flagFurnaceModel, PersistentDataType.STRING);
        NamespacedKey key = tier == null ? null : NamespacedKey.fromString(tier);
        return key == null ? null : MODELS.get(key);
    }

    private static void refreshModel(ItemDisplay display, Models models, Block block, boolean isLit) {
        ModelHelper.setModel(display, isLit ? models.on() : models.off());

        Display.Brightness surroundings = ModelHelper.getBlockBrightness(block.getLocation(), false);
        display.setBrightness(isLit
                ? new Display.Brightness(Math.max(surroundings.getBlockLight(), LIT_BLOCK_LIGHT), surroundings.getSkyLight())
                : surroundings);
    }
}
