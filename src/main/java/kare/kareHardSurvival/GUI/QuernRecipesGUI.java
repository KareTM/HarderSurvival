package kare.kareHardSurvival.GUI;

import com.github.stefvanschie.inventoryframework.gui.GuiItem;
import com.github.stefvanschie.inventoryframework.gui.type.ChestGui;
import com.github.stefvanschie.inventoryframework.pane.StaticPane;
import com.github.stefvanschie.inventoryframework.pane.util.Slot;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.ItemLore;
import kare.kareHardSurvival.Helpers.Quern.QuernRecipes;
import kare.kareHardSurvival.Items.ItemEditor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.List;

// 4 recipes a page, own title glyph per count
public class QuernRecipesGUI {
    private static final int PER_PAGE = 4;
    private static final int IRON_CAPACITY = 3;
    private static final long CYCLE_TICKS = 20L;
    private static final String[] GLYPHS = {"\uEff8", "\uEff9", "\uEffa", "\uEffb"};
    private static final int[][] SLOTS = {{0, 3, 1}, {5, 8, 1}, {0, 3, 3}, {5, 8, 3}};

    private final Block quern;
    private final boolean iron;
    private final List<List<QuernRecipes.Recipe>> entries;
    private final Plugin plugin = Bukkit.getPluginManager().getPlugin("KareHardSurvival");

    public QuernRecipesGUI(Block quern, boolean iron) {
        this(quern, iron, QuernRecipes.display());
    }

    public QuernRecipesGUI(Block quern, boolean iron, List<List<QuernRecipes.Recipe>> entries) {
        this.quern = quern;
        this.iron = iron;
        this.entries = entries;
    }

    public void open(Player player) {
        open(player, 0);
    }

    private void open(Player player, int page) {
        List<List<QuernRecipes.Recipe>> all = entries;
        int pages = Math.max(1, (all.size() + PER_PAGE - 1) / PER_PAGE);
        List<List<QuernRecipes.Recipe>> shown = all.subList(page * PER_PAGE, Math.min(all.size(), (page + 1) * PER_PAGE));
        int rows = shown.size() <= 2 ? 4 : 6;

        ChestGui gui = new ChestGui(rows, GuiKit.title("\uE007" + GLYPHS[Math.max(shown.size(), 1) - 1], "Quern Recipes"));
        gui.setOnBottomClick(GuiKit::cancelShiftMove);
        gui.addPane(Slot.fromXY(0, 0), GuiKit.background(9, rows));

        StaticPane recipes = new StaticPane(9, rows);
        int[] frame = {0};
        Runnable render = () -> {
            for (int i = 0; i < shown.size(); i++) {
                List<QuernRecipes.Recipe> variants = shown.get(i);
                QuernRecipes.Recipe recipe = variants.get(frame[0] % variants.size());
                recipes.removeItem(SLOTS[i][0], SLOTS[i][2]);
                recipes.removeItem(SLOTS[i][1], SLOTS[i][2]);
                recipes.addItem(display(recipe.input, recipe.in_num, recipe.in_num * recipe.max_simultaneous), SLOTS[i][0], SLOTS[i][2]);
                recipes.addItem(display(recipe.output, recipe.out_num, recipe.out_num * recipe.max_simultaneous), SLOTS[i][1], SLOTS[i][2]);
            }
        };
        render.run();
        gui.addPane(Slot.fromXY(0, 0), recipes);

        if (shown.stream().anyMatch(variants -> variants.size() > 1)) {
            BukkitTask cycle = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
                frame[0]++;
                render.run();
                gui.update();
            }, CYCLE_TICKS, CYCLE_TICKS);
            gui.setOnClose(e -> cycle.cancel());
        }

        StaticPane nav = new StaticPane(9, 1);
        nav.addItem(page > 0 ? button(Material.ARROW, "Previous Page", p -> open(p, page - 1)) : blank(), 2, 0);
        nav.addItem(button(Material.BARRIER, "Back", p -> {
            if (quern == null) p.closeInventory();
            else QuernGUI.getGUI(quern).open(p);
        }), 4, 0);
        nav.addItem(page + 1 < pages ? button(Material.ARROW, "Next Page", p -> open(p, page + 1)) : blank(), 6, 0);
        gui.addPane(Slot.fromXY(0, rows - 1), nav);

        gui.show(player);
    }

    private GuiItem display(ItemStack item, int amount, int perTurn) {
        ItemStack shown = item.asQuantity(amount);
        shown.setData(DataComponentTypes.LORE, ItemLore.lore()
                .addLine(line("Quern: up to " + perTurn + " per turn", !iron))
                .addLine(line("Iron Mill: up to " + perTurn * IRON_CAPACITY + " per turn", iron))
                .build());
        return new GuiItem(shown, e -> e.setCancelled(true));
    }

    private Component line(String text, boolean current) {
        return Component.text(text).color(current ? NamedTextColor.WHITE : NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false);
    }

    private GuiItem button(Material material, String name, java.util.function.Consumer<Player> action) {
        return new GuiItem(ItemEditor.editMeta(ItemStack.of(material), m -> m.itemName(Component.text(name))), e -> {
            e.setCancelled(true);
            Player player = (Player) e.getWhoClicked();
            Bukkit.getScheduler().runTask(plugin, () -> action.accept(player));
        });
    }

    private GuiItem blank() {
        return new GuiItem(GuiKit.blankPane(), e -> e.setCancelled(true));
    }
}
