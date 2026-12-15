package kare.kareHardSurvival.quern;

import com.jeff_media.customblockdata.CustomBlockData;
import kare.kareHardSurvival.KareHardSurvival;
import kare.kareHardSurvival.block.CustomBlocks;
import kare.kareHardSurvival.item.ItemManager;
import kare.kareHardSurvival.util.FlagHelper;
import kare.kareHardSurvival.util.InventoryHelpers;
import org.bukkit.block.Block;
import org.bukkit.plugin.Plugin;

public final class QuernBlock {
    private static final Plugin plugin = KareHardSurvival.get();

    private QuernBlock() {
    }

    public static void dismantle(Block block, CustomBlockData bd) {
        var world = block.getWorld();
        var loc = block.getLocation().toCenterLocation();
        boolean iron = FlagHelper.hasFlag(bd, FlagHelper.flagIronQuern);
        FlagHelper.removeFlag(bd, FlagHelper.flagQuern);
        FlagHelper.removeFlag(bd, FlagHelper.flagIronQuern);
        FlagHelper.removeFlag(bd, FlagHelper.flagQuernPowered);

        QuernModelManager.cancel(block);
        QuernModelManager.removeHitbox(bd);
        QuernGUI.removeGUI(block);
        var stored = QuernStorage.load(block, plugin).slot;
        if (stored != null && !stored.isEmpty())
            world.dropItemNaturally(loc, InventoryHelpers.stripIFUUID(stored));
        bd.remove(QuernStorage.slot);

        world.dropItemNaturally(loc, iron ? ItemManager.createIronQuern() : ItemManager.createQuern());
        CustomBlocks.clearModel(bd, block);
    }
}
