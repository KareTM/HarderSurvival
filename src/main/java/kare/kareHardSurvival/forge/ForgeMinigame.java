package kare.kareHardSurvival.forge;

import com.github.stefvanschie.inventoryframework.gui.GuiItem;
import com.github.stefvanschie.inventoryframework.pane.StaticPane;
import kare.kareHardSurvival.item.ItemEditor;
import kare.kareHardSurvival.ui.ItemSlot;
import kare.kareHardSurvival.util.InventoryHelpers;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemRarity;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.EnumSet;
import java.util.List;
import java.util.function.Consumer;

// The start button in the forge's middle slot and the game behind it: watch the sequence, then repeat it on the bottom row
final class ForgeMinigame extends StaticPane {
    private final ForgeGUI host;
    private final ForgeGUI.ForgeData data;
    private final Plugin plugin;
    private final ItemSlot hammerSlot;
    private final ItemSlot matSlot1;
    private final ItemSlot matSlot2;

    ForgeMinigame(ForgeGUI host, Plugin plugin, ItemSlot hammerSlot, ItemSlot matSlot1, ItemSlot matSlot2) {
        super(1, 1);
        this.host = host;
        this.data = host.data();
        this.plugin = plugin;
        this.hammerSlot = hammerSlot;
        this.matSlot1 = matSlot1;
        this.matSlot2 = matSlot2;
        showStartButton();
    }

    private List<ForgeAction> sequence;
    private int index = 0;
    private boolean playing = false;
    boolean lockIn = false;
    private boolean focus = false;

    private void showStartButton() {
        removeItem(0, 0);
        addItem(new GuiItem(
                ItemEditor.editMeta(ItemStack.of(Material.ANVIL),
                        m -> {
                            m.itemName(Component.text("Start Forging"));
                            m.lore(List.of(Component.text("Shift click to skip action sequence display").
                                    decoration(TextDecoration.ITALIC, false).color(NamedTextColor.GRAY)));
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
                host.update();
            });
            return;
        }

        lockIn = true;
        focus = ForgeGUI.focusOn((Player) e.getWhoClicked());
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
        sequence = ForgeGUI.sequenceFor(ForgeRecipes.getRecipe(data.selectedRecipe), data.hammer);
    }

    private void showSequence(int step) {
        if (step >= sequence.size()) {
            startPlayerInput();
            return;
        }

        removeItem(0, 0);
        if (focus) host.showActions(EnumSet.noneOf(ForgeAction.class));
        showTempMessage("", Material.GRAY_STAINED_GLASS_PANE, t -> {
            removeItem(0, 0);
            ForgeAction action = sequence.get(step);

            ItemStack display =
                    ItemEditor.editMeta(action.icon(),
                            m -> {
                                m.itemName(Component.text("Watch: " + action.name()).color(action.color()));
                                m.setRarity(ItemRarity.COMMON);
                            });

            addItem(new GuiItem(display, e -> e.setCancelled(true)), 0, 0);
            if (focus) host.showActions(EnumSet.of(action));
            host.update();
        }, 1);

        Bukkit.getScheduler().runTaskLater(plugin, t ->
                showSequence(step + 1), 20);
    }

    private void startPlayerInput() {
        playing = true;
        index = 0;
        if (focus) host.showActions(EnumSet.allOf(ForgeAction.class));

        removeItem(0, 0);
        addItem(new GuiItem(
                ItemEditor.editMeta(ItemStack.of(Material.YELLOW_STAINED_GLASS_PANE),
                        m -> m.itemName(Component.text("Your turn!"))),
                e -> e.setCancelled(true)
        ), 0, 0);

        host.update();
    }

    public void onActionButtonPressed(ForgeAction clicked) {
        if (!playing) return;
        var player = (Player) host.firstViewer();

        if (data.hammer == null) {
            showTempMessage("Hammer Missing!", Material.BARRIER, t -> {
                showStartButton();
                host.update();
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
                    host.update();
                });
                playing = lockIn = false;
                return;
            }
        } else {
            if (mat1Miss && mat2Miss) {
                showTempMessage("Material Missing!", Material.BARRIER, t -> {
                    showStartButton();
                    host.update();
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
            host.save();
            hammerSlot.checkEmpty();
            host.update();
        }

        ForgeAction needed = sequence.get(index);
        if (clicked != needed) {
            playing = lockIn = false;
            showTempMessage("Wrong Action!", Material.BARRIER, t -> {
                showStartButton();
                host.update();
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
            host.update();
        });
        index++;

        if (index >= sequence.size()) {
            playing = lockIn = false;
            showTempMessage("Success!", Material.EMERALD, t -> {
                showStartButton();
                host.update();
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

            host.update();

            host.block().getWorld().dropItemNaturally(host.block().getLocation().add(0, 1, 0).toCenterLocation(), recipe.output);
            host.firstViewer().closeInventory();
            for (var rule : ForgeRecipes.rules) {
                if (rule.items().stream().anyMatch(granted -> granted.isSimilar(recipe.output)))
                    rule.grant().accept(player);
            }

            host.save();

            Bukkit.getScheduler().runTaskLater(plugin, r -> {
                showStartButton();
                host.update();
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
        host.update();

        if (ticks.length > 0) {
            Bukkit.getScheduler().runTaskLater(plugin, showAfter, ticks[0]);
        } else {
            Bukkit.getScheduler().runTaskLater(plugin, showAfter, 20);
        }
    }
}
