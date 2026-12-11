package kare.kareHardSurvival.Helpers.Prospecting;

import org.bukkit.Material;

import java.util.Map;

public final class Prospector {

    private Prospector() {}

    public enum OreGroup {
        COAL,
        CUPROUS,
        FERROUS,
        PRECIOUS,
        RARE,
        GEODE
    }

    private static final Map<Material, OreGroup> ORE_MAP = Map.ofEntries(
            Map.entry(Material.COAL_ORE, OreGroup.COAL),
            Map.entry(Material.DEEPSLATE_COAL_ORE, OreGroup.COAL),

            Map.entry(Material.COPPER_ORE, OreGroup.CUPROUS),
            Map.entry(Material.DEEPSLATE_COPPER_ORE, OreGroup.CUPROUS),
            Map.entry(Material.RAW_COPPER_BLOCK, OreGroup.CUPROUS),

            Map.entry(Material.IRON_ORE, OreGroup.FERROUS),
            Map.entry(Material.DEEPSLATE_IRON_ORE, OreGroup.FERROUS),
            Map.entry(Material.RAW_IRON_BLOCK, OreGroup.FERROUS),

            Map.entry(Material.GOLD_ORE, OreGroup.PRECIOUS),
            Map.entry(Material.DEEPSLATE_GOLD_ORE, OreGroup.PRECIOUS),
            Map.entry(Material.DIAMOND_ORE, OreGroup.PRECIOUS),
            Map.entry(Material.DEEPSLATE_DIAMOND_ORE, OreGroup.PRECIOUS),

            Map.entry(Material.EMERALD_ORE, OreGroup.RARE),
            Map.entry(Material.DEEPSLATE_EMERALD_ORE, OreGroup.RARE),
            Map.entry(Material.ANCIENT_DEBRIS, OreGroup.RARE),

            Map.entry(Material.AMETHYST_BLOCK, OreGroup.GEODE),
            Map.entry(Material.BUDDING_AMETHYST, OreGroup.GEODE),
            Map.entry(Material.AMETHYST_CLUSTER, OreGroup.GEODE),
            Map.entry(Material.LARGE_AMETHYST_BUD, OreGroup.GEODE),
            Map.entry(Material.MEDIUM_AMETHYST_BUD, OreGroup.GEODE),
            Map.entry(Material.SMALL_AMETHYST_BUD, OreGroup.GEODE),
            Map.entry(Material.CALCITE, OreGroup.GEODE)
    );

    public static OreGroup groupOf(Material material) {
        return ORE_MAP.get(material);
    }

    public enum Strength {
        NONE,
        FAINT,
        MODERATE,
        STRONG
    }

    public enum RelativeHint {
        FORWARD,
        BACKWARD,
        LEFT,
        RIGHT,
        UP,
        DOWN,
        AROUND
    }

    // distance is -1 when hidden
    public record ProspectResult(OreGroup oreGroup, Strength strength, RelativeHint hint, int distance) {}

    static double forwardOffset(double dx, double dz, double yawRad) {
        return -dx * Math.sin(yawRad) + dz * Math.cos(yawRad);
    }

    static double rightOffset(double dx, double dz, double yawRad) {
        return -dx * Math.cos(yawRad) - dz * Math.sin(yawRad);
    }
}
