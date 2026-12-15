package kare.kareHardSurvival.forge;

import com.jeff_media.customblockdata.CustomBlockData;
import io.papermc.paper.datacomponent.DataComponentTypes;
import kare.kareHardSurvival.KareHardSurvival;
import kare.kareHardSurvival.block.CustomBlocks;
import kare.kareHardSurvival.item.ItemManager;
import kare.kareHardSurvival.util.FlagHelper;
import kare.kareHardSurvival.util.InventoryHelpers;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

public final class ForgeBlock {
    private static final Plugin plugin = KareHardSurvival.get();

    private ForgeBlock() {
    }

    public static boolean isIron(Block block) {
        return FlagHelper.hasFlag(new CustomBlockData(block, plugin), FlagHelper.flagIronForge);
    }

    public static void dismantle(Block block, CustomBlockData bd, Player breaker) {
        boolean iron = FlagHelper.hasFlag(bd, FlagHelper.flagIronForge);
        var fd = ForgeStorage.load(block, plugin);
        var world = block.getWorld();
        var loc = block.getLocation().toCenterLocation();
        if (fd.hammer != null && !fd.hammer.isEmpty()) {
            ItemStack newHammer = InventoryHelpers.getFreshHammer(fd.hammer);
            var oldDamage = fd.hammer.getData(DataComponentTypes.DAMAGE);
            if (oldDamage != null && newHammer != null) {
                if (breaker != null) InventoryHelpers.damageTool(breaker, newHammer, oldDamage);
                else newHammer.setData(DataComponentTypes.DAMAGE, oldDamage);
                InventoryHelpers.copyEnchantments(fd.hammer, newHammer);
            }
            world.dropItemNaturally(loc, newHammer == null ? ItemStack.empty() : newHammer);
        }
        if (fd.material1 != null && !fd.material1.isEmpty())
            world.dropItemNaturally(loc, InventoryHelpers.stripIFUUID(fd.material1));
        if (fd.material2 != null && !fd.material2.isEmpty())
            world.dropItemNaturally(loc, InventoryHelpers.stripIFUUID(fd.material2));
        FlagHelper.removeFlag(bd, FlagHelper.flagForge);
        FlagHelper.removeFlag(bd, FlagHelper.flagIronForge);
        FlagHelper.removeFlag(bd, ForgeStorage.hammer);
        FlagHelper.removeFlag(bd, ForgeStorage.matFirst);
        FlagHelper.removeFlag(bd, ForgeStorage.matSecond);
        ForgeGUI.removeGUI(block);
        CustomBlocks.clearModel(bd, block);

        world.dropItemNaturally(loc, iron ? ItemManager.createIronForge() : ItemManager.createForge());
    }
}
