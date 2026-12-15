package kare.kareHardSurvival.forge;

import com.github.stefvanschie.inventoryframework.gui.GuiItem;
import com.github.stefvanschie.inventoryframework.gui.type.ChestGui;
import com.github.stefvanschie.inventoryframework.pane.StaticPane;
import com.github.stefvanschie.inventoryframework.pane.util.Slot;
import io.papermc.paper.datacomponent.DataComponentTypes;
import kare.kareHardSurvival.KareHardSurvival;
import kare.kareHardSurvival.item.ItemEditor;
import kare.kareHardSurvival.ui.GuiCache;
import kare.kareHardSurvival.ui.GuiKit;
import kare.kareHardSurvival.ui.ItemSlot;
import kare.kareHardSurvival.util.FlagHelper;
import kare.kareHardSurvival.util.InventoryHelpers;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

import java.util.*;
import java.util.function.BooleanSupplier;

public class ForgeGUI {
    private final ChestGui gui;
    private final Block block;
    private final ForgeData data;
    private final Plugin plugin = KareHardSurvival.get();

    private Runnable recipeCallback;
    private StaticPane actionPane;
    private StaticPane focusPane;
    private BooleanSupplier sequenceRunning = () -> false;
    private final Map<ForgeAction, GuiItem> actionItems = new EnumMap<>(ForgeAction.class);

    private static final GuiCache<ForgeGUI> CACHE = new GuiCache<>(ForgeGUI::closeViewers);

    public static ForgeGUI getGUI(Block block) {
        return CACHE.get(block, ForgeGUI::new);
    }

    public static void removeGUI(Block block) {
        CACHE.remove(block);
    }

    private void closeViewers() {
        for (HumanEntity viewer : List.copyOf(gui.getViewers())) viewer.closeInventory();
    }

    private ForgeGUI(Block block) {
        this.block = block;

        this.data = ForgeStorage.load(block, plugin);
        gui = new ChestGui(4, GuiKit.title("\uE007\uEff2", ForgeBlock.isIron(block) ? "Iron Forge" : "Forge"));

        gui.setOnBottomClick(GuiKit::cancelShiftMove);

        buildGui();
    }

    private void buildGui() {
        assert plugin != null;
        gui.addPane(Slot.fromXY(0, 0), GuiKit.background(9, 4));

        var hammerSlot = new ItemSlot(data.hammer, GuiKit.placeholder("Insert Hammer"),
                item -> {
                    if (!FlagHelper.hasFlag(item, FlagHelper.flagHammer) && !item.isEmpty()) return false;

                    if (!item.isEmpty()) {
                        var metaItem = item.getItemMeta();
                        metaItem.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
                        metaItem.lore(List.of(Component.text(""), Component.text("Reduces Needed Actions By: ")
                                .decoration(TextDecoration.ITALIC, false).color(NamedTextColor.GRAY).
                                append(Component.text(ForgeRecipes.getReduction(item) + "%").color(NamedTextColor.RED))));
                        item.setItemMeta(metaItem);
                    }
                    return true;
                },
                item -> {
                    data.hammer = item;
                    save();
                    recipeCallback.run();
                    update();
                },
                this::update).takeWith((held, who) -> {
            var fresh = InventoryHelpers.getFreshHammer(held);
            return fresh == null ? held : fresh.damage(held.getData(DataComponentTypes.DAMAGE), who);
        });
        gui.addPane(Slot.fromXY(1, 0), hammerSlot.pane());

        var matSlot1 = new ItemSlot(data.material1, GuiKit.placeholder("Insert Materials"),
                item -> true,
                item -> {
                    data.material1 = item;
                    save();
                },
                this::update);
        gui.addPane(Slot.fromXY(3, 0), matSlot1.pane());

        var matSlot2 = new ItemSlot(data.material2, GuiKit.placeholder("Insert Materials"),
                item -> true,
                item -> {
                    data.material2 = item;
                    save();
                },
                this::update);
        gui.addPane(Slot.fromXY(4, 0), matSlot2.pane());

        var forgeMinigame = new ForgeMinigame(this, plugin, hammerSlot, matSlot1, matSlot2);
        gui.addPane(Slot.fromXY(4, 2), forgeMinigame);

        var recipePane = new StaticPane(1, 1) {
            {
                addItem(
                        new GuiItem(createRecipeSelectItem(), this::recipeSelect), 0, 0
                );

                recipeCallback = () -> {
                    this.removeItem(0, 0);
                    this.addItem(new GuiItem(createRecipeSelectItem(), this::recipeSelect), 0, 0);
                    update();
                };
            }

            private void recipeSelect(InventoryClickEvent e) {
                e.setCancelled(true);
                if (forgeMinigame.lockIn)
                    return;

                Player p = (Player) e.getWhoClicked();

                new RecipeSelectGUI(
                        p,
                        data.selectedRecipe,
                        ForgeBlock.isIron(block),
                        key -> {
                            data.selectedRecipe = key;
                            save();

                            removeItem(0, 0);
                            addItem(new GuiItem(createRecipeSelectItem(), this::recipeSelect), 0, 0);
                            update();

                            Bukkit.getScheduler().runTask(plugin, () -> gui.show(p));
                        },
                        () -> Bukkit.getScheduler().runTask(plugin, () -> gui.show(p))
                ).open(p);
            }
        };
        gui.addPane(Slot.fromXY(6, 0), recipePane);

        for (ForgeAction action : ForgeAction.values()) {
            actionItems.put(action, new GuiItem(action.icon(), e -> {
                e.setCancelled(true);
                forgeMinigame.onActionButtonPressed(action);
            }));
        }
        actionPane = new StaticPane(5, 1);
        gui.addPane(Slot.fromXY(2, 3), actionPane);
        showActions(EnumSet.allOf(ForgeAction.class));

        focusPane = new StaticPane(1, 1);
        gui.addPane(Slot.fromXY(8, 3), focusPane);
        showFocusToggle(null);
        sequenceRunning = () -> forgeMinigame.lockIn;
    }

    void showActions(Set<ForgeAction> visible) {
        actionPane.clear();
        for (ForgeAction action : ForgeAction.values()) {
            if (visible.contains(action)) actionPane.addItem(actionItems.get(action), action.ordinal(), 0);
        }
        update();
    }

    static boolean focusOn(Player player) {
        return player.getPersistentDataContainer().has(FlagHelper.flagForgeFocus, PersistentDataType.BYTE);
    }

    // drawn for whoever opened it, the gui is shared
    private void showFocusToggle(Player viewer) {
        boolean on = viewer != null && focusOn(viewer);
        // the pack matches textures on exact names
        ItemStack item = ItemEditor.editMeta(ItemStack.of(on ? Material.LIME_STAINED_GLASS_PANE : Material.BARRIER), meta -> {
            meta.itemName(Component.text("Focus Mode: " + (on ? "On" : "Off")));
            meta.lore(List.of(
                    Component.text("While the sequence is shown, the other buttons").color(NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false),
                    Component.text("disappear and only the next action appears").color(NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false),
                    Component.text("in its place on the bottom row.").color(NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false),
                    Component.text(""),
                    Component.text("Click to switch").color(NamedTextColor.WHITE).decoration(TextDecoration.ITALIC, false)));
        });
        focusPane.clear();
        focusPane.addItem(new GuiItem(item, e -> {
            e.setCancelled(true);
            if (sequenceRunning.getAsBoolean()) return;
            Player who = (Player) e.getWhoClicked();
            var data = who.getPersistentDataContainer();
            if (focusOn(who)) data.remove(FlagHelper.flagForgeFocus);
            else data.set(FlagHelper.flagForgeFocus, PersistentDataType.BYTE, (byte) 1);
            // redraw after the click finishes
            Bukkit.getScheduler().runTask(plugin, () -> {
                showFocusToggle(who);
                update();
            });
        }), 0, 0);
    }

    // same recipe, same sequence
    static List<ForgeAction> sequenceFor(ForgeRecipes.ForgeRecipe recipe, ItemStack hammer) {
        Random r = new Random(recipe.key.hashCode() + (recipe.actionCount * 31L));

        List<ForgeAction> sequence = new ArrayList<>();
        var vals = ForgeAction.values();

        int usedCount = Math.max((int) Math.round((100.0 - ForgeRecipes.getReduction(hammer)) * recipe.actionCount / 100.0), 1);
        for (int i = 0; i < usedCount; i++)
            sequence.add(vals[r.nextInt(vals.length)]);
        return sequence;
    }

    public static List<String> sequenceNames(ForgeRecipes.ForgeRecipe recipe, ItemStack hammer) {
        return sequenceFor(recipe, hammer).stream().map(Enum::name).toList();
    }

    private ItemStack createRecipeSelectItem() {
        var recipe = ForgeRecipes.getRecipe(data.selectedRecipe);
        if (data.selectedRecipe == null || recipe == null) {
            cycleRecipe();
            recipe = ForgeRecipes.getRecipe(data.selectedRecipe);
        }

        ForgeRecipes.ForgeRecipe finalRecipe = recipe;
        return ItemEditor.editMeta(recipe.output.clone(), meta ->
        {
            var name = (TextComponent) finalRecipe.name;
            meta.itemName(Component.text("Selected Recipe - ").color(NamedTextColor.GREEN).append(Component.text(name.content()).color(NamedTextColor.WHITE)));
            ForgeRecipes.recipeLore(meta, finalRecipe, ForgeRecipes.getReduction(data.hammer));
            meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
        });
    }

    private void cycleRecipe() {
        data.selectedRecipe = ForgeRecipes.getNextRecipeKey(data.selectedRecipe);
        save();
    }

    void update() {
        gui.update();
    }

    void save() {
        ForgeStorage.save(block, data, plugin);
    }

    ForgeData data() {
        return data;
    }

    Block block() {
        return block;
    }

    HumanEntity firstViewer() {
        return gui.getViewers().getFirst();
    }

    public void open(Player p) {
        // update first, otherwise clicks on the toggle miss
        showFocusToggle(p);
        update();
        gui.show(p);
    }

    public static class ForgeData {
        public ItemStack hammer;
        public ItemStack material1;
        public ItemStack material2;
        public NamespacedKey selectedRecipe; // namespaced key
    }
}
