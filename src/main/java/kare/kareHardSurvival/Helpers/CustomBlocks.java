package kare.kareHardSurvival.Helpers;

import com.jeff_media.customblockdata.CustomBlockData;
import io.papermc.paper.datacomponent.DataComponentTypes;
import kare.kareHardSurvival.GUI.ForgeGUI;
import kare.kareHardSurvival.GUI.HelveGUI;
import kare.kareHardSurvival.GUI.QuernGUI;
import kare.kareHardSurvival.Helpers.Forge.ForgeStorage;
import kare.kareHardSurvival.Helpers.Quern.QuernStorage;
import kare.kareHardSurvival.Items.ItemManager;
import kare.kareHardSurvival.KareHardSurvival;
import kare.kareHardSurvival.Listeners.HelveManager;
import kare.kareHardSurvival.Listeners.QuernModelManager;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.Container;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Set;

public final class CustomBlocks {
    private static final Plugin plugin = JavaPlugin.getPlugin(KareHardSurvival.class);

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
        furnace(block, bd);
        if (FlagHelper.hasFlag(bd, FlagHelper.flagForge)) forge(block, bd, null);
        if (FlagHelper.hasFlag(bd, FlagHelper.flagQuern)) quern(block, bd);
        helve(block, bd);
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

    public static void furnace(Block block, CustomBlockData bd) {
        var loc = block.getLocation().toCenterLocation();
        var world = block.getWorld();

        if (FlagHelper.hasFlag(bd, FlagHelper.flagFurnace)) {
            FlagHelper.removeFlag(bd, FlagHelper.flagFurnace);
            clearModel(bd, block);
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

    public static boolean isIronForge(Block block) {
        return FlagHelper.hasFlag(new CustomBlockData(block, plugin), FlagHelper.flagIronForge);
    }

    public static void forge(Block block, CustomBlockData bd, Player breaker) {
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
        clearModel(bd, block);

        world.dropItemNaturally(loc, iron ? ItemManager.createIronForge() : ItemManager.createForge());
    }

    public static void helve(Block block, CustomBlockData bd) {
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
        clearModel(bd, block);
    }

    public static void quern(Block block, CustomBlockData bd) {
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
