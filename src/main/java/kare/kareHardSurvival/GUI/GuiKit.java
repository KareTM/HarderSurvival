package kare.kareHardSurvival.GUI;

import com.github.stefvanschie.inventoryframework.adventuresupport.ComponentHolder;
import com.github.stefvanschie.inventoryframework.gui.GuiItem;
import com.github.stefvanschie.inventoryframework.pane.OutlinePane;
import com.github.stefvanschie.inventoryframework.pane.Pane;
import kare.kareHardSurvival.Helpers.FlagHelper;
import kare.kareHardSurvival.Helpers.PackConfig;
import kare.kareHardSurvival.Items.ItemEditor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Material;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

public final class GuiKit {
    private GuiKit() {}

    // no glyphs without the pack
    public static ComponentHolder title(String glyphs, String text) {
        TextColor textColor = TextColor.fromHexString("#404040");
        if (!PackConfig.enabled()) return ComponentHolder.of(Component.text(text, textColor));

        return ComponentHolder.of(Component.text(glyphs, NamedTextColor.WHITE)
                .append(Component.text("\uE0A8" + text, textColor)));
    }

    public static ItemStack blankPane() {
        return ItemEditor.editMeta(ItemStack.of(Material.GRAY_STAINED_GLASS_PANE),
                meta -> meta.itemName(Component.text("")));
    }

    public static ItemStack placeholder(String name) {
        return flag(ItemEditor.editMeta(ItemStack.of(Material.LIME_STAINED_GLASS_PANE),
                meta -> meta.itemName(Component.text(name))));
    }

    public static ItemStack flag(ItemStack item) {
        FlagHelper.setFlag(item, FlagHelper.flagPlaceholder, true);
        return item;
    }

    public static OutlinePane background(int width, int height) {
        OutlinePane bg = new OutlinePane(width, height);
        bg.addItem(new GuiItem(blankPane(), e -> e.setCancelled(true)));
        bg.setRepeat(true);
        bg.setPriority(Pane.Priority.LOWEST);
        return bg;
    }

    public static void cancelShiftMove(InventoryClickEvent e) {
        if (e.getAction() == InventoryAction.MOVE_TO_OTHER_INVENTORY) e.setCancelled(true);
    }
}
