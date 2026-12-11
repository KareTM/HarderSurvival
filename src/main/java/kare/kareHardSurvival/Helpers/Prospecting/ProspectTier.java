package kare.kareHardSurvival.Helpers.Prospecting;

import kare.kareHardSurvival.Helpers.FlagHelper;
import org.bukkit.inventory.ItemStack;

public enum ProspectTier {
    COPPER(1, 12, 3, 60, false, false),
    IRON(2, 16, 3, 50, true, false),
    STEEL(3, 20, 2, 40, true, true);

    public final int level;
    public final int radius;
    public final int stride;
    public final int cooldownTicks;
    public final boolean sizeBands;
    public final boolean showsDistance;

    ProspectTier(int level, int radius, int stride, int cooldownTicks, boolean sizeBands, boolean showsDistance) {
        this.level = level;
        this.radius = radius;
        this.stride = stride;
        this.cooldownTicks = cooldownTicks;
        this.sizeBands = sizeBands;
        this.showsDistance = showsDistance;
    }

    public String cooldownText() {
        return seconds(cooldownTicks);
    }

    public static String seconds(int ticks) {
        return (ticks % 20 == 0 ? String.valueOf(ticks / 20) : String.valueOf(ticks / 20f)) + "s";
    }

    // old prospectors were all steel
    public static ProspectTier of(ItemStack item) {
        return switch (FlagHelper.getIntValue(item, FlagHelper.flagProspectTier)) {
            case 1 -> COPPER;
            case 2 -> IRON;
            default -> STEEL;
        };
    }
}
