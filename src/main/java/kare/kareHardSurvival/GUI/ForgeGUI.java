package kare.kareHardSurvival.GUI;

import com.github.stefvanschie.inventoryframework.gui.GuiItem;
import com.github.stefvanschie.inventoryframework.gui.type.ChestGui;
import com.github.stefvanschie.inventoryframework.pane.StaticPane;
import com.github.stefvanschie.inventoryframework.pane.util.Slot;
import io.papermc.paper.datacomponent.DataComponentTypes;
import kare.kareHardSurvival.Helpers.CustomBlocks;
import kare.kareHardSurvival.Helpers.FlagHelper;
import kare.kareHardSurvival.Helpers.Forge.EconomicEnchantment;
import kare.kareHardSurvival.Helpers.Forge.ForgeRecipes;
import kare.kareHardSurvival.Helpers.Forge.ForgeStorage;
import kare.kareHardSurvival.Helpers.InventoryHelpers;
import kare.kareHardSurvival.Items.ItemEditor;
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
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemRarity;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.*;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public class ForgeGUI {
    private final ChestGui gui;
    private final Block block;
    private final ForgeData data;
    private final Plugin plugin = Bukkit.getPluginManager().getPlugin("KareHardSurvival");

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
        gui = new ChestGui(4, GuiKit.title("\uE007\uEff2", CustomBlocks.isIronForge(block) ? "Iron Forge" : "Forge"));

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
                        metaItem.lore(List.of(Component.text(""), Component.text("Reduces Needed Actions By: ").decoration(TextDecoration.ITALIC, false).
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

        var forgeMinigame = new StaticPane(1, 1) {
            private List<ForgeAction> sequence;
            private int index = 0;
            private boolean playing = false;
            public boolean lockIn = false;
            private boolean focus = false;

            {
                showStartButton();
            }

            private void showStartButton() {
                removeItem(0, 0);
                addItem(new GuiItem(
                        ItemEditor.editMeta(ItemStack.of(Material.ANVIL),
                                m -> {
                                    m.itemName(Component.text("Start Forging"));
                                    m.lore(List.of(Component.text("Shift click to skip action sequence display")));
                                }
                        ),
                        this::startClick
                ), 0, 0);
            }

            private void startClick(InventoryClickEvent e) {
                e.setCancelled(true);

                if (!canStart()) {
                    showTempMessage("Missing materials or hammer!", Material.BARRIER, t -> {
                        showStartButton();
                        update();
                    });
                    return;
                }

                lockIn = true;
                focus = focusOn((Player) e.getWhoClicked());
                generateSequence();
                index = 0;
                playing = false;

                if (e.getAction() == InventoryAction.MOVE_TO_OTHER_INVENTORY) {
                    startPlayerInput();
                } else {
                    showSequence(0);
                }
            }

            private boolean canStart() {
                if (data.hammer == null) return false;

                var recipe = ForgeRecipes.getRecipe(data.selectedRecipe);
                if (recipe == null) return false;

                for (var req : recipe.itemsRequirement) {
                    if (data.material1 != null && req.asOne().equals(InventoryHelpers.stripIFUUID(data.material1.asOne()))) {
                        if (data.material1.getAmount() < req.getAmount()) {
                            return false;
                        }
                    } else if (data.material2 != null && req.asOne().equals(InventoryHelpers.stripIFUUID(data.material2.asOne()))) {
                        if (data.material2.getAmount() < req.getAmount()) {
                            return false;
                        }
                    } else {
                        return false;
                    }
                }
                return true;
            }

            private void generateSequence() {
                sequence = sequenceFor(ForgeRecipes.getRecipe(data.selectedRecipe), data.hammer);
            }

            private void showSequence(int step) {
                if (step >= sequence.size()) {
                    startPlayerInput();
                    return;
                }

                removeItem(0, 0);
                if (focus) showActions(EnumSet.noneOf(ForgeAction.class));
                showTempMessage("", Material.GRAY_STAINED_GLASS_PANE, t -> {
                    removeItem(0, 0);
                    ForgeAction action = sequence.get(step);

                    ItemStack display =
                            ItemEditor.editMeta(itemForAction(action).clone(),
                                    m -> {
                                        m.itemName(Component.text("Watch: " + action.name()));
                                        m.setRarity(ItemRarity.COMMON);
                                    });

                    addItem(new GuiItem(display, e -> e.setCancelled(true)), 0, 0);
                    if (focus) showActions(EnumSet.of(action));
                    update();
                }, 1);

                Bukkit.getScheduler().runTaskLater(plugin, t ->
                        showSequence(step + 1), 20);
            }

            private void startPlayerInput() {
                playing = true;
                index = 0;
                if (focus) showActions(EnumSet.allOf(ForgeAction.class));

                removeItem(0, 0);
                addItem(new GuiItem(
                        ItemEditor.editMeta(ItemStack.of(Material.YELLOW_STAINED_GLASS_PANE),
                                m -> m.itemName(Component.text("Your turn!"))),
                        e -> e.setCancelled(true)
                ), 0, 0);

                update();
            }

            public void onActionButtonPressed(ForgeAction clicked) {
                if (!playing) return;
                var player = (Player) gui.getViewers().getFirst();

                if (data.hammer == null) {
                    showTempMessage("Hammer Missing!", Material.BARRIER, t -> {
                        showStartButton();
                        update();
                    });
                    playing = lockIn = false;
                    return;
                }

                var recipe = ForgeRecipes.getRecipe(data.selectedRecipe);
                var mat1Miss = data.material1 == null || data.material1.isEmpty();
                var mat2Miss = data.material2 == null || data.material2.isEmpty();
                if (recipe.itemsRequirement.size() == 2) {
                    if (mat1Miss || mat2Miss) {
                        showTempMessage("Material Missing!", Material.BARRIER, t -> {
                            showStartButton();
                            update();
                        });
                        playing = lockIn = false;
                        return;
                    }
                } else {
                    if (mat1Miss && mat2Miss) {
                        showTempMessage("Material Missing!", Material.BARRIER, t -> {
                            showStartButton();
                            update();
                        });
                        playing = lockIn = false;
                        return;
                    }
                }

                // read this first, the last hit can break the hammer
                int economic = EconomicEnchantment.level(data.hammer);
                InventoryHelpers.damageToolConsiderUnbreaking(player, data.hammer);
                if (data.hammer.isEmpty()) {
                    data.hammer = null;
                    save();
                    hammerSlot.checkEmpty();
                    update();
                }

                ForgeAction needed = sequence.get(index);
                if (clicked != needed) {
                    playing = lockIn = false;
                    showTempMessage("Wrong Action!", Material.BARRIER, t -> {
                        showStartButton();
                        update();
                    });
                    return;
                }

                showTempMessage("Good!", Material.LIME_STAINED_GLASS_PANE, t -> {
                    removeItem(0, 0);
                    addItem(new GuiItem(
                            ItemEditor.editMeta(ItemStack.of(Material.YELLOW_STAINED_GLASS_PANE),
                                    m -> m.itemName(Component.text("Your turn!"))),
                            e -> e.setCancelled(true)
                    ), 0, 0);
                    update();
                });
                index++;

                if (index >= sequence.size()) {
                    playing = lockIn = false;
                    showTempMessage("Success!", Material.EMERALD, t -> {
                        showStartButton();
                        update();
                    });

                    ItemStack saved = EconomicEnchantment.saves(economic) ? EconomicEnchantment.materialToSave(recipe.itemsRequirement) : null;
                    if (saved != null) player.sendActionBar(Component.text("Economic saved one ").append(saved.effectiveName()));
                    for (var req : recipe.itemsRequirement) {
                        int amount = req == saved ? Math.max(req.getAmount() - 1, 0) : req.getAmount();
                        if (data.material1 != null && req.asOne().equals(InventoryHelpers.stripIFUUID(data.material1.asOne()))) {
                            data.material1.add(-amount);
                            if (data.material1.isEmpty()) matSlot1.checkEmpty();
                        } else if (data.material2 != null && req.asOne().equals(InventoryHelpers.stripIFUUID(data.material2.asOne()))) {
                            data.material2.add(-amount);
                            if (data.material2.isEmpty()) matSlot2.checkEmpty();
                        }
                    }

                    update();

                    block.getWorld().dropItemNaturally(block.getLocation().add(0, 1, 0).toCenterLocation(), recipe.output);
                    gui.getViewers().getFirst().closeInventory();
                    for (var rule : ForgeRecipes.rules) {
                        if (rule.items().stream().anyMatch(granted -> granted.isSimilar(recipe.output)))
                            rule.grant().accept(player);
                    }

                    save();

                    Bukkit.getScheduler().runTaskLater(plugin, r -> {
                        showStartButton();
                        update();
                    }, 20);
                }
            }


            private void showTempMessage(String msg, Material mat, Consumer<BukkitTask> showAfter, int... ticks) {
                removeItem(0, 0);
                addItem(new GuiItem(
                        ItemEditor.editMeta(ItemStack.of(mat),
                                m -> m.itemName(Component.text(msg))
                        ),
                        e -> e.setCancelled(true)
                ), 0, 0);
                update();

                if (ticks.length > 0) {
                    Bukkit.getScheduler().runTaskLater(plugin, showAfter, ticks[0]);
                } else {
                    Bukkit.getScheduler().runTaskLater(plugin, showAfter, 20);
                }
            }

        };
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
                        CustomBlocks.isIronForge(block),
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
            actionItems.put(action, new GuiItem(itemForAction(action), e -> {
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

    private void showActions(Set<ForgeAction> visible) {
        actionPane.clear();
        for (ForgeAction action : ForgeAction.values()) {
            if (visible.contains(action)) actionPane.addItem(actionItems.get(action), action.ordinal(), 0);
        }
        update();
    }

    private static boolean focusOn(Player player) {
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
                    Component.text("Click to switch").color(NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false)));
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
    private static List<ForgeAction> sequenceFor(ForgeRecipes.ForgeRecipe recipe, ItemStack hammer) {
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
            meta.itemName(Component.text("Selected Recipe - " + name.content()));
            ForgeRecipes.recipeLore(meta, finalRecipe, ForgeRecipes.getReduction(data.hammer));
            meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
        });
    }

    private void cycleRecipe() {
        data.selectedRecipe = ForgeRecipes.getNextRecipeKey(data.selectedRecipe);
        save();
    }

    private void update() {
        gui.update();
    }

    private void save() {
        ForgeStorage.save(block, data, plugin);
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

    private final ItemStack hammerActionItem = ItemEditor.editMeta(ItemStack.of(Material.MACE),
            meta -> {
                meta.itemName(Component.text("Hammer"));
                meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
                meta.setRarity(ItemRarity.COMMON);
            });
    private final ItemStack punchActionItem = ItemEditor.editMeta(ItemStack.of(Material.POINTED_DRIPSTONE),
            meta -> meta.itemName(Component.text("Punch")));
    private final ItemStack tightenActionItem = ItemEditor.editMeta(ItemStack.of(Material.SHEARS),
            meta -> meta.itemName(Component.text("Tighten")));
    private final ItemStack bendActionItem = ItemEditor.editDataComponent(ItemEditor.editMeta(ItemStack.of(Material.GOAT_HORN),
                    meta -> {
                        meta.itemName(Component.text("Bend"));
                        meta.setRarity(ItemRarity.COMMON);
                    }),
            item -> item.unsetData(DataComponentTypes.INSTRUMENT));
    private final ItemStack polishActionItem = ItemEditor.editMeta(ItemStack.of(Material.PAPER),
            meta -> meta.itemName(Component.text("Polish")));

    private enum ForgeAction {
        HAMMER,
        PUNCH,
        TIGHTEN,
        BEND,
        POLISH
    }

    private ItemStack itemForAction(ForgeAction action) {
        return switch (action) {
            case HAMMER -> hammerActionItem;
            case PUNCH -> punchActionItem;
            case TIGHTEN -> tightenActionItem;
            case BEND -> bendActionItem;
            case POLISH -> polishActionItem;
        };
    }
}
