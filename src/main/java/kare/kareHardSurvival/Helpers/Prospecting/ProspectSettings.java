package kare.kareHardSurvival.Helpers.Prospecting;

import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;

public record ProspectSettings(ProspectTier tier, int radius, int stride, int cooldownTicks, int resultLimit, int lineTicks,
                               int preciseRadius) {
    private static final int BASE_RESULTS = 3;
    private static final int BASE_LINE_TICKS = 50;
    private static final int FORTUNE_LINE_TICKS = 30;
    private static final int FAR_SIGHT_RADIUS = 4;
    private static final int PRECISE_RADIUS = 8;
    private static final int SILK_STRIDE = 2;
    private static final int[] EFFICIENCY_PERCENT = {0, 5, 10, 15, 20, 25};

    public String cooldownText() {
        return ProspectTier.seconds(cooldownTicks);
    }

    public static ProspectSettings of(ItemStack tool) {
        ProspectTier tier = ProspectTier.of(tool);

        int efficiency = Math.min(tool.getEnchantmentLevel(Enchantment.EFFICIENCY), EFFICIENCY_PERCENT.length - 1);
        int cooldown = (int) Math.round(tier.cooldownTicks * (100 - EFFICIENCY_PERCENT[efficiency]) / 100.0);

        int fortune = tool.getEnchantmentLevel(Enchantment.FORTUNE);
        boolean farSight = ProspectEnchantments.farSightLevel(tool) > 0;
        // silk touch: finer lattice, steel scans close range instead
        boolean silk = tool.getEnchantmentLevel(Enchantment.SILK_TOUCH) > 0;
        boolean steel = tier == ProspectTier.STEEL;
        int stride = silk && !steel ? Math.min(tier.stride, SILK_STRIDE) : tier.stride;
        boolean precise = silk && steel;

        return new ProspectSettings(tier, tier.radius + (farSight ? FAR_SIGHT_RADIUS : 0), stride, Math.max(cooldown, 1),
                BASE_RESULTS + fortune, fortune > 0 ? FORTUNE_LINE_TICKS : BASE_LINE_TICKS, precise ? PRECISE_RADIUS : 0);
    }
}
