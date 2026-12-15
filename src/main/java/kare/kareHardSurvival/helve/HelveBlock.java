package kare.kareHardSurvival.helve;

import com.jeff_media.customblockdata.CustomBlockData;
import kare.kareHardSurvival.KareHardSurvival;
import kare.kareHardSurvival.block.CustomBlocks;
import kare.kareHardSurvival.item.ItemManager;
import kare.kareHardSurvival.util.FlagHelper;
import kare.kareHardSurvival.util.InventoryHelpers;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

public final class HelveBlock {
    private static final Plugin plugin = KareHardSurvival.get();

    private HelveBlock() {
    }

    public static void dismantle(Block block, CustomBlockData bd) {
        boolean isHead = FlagHelper.hasFlag(bd, FlagHelper.flagHelveHead);
        if (!isHead && !FlagHelper.hasFlag(bd, FlagHelper.flagHelveBase)) return;

        Block partner = HelveManager.partnerOf(block, bd);
        Block head = isHead ? block : partner;
        var world = block.getWorld();
        var loc = (head != null ? head : block).getLocation().toCenterLocation();

        if (head != null) {
            HelveGUI gui = HelveGUI.getGUI(head);
            for (ItemStack held : new ItemStack[]{gui.getTup(), gui.getInput(), gui.getOutput()}) {
                if (held != null && !held.isEmpty()) world.dropItemNaturally(loc, HelveGUI.clean(InventoryHelpers.stripIFUUID(held)));
            }
            HelveGUI.removeGUI(head);
        }

        clearHelve(block, bd);
        if (partner != null) {
            clearHelve(partner, new CustomBlockData(partner, plugin));
            partner.setType(Material.AIR);
        }
        world.dropItemNaturally(loc, ItemManager.createHelve());
    }

    private static void clearHelve(Block block, CustomBlockData bd) {
        bd.remove(FlagHelper.flagHelveHead);
        bd.remove(FlagHelper.flagHelveBase);
        bd.remove(FlagHelper.flagHelvePartner);
        bd.remove(FlagHelper.flagHelvePower);
        bd.remove(FlagHelper.flagHelveProgress);
        bd.remove(FlagHelper.flagHelveRecipe);
        bd.remove(FlagHelper.flagHelveTup);
        bd.remove(FlagHelper.flagHelveInput);
        bd.remove(FlagHelper.flagHelveOutput);
        CustomBlocks.clearModel(bd, block);
    }
}
