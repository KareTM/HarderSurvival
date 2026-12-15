package kare.kareHardSurvival.ui;

import com.github.stefvanschie.inventoryframework.adventuresupport.ComponentHolder;
import com.github.stefvanschie.inventoryframework.gui.GuiItem;
import com.github.stefvanschie.inventoryframework.pane.OutlinePane;
import com.github.stefvanschie.inventoryframework.pane.Pane;
import kare.kareHardSurvival.item.ItemEditor;
import kare.kareHardSurvival.pack.PackConfig;
import kare.kareHardSurvival.util.FlagHelper;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Material;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

public final class GuiKit {
    private GuiKit() {}

    // moves the text back under the title bar after the background glyph, 169 px
    private static final String TEXT_SHIFT = "\uE0A8";

    // no glyphs without the pack
    public static ComponentHolder title(String glyphs, String text) {
        return ComponentHolder.of(titleComponent(glyphs, text));
    }

    public static ComponentHolder title(String glyphs, String text, String textShift) {
        return ComponentHolder.of(titleComponent(glyphs, text, textShift));
    }

    public static Component titleComponent(String glyphs, String text) {
        return titleComponent(glyphs, text, TEXT_SHIFT);
    }

    public static Component titleComponent(String glyphs, String text, String textShift) {
        TextColor textColor = TextColor.fromHexString("#404040");
        if (!PackConfig.enabled()) return Component.text(text, textColor);

        return Component.text(glyphs, NamedTextColor.WHITE)
                .append(Component.text(textShift + text, textColor));
    }

    private static final String DROPPER_TITLE = "Leather Pouch";

    // The 3x3 screen centers its title, and the background lands where the title starts. Every title for it has the width of
    // "Leather Pouch", so that start is the same for all of them, and the background is pulled back 8 and 43 px to fit.
    // The text is then moved to where its own width would center it, and the width made up for after it.
    public static Component dropperTitle(String glyph, String text) {
        TextColor textColor = TextColor.fromHexString("#404040");
        if (!PackConfig.enabled()) return Component.text(text, textColor);

        int wider = textWidth(text) - textWidth(DROPPER_TITLE);
        // 126 puts the text at the start, half of the extra width further back centers it
        String before = space(126 + wider / 2);
        return Component.text("\uE007\uE02A" + glyph, NamedTextColor.WHITE)
                .append(Component.text(before + text + padding(wider - wider / 2), textColor));
    }

    public static Component pouchTitle(String text) {
        return dropperTitle("\uEffc", text);
    }

    // moves the cursor back for a positive amount, and forward by normal spaces for a negative one
    private static String padding(int back) {
        if (back >= 0) return space(back);

        int spaces = (-back + 3) / 4;
        return " ".repeat(spaces) + space(spaces * 4 + back);
    }

    // a glyph that moves the cursor back that many pixels, none for nothing
    private static String space(int pixels) {
        if (pixels <= 0) return "";
        return String.valueOf((char) ('\uE000' + Math.min(pixels, 169) - 1));
    }

    // advance widths of the default font, one pixel of spacing included
    private static int textWidth(String text) {
        int width = 0;
        for (char c : text.toCharArray()) {
            width += switch (c) {
                case 'i', ':', ';', ',', '.', '!', '|' -> 2;
                case 'l', '\'', '`' -> 3;
                case 'I', 't', ' ', '[', ']' -> 4;
                case 'f', 'k', '(', ')', '<', '>', '*', '"', '{', '}' -> 5;
                case '@', '~' -> 7;
                default -> 6;
            };
        }
        return width;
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
