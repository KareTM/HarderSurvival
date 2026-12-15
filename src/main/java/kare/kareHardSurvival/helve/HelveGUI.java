package kare.kareHardSurvival.helve;

import com.github.stefvanschie.inventoryframework.gui.type.ChestGui;
import com.github.stefvanschie.inventoryframework.pane.util.Slot;
import com.jeff_media.customblockdata.CustomBlockData;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.ItemLore;
import kare.kareHardSurvival.KareHardSurvival;
import kare.kareHardSurvival.forge.ForgeRecipes;
import kare.kareHardSurvival.item.ItemStorage;
import kare.kareHardSurvival.ui.GuiCache;
import kare.kareHardSurvival.ui.GuiKit;
import kare.kareHardSurvival.ui.ItemSlot;
import kare.kareHardSurvival.util.FlagHelper;
import kare.kareHardSurvival.util.InventoryHelpers;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.block.Block;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

import java.util.List;

// slots: 1 tup, 4 input, 7 output
public class HelveGUI {
    private static final GuiCache<HelveGUI> CACHE = new GuiCache<>(HelveGUI::closeViewers);

    private final ChestGui gui;
    private final Block block;
    private final Plugin plugin = KareHardSurvival.get();
    private final ItemSlot tupSlot;
    private final ItemSlot inputSlot;
    private final ItemSlot outputSlot;
    private ItemStack tup;
    private ItemStack input;
    private ItemStack output;

    public static HelveGUI getGUI(Block head) {
        return CACHE.get(head, HelveGUI::new);
    }

    public static void removeGUI(Block head) {
        CACHE.remove(head);
    }

    private HelveGUI(Block head) {
        this.block = head;
        var cbd = new CustomBlockData(head, plugin);
        tup = ItemStorage.read(cbd, FlagHelper.flagHelveTup);
        input = ItemStorage.read(cbd, FlagHelper.flagHelveInput);
        output = ItemStorage.read(cbd, FlagHelper.flagHelveOutput);

        gui = new ChestGui(1, GuiKit.title("\uE007\uEff7", "Helve Hammer", "\uE07C"));
        gui.setOnBottomClick(GuiKit::cancelShiftMove);
        gui.addPane(Slot.fromXY(0, 0), GuiKit.background(9, 1));

        tupSlot = new ItemSlot(tup, GuiKit.placeholder("Insert Tup"),
                item -> {
                    if (!FlagHelper.hasFlag(item, FlagHelper.flagTup)) return false;
                    showTupLore(item);
                    return true;
                },
                item -> {
                    tup = item;
                    save();
                    showInputLore();
                },
                gui::update).takeWith((held, who) -> clean(InventoryHelpers.stripIFUUID(held)));
        gui.addPane(Slot.fromXY(1, 0), tupSlot.pane());

        inputSlot = new ItemSlot(input, GuiKit.placeholder("Insert Bloom or Billet"),
                item -> ForgeRecipes.helveRecipeFor(item) != null,
                item -> {
                    input = item;
                    showInputLore();
                    save();
                },
                gui::update).takeWith((held, who) -> clean(InventoryHelpers.stripIFUUID(held)));
        gui.addPane(Slot.fromXY(4, 0), inputSlot.pane());

        outputSlot = new ItemSlot(output, GuiKit.placeholder("Output"),
                item -> false,
                item -> {
                    output = item;
                    save();
                },
                gui::update);
        gui.addPane(Slot.fromXY(7, 0), outputSlot.pane());

        if (tup != null && !tup.isEmpty()) showTupLore(tup);
        showInputLore();
    }

    // lore only while it sits in the gui
    public static ItemStack clean(ItemStack stack) {
        ItemStack copy = stack.clone();
        copy.unsetData(DataComponentTypes.LORE);
        return copy;
    }

    private static void showTupLore(ItemStack tup) {
        tup.setData(DataComponentTypes.LORE, ItemLore.lore()
                .addLine(Component.text(""))
                .addLine(Component.text("Reduces Needed Actions By: ").decoration(TextDecoration.ITALIC, false)
                        .color(NamedTextColor.GRAY)
                        .append(Component.text(ForgeRecipes.getTupReduction(tup) + "%").color(NamedTextColor.RED)))
                .build());
    }

    public void showInputLore() {
        if (input == null || input.isEmpty()) return;

        var recipe = ForgeRecipes.helveRecipeFor(input);
        if (recipe == null) return;

        boolean hasTup = tup != null && !tup.isEmpty();
        int needed = ForgeRecipes.actionsFor(recipe, hasTup ? ForgeRecipes.getTupReduction(tup) : 0);
        var cbd = new CustomBlockData(block, plugin);
        int done = recipe.key.getKey().equals(cbd.get(FlagHelper.flagHelveRecipe, PersistentDataType.STRING))
                ? cbd.getOrDefault(FlagHelper.flagHelveProgress, PersistentDataType.INTEGER, 0) : 0;

        var lore = ItemLore.lore().addLine(Component.text(""))
                .addLine(Component.text("Needs ").decoration(TextDecoration.ITALIC, false)
                        .append(Component.text(needed).color(NamedTextColor.RED))
                        .append(Component.text(" actions").decoration(TextDecoration.ITALIC, false)));
        if (done > 0) {
            lore.addLine(Component.text("Progress: " + done + "/" + needed).color(NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        }
        if (!hasTup) {
            lore.addLine(Component.text("Insert a tup to start").color(NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        }
        input.setData(DataComponentTypes.LORE, lore.build());
        gui.update();
    }

    public ItemStack getTup() {
        return tup;
    }

    public ItemStack getInput() {
        return input;
    }

    public ItemStack getOutput() {
        return output;
    }

    // false when the tup wore out
    public boolean wear() {
        if (tup == null || tup.isEmpty()) return false;

        int damage = tup.getDataOrDefault(DataComponentTypes.DAMAGE, 0) + 1;
        if (damage >= tup.getDataOrDefault(DataComponentTypes.MAX_DAMAGE, 1)) {
            block.getWorld().playSound(block.getLocation().toCenterLocation(), Sound.ENTITY_ITEM_BREAK, SoundCategory.BLOCKS, 1f, 1f);
            tupSlot.set(ItemStack.empty());
            return false;
        }

        tup.setData(DataComponentTypes.DAMAGE, damage);
        save();
        gui.update();
        return true;
    }

    public void consumeInput(int amount) {
        if (input == null || input.isEmpty()) return;

        if (amount >= input.getAmount()) {
            inputSlot.set(ItemStack.empty());
        } else {
            input.setAmount(input.getAmount() - amount);
            save();
            gui.update();
        }
    }

    public boolean canStore(ItemStack result) {
        if (output == null || output.isEmpty()) return true;
        return output.isSimilar(result) && output.getAmount() + result.getAmount() <= output.getMaxStackSize();
    }

    public void addOutput(ItemStack result) {
        if (output == null || output.isEmpty()) {
            outputSlot.set(result.clone());
        } else {
            output.setAmount(output.getAmount() + result.getAmount());
            save();
            gui.update();
        }
    }

    private void closeViewers() {
        for (HumanEntity viewer : List.copyOf(gui.getViewers())) viewer.closeInventory();
    }

    private void save() {
        var cbd = new CustomBlockData(block, plugin);
        ItemStorage.write(cbd, FlagHelper.flagHelveTup, tup);
        ItemStorage.write(cbd, FlagHelper.flagHelveInput, input);
        ItemStorage.write(cbd, FlagHelper.flagHelveOutput, output);
    }

    public void open(Player p) {
        gui.show(p);
    }
}
