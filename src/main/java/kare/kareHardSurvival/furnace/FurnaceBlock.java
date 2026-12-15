package kare.kareHardSurvival.furnace;

import com.jeff_media.customblockdata.CustomBlockData;
import kare.kareHardSurvival.block.CustomBlocks;
import kare.kareHardSurvival.item.ItemManager;
import kare.kareHardSurvival.util.FlagHelper;
import org.bukkit.block.Block;

public final class FurnaceBlock {
    private FurnaceBlock() {
    }

    public static void dismantle(Block block, CustomBlockData bd) {
        var loc = block.getLocation().toCenterLocation();
        var world = block.getWorld();

        if (FlagHelper.hasFlag(bd, FlagHelper.flagFurnace)) {
            FlagHelper.removeFlag(bd, FlagHelper.flagFurnace);
            CustomBlocks.clearModel(bd, block);
        }

        if (FlagHelper.hasFlag(bd, FlagHelper.flagFurnaceTier1)) {
            world.dropItemNaturally(loc, ItemManager.createFurnace());
            FlagHelper.removeFlag(bd, FlagHelper.flagFurnaceTier1);
        } else if (FlagHelper.hasFlag(bd, FlagHelper.flagFurnaceTier2)) {
            world.dropItemNaturally(loc, ItemManager.createFurnaceCopper());
            FlagHelper.removeFlag(bd, FlagHelper.flagFurnaceTier2);
        } else if (FlagHelper.hasFlag(bd, FlagHelper.flagFurnaceTier3)) {
            world.dropItemNaturally(loc, ItemManager.createWroughtIronBlastFurnace());
            FlagHelper.removeFlag(bd, FlagHelper.flagFurnaceTier3);
        } else if (FlagHelper.hasFlag(bd, FlagHelper.flagFurnaceTier3Alt)) {
            world.dropItemNaturally(loc, ItemManager.createCopperOven());
            FlagHelper.removeFlag(bd, FlagHelper.flagFurnaceTier3Alt);
        } else if (FlagHelper.hasFlag(bd, FlagHelper.flagFurnaceTier4)) {
            world.dropItemNaturally(loc, ItemManager.createBlastOven());
            FlagHelper.removeFlag(bd, FlagHelper.flagFurnaceTier4);
        }
    }
}
