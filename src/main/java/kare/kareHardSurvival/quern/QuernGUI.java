package kare.kareHardSurvival.quern;

import com.github.stefvanschie.inventoryframework.gui.GuiItem;
import com.github.stefvanschie.inventoryframework.gui.type.ChestGui;
import com.github.stefvanschie.inventoryframework.pane.StaticPane;
import com.github.stefvanschie.inventoryframework.pane.util.Slot;
import com.jeff_media.customblockdata.CustomBlockData;
import kare.kareHardSurvival.KareHardSurvival;
import kare.kareHardSurvival.item.ItemEditor;
import kare.kareHardSurvival.ui.GuiCache;
import kare.kareHardSurvival.ui.GuiKit;
import kare.kareHardSurvival.ui.ItemSlot;
import kare.kareHardSurvival.util.FlagHelper;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

import java.util.List;

public class QuernGUI {
    private static final GuiCache<QuernGUI> CACHE = new GuiCache<>(QuernGUI::closeViewers);

    private final ChestGui gui;
    private final Block block;
    private final QuernData data;
    private final Plugin plugin = KareHardSurvival.get();
    private ItemSlot oreSlot;

    public static QuernGUI getGUI(Block block) {
        return CACHE.get(block, QuernGUI::new);
    }

    public static void removeGUI(Block block) {
        CACHE.remove(block);
    }

    private QuernGUI(Block block) {
        this.block = block;
        this.data = QuernStorage.load(block, plugin);
        boolean iron = FlagHelper.hasFlag(new CustomBlockData(block, plugin), FlagHelper.flagIronQuern);
        gui = new ChestGui(1, GuiKit.title("\uE007\uEff1", iron ? "Iron Mill" : "Quern"));
        gui.setOnBottomClick(GuiKit::cancelShiftMove);

        gui.addPane(Slot.fromXY(0, 0), GuiKit.background(9, 1));

        oreSlot = new ItemSlot(data.slot, GuiKit.placeholder("Insert Ore"),
                item -> true,
                item -> {
                    data.slot = item;
                    save();
                },
                gui::update);
        gui.addPane(Slot.fromXY(4, 0), oreSlot.pane());

        var recipeButton = new StaticPane(1, 1);
        recipeButton.addItem(new GuiItem(ItemEditor.editMeta(ItemStack.of(Material.KNOWLEDGE_BOOK),
                meta -> meta.itemName(Component.text("Quern Recipes"))), e -> {
            e.setCancelled(true);
            new QuernRecipesGUI(block, iron).open((Player) e.getWhoClicked());
        }), 0, 0);
        gui.addPane(Slot.fromXY(1, 0), recipeButton);
    }

    public ItemStack getSlot() {
        return data.slot;
    }

    public void subtractSlot(int quantity) {
        if (quantity >= data.slot.getAmount()) {
            oreSlot.empty();
            data.slot = null;
            oreSlot.checkEmpty();
        }
        else
            data.slot.setAmount(data.slot.getAmount() - quantity);

        save();
        gui.update();
    }

    public static void closeFor(Block block) {
        CACHE.ifPresent(block, QuernGUI::closeViewers);
    }

    private void closeViewers() {
        for (HumanEntity viewer : List.copyOf(gui.getViewers())) viewer.closeInventory();
    }

    private void save() {
        QuernStorage.save(block, data, plugin);
    }

    public void open(Player p) {
        gui.show(p);
    }

    public static class QuernData {
        public ItemStack slot;
    }
}
