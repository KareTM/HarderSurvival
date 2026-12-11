package kare.kareHardSurvival.Helpers.Prospecting;

import kare.kareHardSurvival.Helpers.FlagHelper;
import kare.kareHardSurvival.Helpers.InventoryHelpers;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Display;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Transformation;
import org.bukkit.util.Vector;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

// glowing so it shows through rock, only for the viewer
public final class ProspectPreview {
    private static final Plugin plugin = Bukkit.getServer().getPluginManager().getPlugin("KareHardSurvival");
    private static final Map<UUID, Preview> active = new HashMap<>();

    private static final int DURATION_TICKS = 200;
    private static final int CHECK_TICKS = 10;
    private static final int REACH = 5;
    private static final float THICKNESS = 0.07f;

    private static final BlockData BAR = Material.WHITE_CONCRETE.createBlockData();
    private static final BlockData MARKER = Material.GLASS.createBlockData();
    private static final Color BOX_COLOR = Color.fromRGB(255, 170, 0);

    private record Preview(List<Display> displays, BukkitTask task) {}

    private ProspectPreview() {}

    public static void show(Player p) {
        UUID uuid = p.getUniqueId();
        clear(uuid);

        int radius = ProspectSettings.of(InventoryHelpers.getMainhand(p)).radius();
        Block anchor = p.getTargetBlockExact(REACH);
        if (anchor == null) anchor = p.getLocation().getBlock();

        List<Display> displays = new ArrayList<>();
        drawBox(p, anchor, radius, displays);
        int side = radius * 2 + 1;
        p.sendActionBar(Component.text("Prospecting area: " + side + "x" + side + "x" + side + " around the marked block", NamedTextColor.GOLD));

        World world = p.getWorld();
        int[] elapsed = {0};
        BukkitTask task = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            elapsed[0] += CHECK_TICKS;
            boolean holding = FlagHelper.hasFlag(InventoryHelpers.getMainhand(p), FlagHelper.flagProspect);
            if (!p.isOnline() || p.getWorld() != world || !holding || elapsed[0] >= DURATION_TICKS) clear(uuid);
        }, CHECK_TICKS, CHECK_TICKS);
        active.put(uuid, new Preview(displays, task));
    }

    public static void clearAll() {
        for (UUID uuid : List.copyOf(active.keySet())) clear(uuid);
    }

    private static void clear(UUID uuid) {
        Preview preview = active.remove(uuid);
        if (preview == null) return;

        preview.task().cancel();
        preview.displays().forEach(Display::remove);
    }

    private static void drawBox(Player p, Block target, int r, List<Display> out) {
        double[] xs = {target.getX() - r, target.getX() + r + 1};
        double[] ys = {target.getY() - r, target.getY() + r + 1};
        double[] zs = {target.getZ() - r, target.getZ() + r + 1};

        for (double y : ys) for (double z : zs) bar(p, out, new Vector(xs[0], y, z), new Vector(xs[1], y, z));
        for (double x : xs) for (double z : zs) bar(p, out, new Vector(x, ys[0], z), new Vector(x, ys[1], z));
        for (double x : xs) for (double y : ys) bar(p, out, new Vector(x, y, zs[0]), new Vector(x, y, zs[1]));

        Transformation slightlyLarger = new Transformation(
                new Vector3f(-0.02f, -0.02f, -0.02f), new Quaternionf(), new Vector3f(1.04f), new Quaternionf());
        spawn(p, out, target.getLocation(), Color.WHITE, MARKER, slightlyLarger);
    }

    // unit cube stretched along +Z, then rotated
    private static void bar(Player viewer, List<Display> out, Vector from, Vector to) {
        Vector delta = to.clone().subtract(from);
        double length = delta.length();
        if (length < 0.01) return;

        Vector3f direction = new Vector3f((float) (delta.getX() / length), (float) (delta.getY() / length), (float) (delta.getZ() / length));
        Quaternionf rotation = new Quaternionf().rotationTo(new Vector3f(0, 0, 1), direction);
        Vector3f offset = new Vector3f(-THICKNESS / 2, -THICKNESS / 2, 0).rotate(rotation);

        spawn(viewer, out, from.toLocation(viewer.getWorld()), BOX_COLOR, BAR,
                new Transformation(offset, rotation, new Vector3f(THICKNESS, THICKNESS, (float) length), new Quaternionf()));
    }

    private static void spawn(Player viewer, List<Display> out, Location at, Color glow, BlockData block, Transformation transformation) {
        World world = at.getWorld();
        if (!world.isChunkLoaded(at.getBlockX() >> 4, at.getBlockZ() >> 4)) return;

        BlockDisplay display = world.spawn(at, BlockDisplay.class, d -> {
            d.setPersistent(false);
            d.setVisibleByDefault(false);
            d.setBlock(block);
            d.setTransformation(transformation);
            d.setBrightness(new Display.Brightness(15, 15));
            d.setViewRange(2f);
            d.setGlowing(true);
            d.setGlowColorOverride(glow);
        });
        viewer.showEntity(plugin, display);
        out.add(display);
    }
}
