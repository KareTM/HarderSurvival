package kare.kareHardSurvival.furnace;

import kare.kareHardSurvival.item.ItemManager;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.stream.Stream;

public class FuelHelper {
    public static final List<Material> fuelTier1 = Stream.concat(
            Stream.of(Material.COAL_BLOCK, Material.COAL, Material.CHARCOAL), Tag.LOGS.getValues().stream()).toList();

    public static final int TIER1_SPEED_DIVISOR = 3;

    public static final List<Material> fuelTier2 = List.of(Material.COAL_BLOCK, Material.COAL, Material.CHARCOAL, Material.BLAZE_ROD);

    public static final int TIER2_SPEED_DIVISOR = 2;

    public static final List<Material> fuelTier3 = List.of(Material.COAL_BLOCK, Material.COAL, Material.BLAZE_ROD, Material.LAVA_BUCKET);

    public static final int TIER3_SPEED_DIVISOR = 2; // Blast has natural 2x, so this brings back to 1x
    public static final double TIER3_FUEL_MULT = 1.5; // Blast has natural 2x, so this brings back to 1x
    public static final double TIER3_ALT_SPEED_MULT = 1.5; // Side upgrade to Copper Furnace, to make a furnace faster than vanilla
    public static final int TIER3_ALT_FUEL_DIV = 2;  // 1.5 speed -> 12 items per coal, divide by 2 to bring in line with Tier 3

    public static final List<ItemStack> fuelTier4 = List.of(
            ItemManager.createCoalCoke(), ItemStack.of(Material.BLAZE_ROD), ItemStack.of(Material.LAVA_BUCKET));

    public static final int TIER4_SPEED_DIVISOR = 1;
}
