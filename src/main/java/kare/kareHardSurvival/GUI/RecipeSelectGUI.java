package kare.kareHardSurvival.GUI;

import com.github.stefvanschie.inventoryframework.gui.GuiItem;
import com.github.stefvanschie.inventoryframework.gui.type.ChestGui;
import com.github.stefvanschie.inventoryframework.pane.OutlinePane;
import com.github.stefvanschie.inventoryframework.pane.PaginatedPane;
import com.github.stefvanschie.inventoryframework.pane.StaticPane;
import com.github.stefvanschie.inventoryframework.pane.util.Slot;
import kare.kareHardSurvival.Helpers.Forge.ForgeRecipes;
import kare.kareHardSurvival.Items.ItemEditor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.Consumer;

public class RecipeSelectGUI {

    private final ChestGui gui;
    private final PaginatedPane pages;
    private StaticPane nav;

    private static final int WIDTH = 5;
    private static final int HEIGHT = 4;

    public RecipeSelectGUI(
            Player player,
            NamespacedKey selected,
            boolean ironForge,
            Consumer<NamespacedKey> onSelect,
            Runnable onClose
    ) {
        gui = new ChestGui(6, GuiKit.title("\uE007\uEff3", "Select Recipe"));
        gui.addPane(Slot.fromXY(0, 0), GuiKit.background(9, 6));

        pages = new PaginatedPane(WIDTH, HEIGHT);
        gui.addPane(Slot.fromXY(2, 1), pages);

        buildPages(player, selected, ironForge, onSelect);

        gui.addPane(Slot.fromXY(0, 5), buildNavPane(player, onClose));
    }

    // selection belongs to the block, list it even if locked
    private void buildPages(Player player, NamespacedKey selected, boolean ironForge, Consumer<NamespacedKey> onSelect) {
        List<ForgeRecipes.ForgeRecipe> recipes = ForgeRecipes.getAllRecipes().stream()
                .filter(r -> r.key.equals(selected) || ForgeRecipes.isUnlocked(player, r))
                .toList();
        Iterator<ForgeRecipes.ForgeRecipe> it = recipes.iterator();

        int pageNum = 0;
        while (it.hasNext()) {
            OutlinePane page = new OutlinePane(WIDTH, HEIGHT);

            for (int i = 0; i < WIDTH * HEIGHT && it.hasNext(); i++) {
                ForgeRecipes.ForgeRecipe recipe = it.next();
                boolean allowed = ironForge || !ForgeRecipes.requiresIronForge(recipe);

                ItemStack icon = ItemEditor.editMeta(recipe.output.clone(), meta -> {
                    meta.itemName(
                            recipe.name
                    );
                    meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
                    ForgeRecipes.recipeLore(meta, recipe);
                    if (!allowed) {
                        List<Component> lore = new ArrayList<>(meta.lore());
                        lore.set(lore.size() - 1, Component.text("Requires Iron Forge").color(NamedTextColor.RED)
                                .decoration(TextDecoration.ITALIC, false));
                        meta.lore(lore);
                    }
                });

                page.addItem(new GuiItem(icon, e -> {
                    e.setCancelled(true);
                    if (!allowed) return;
                    onSelect.accept(recipe.key);
                    player.closeInventory();
                }));
            }

            pages.addPane(pageNum, Slot.fromXY(0, 0), page);
            pageNum++;
        }
    }

    private StaticPane buildNavPane(Player p, Runnable onClose) {
        nav = new StaticPane(9, 1);
        redrawNav(p, onClose);
        return nav;
    }


    private void redrawNav(Player p, Runnable onClose) {
        nav.clear();

        boolean hasPrev = pages.getPage() > 0;
        boolean hasNext = pages.getPage() + 1 < pages.getPages();

        String icon = hasPrev && hasNext ? "\uE007\uEff4" :
                hasPrev ? "\uE007\uEff5" :
                        hasNext ? "\uE007\uEff3" :
                                "\uE007\uEff6";

        gui.setTitle(GuiKit.title(icon, "Select Recipe"));

        // Previous
        nav.addItem(new GuiItem(
                ItemEditor.editMeta(
                        hasPrev ? ItemStack.of(Material.ARROW) : GuiKit.blankPane(),
                        m -> {
                            if (hasPrev) {
                                m.itemName(Component.text("Previous"));
                            } else {
                                m.itemName(Component.text(""));
                            }
                        }
                ),
                e -> {
                    e.setCancelled(true);
                    if (!hasPrev) return;

                    pages.setPage(pages.getPage() - 1);
                    redrawNav(p, onClose);
                    gui.update();
                }
        ), 2, 0);

        // Cancel
        nav.addItem(new GuiItem(
                ItemEditor.editMeta(ItemStack.of(Material.BARRIER),
                        m -> m.itemName(Component.text("Cancel"))),
                e -> {
                    e.setCancelled(true);
                    p.closeInventory();
                    onClose.run();
                }
        ), 4, 0);

        // Next
        nav.addItem(new GuiItem(
                ItemEditor.editMeta(
                        hasNext ? ItemStack.of(Material.ARROW) : GuiKit.blankPane(),
                        m -> {
                            if (hasNext) {
                                m.itemName(Component.text("Next"));
                            } else {
                                m.itemName(Component.text(""));
                            }
                        }
                ),
                e -> {
                    e.setCancelled(true);
                    if (!hasNext) return;

                    pages.setPage(pages.getPage() + 1);
                    redrawNav(p, onClose);
                    gui.update();
                }
        ), 6, 0);
    }

    public void open(Player player) {
        gui.show(player);
    }
}
