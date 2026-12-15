package kare.kareHardSurvival.block;

import com.jeff_media.customblockdata.CustomBlockData;
import kare.kareHardSurvival.forge.ForgeBlock;
import kare.kareHardSurvival.furnace.FurnaceBlock;
import kare.kareHardSurvival.helve.HelveBlock;
import kare.kareHardSurvival.item.ItemManager;
import kare.kareHardSurvival.quern.QuernBlock;
import kare.kareHardSurvival.util.FlagHelper;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.Container;
import org.bukkit.entity.Entity;
import org.bukkit.inventory.ItemStack;

import java.util.Set;

public final class CustomBlocks {
    // quick pre-check for explosions
    public static final Set<Material> BASES = Set.of(Material.FURNACE, Material.BLAST_FURNACE,
            Material.SMITHING_TABLE, Material.SMOOTH_STONE_SLAB, Material.CRAFTING_TABLE,
            Material.GRINDSTONE, Material.IRON_BLOCK);

    private CustomBlocks() {}

    public static boolean isCustom(CustomBlockData bd) {
        return FlagHelper.hasFlag(bd, FlagHelper.flagForge)
                || FlagHelper.hasFlag(bd, FlagHelper.flagQuern)
                || FlagHelper.hasFlag(bd, FlagHelper.flagHelveHead)
                || FlagHelper.hasFlag(bd, FlagHelper.flagHelveBase)
                || FlagHelper.hasFlag(bd, FlagHelper.flagFurnace)
                || FlagHelper.hasFlag(bd, FlagHelper.flagFurnaceTier1)
                || FlagHelper.hasFlag(bd, FlagHelper.flagFurnaceTier2)
                || FlagHelper.hasFlag(bd, FlagHelper.flagFurnaceTier3)
                || FlagHelper.hasFlag(bd, FlagHelper.flagFurnaceTier3Alt)
                || FlagHelper.hasFlag(bd, FlagHelper.flagFurnaceTier4)
                || FlagHelper.hasByteValue(bd, FlagHelper.flagRequiresCarving);
    }

    public static void dismantle(Block block, CustomBlockData bd) {
        uncarvedTable(block, bd);
        FurnaceBlock.dismantle(block, bd);
        if (FlagHelper.hasFlag(bd, FlagHelper.flagForge)) ForgeBlock.dismantle(block, bd, null);
        if (FlagHelper.hasFlag(bd, FlagHelper.flagQuern)) QuernBlock.dismantle(block, bd);
        HelveBlock.dismantle(block, bd);
    }

    // spills only on player breaks
    public static void spillContents(Block block) {
        if (!(block.getState() instanceof Container container)) return;

        Location loc = block.getLocation().toCenterLocation();
        for (ItemStack stack : container.getInventory().getContents()) {
            if (stack != null && !stack.isEmpty()) block.getWorld().dropItemNaturally(loc, stack);
        }
        container.getInventory().clear();
    }

    public static void uncarvedTable(Block block, CustomBlockData bd) {
        if (!FlagHelper.hasByteValue(bd, FlagHelper.flagRequiresCarving)) return;

        block.getWorld().dropItemNaturally(block.getLocation().toCenterLocation(), ItemManager.createCraftingTable());
        bd.remove(FlagHelper.flagRequiresCarving);
        clearModel(bd, block);
    }

    // old blocks have no model saved, fine
    public static void clearModel(CustomBlockData bd, Block block) {
        if (FlagHelper.hasUUIDValue(bd, FlagHelper.flagModelDisplayUUID)) {
            Entity display = block.getWorld().getEntity(FlagHelper.getUUIDValue(bd, FlagHelper.flagModelDisplayUUID));
            if (display != null) display.remove();
        }
        bd.remove(FlagHelper.flagModelDisplayUUID);
    }
}
