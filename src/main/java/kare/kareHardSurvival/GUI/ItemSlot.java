package kare.kareHardSurvival.GUI;

import com.github.stefvanschie.inventoryframework.gui.GuiItem;
import com.github.stefvanschie.inventoryframework.pane.StaticPane;
import com.github.stefvanschie.inventoryframework.pane.util.Slot;
import kare.kareHardSurvival.Helpers.InventoryHelpers;
import org.bukkit.entity.HumanEntity;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Predicate;

public final class ItemSlot {
    private final StaticPane pane = new StaticPane(1, 1);
    private final ItemStack emptyState;
    private final Predicate<ItemStack> accept;
    private final Consumer<ItemStack> onChange;
    private final Runnable refresh;
    private BiFunction<ItemStack, HumanEntity, ItemStack> onTake = (held, who) -> InventoryHelpers.stripIFUUID(held);
    private ItemStack item;

    public ItemSlot(ItemStack initial, ItemStack emptyState, Predicate<ItemStack> accept, Consumer<ItemStack> onChange,
                    Runnable refresh) {
        this.item = initial;
        this.emptyState = emptyState;
        this.accept = accept;
        this.onChange = onChange;
        this.refresh = refresh;

        pane.addItem(new GuiItem(initial == null ? emptyState : initial, this::click), 0, 0);
        pane.setOnClick(e -> checkEmpty());
    }

    public ItemSlot takeWith(BiFunction<ItemStack, HumanEntity, ItemStack> onTake) {
        this.onTake = onTake;
        return this;
    }

    public void empty() {
        show(emptyState);
    }

    public ItemStack get() {
        return item;
    }

    public void set(ItemStack stack) {
        boolean none = stack == null || stack.isEmpty();
        item = none ? ItemStack.empty() : stack;
        onChange.accept(item);
        show(none ? emptyState : stack);
    }

    public StaticPane pane() {
        return pane;
    }

    // recipes can consume the shown stack
    public void checkEmpty() {
        var shown = pane.getItem(Slot.fromIndex(0));
        if (shown == null || shown.getItem().isEmpty()) show(emptyState);
    }

    private void click(InventoryClickEvent e) {
        e.setCancelled(true);

        ItemStack cursor = e.getCursor();
        ItemStack current = e.getCurrentItem();
        boolean slotIsEmpty = current == null || current.isEmpty() || InventoryHelpers.stripIFUUID(current).equals(emptyState);

        if (!cursor.isEmpty()) {
            ItemStack newCursor = slotIsEmpty || item == null ? ItemStack.empty() : InventoryHelpers.stripIFUUID(item);
            if (!accept.test(cursor)) return;

            item = cursor;
            onChange.accept(cursor);
            e.getView().setCursor(newCursor);
            show(cursor);
            return;
        }

        if (!slotIsEmpty) {
            e.getView().setCursor(onTake.apply(item, e.getWhoClicked()));
            item = ItemStack.empty();
            onChange.accept(item);
            show(emptyState);
        }
    }

    private void show(ItemStack stack) {
        pane.removeItem(0, 0);
        pane.addItem(new GuiItem(stack, this::click), 0, 0);
        refresh.run();
    }
}
