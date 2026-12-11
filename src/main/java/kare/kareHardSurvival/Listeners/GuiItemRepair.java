package kare.kareHardSurvival.Listeners;

import com.github.stefvanschie.inventoryframework.gui.type.util.Gui;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.ItemAttributeModifiers;
import kare.kareHardSurvival.Helpers.FlagHelper;
import kare.kareHardSurvival.Items.ItemRegistry;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

// InventoryFramework flattens attribute tooltips, put them back
public class GuiItemRepair implements Listener {
    private final Map<String, Optional<ItemAttributeModifiers>> attributesById = new HashMap<>();

    @EventHandler(priority = EventPriority.MONITOR)
    public void onClose(InventoryCloseEvent event) {
        if (!isGui(event.getInventory()) || !(event.getPlayer() instanceof Player player)) return;

        PlayerInventory inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (restore(stack)) inventory.setItem(slot, stack);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onDrop(PlayerDropItemEvent event) {
        if (!isGui(event.getPlayer().getOpenInventory().getTopInventory())) return;

        ItemStack stack = event.getItemDrop().getItemStack();
        if (restore(stack)) event.getItemDrop().setItemStack(stack);
    }

    private static boolean isGui(Inventory inventory) {
        InventoryHolder holder = inventory.getHolder();
        return Gui.getGui(inventory) != null || holder instanceof Gui;
    }

    private boolean restore(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;

        String id = FlagHelper.getItemId(stack);
        if (id == null) return false;

        ItemAttributeModifiers attributes = attributesById
                .computeIfAbsent(id, key -> Optional.ofNullable(ItemRegistry.create(key))
                        .map(fresh -> fresh.getData(DataComponentTypes.ATTRIBUTE_MODIFIERS)))
                .orElse(null);
        if (attributes == null) return false;

        stack.setData(DataComponentTypes.ATTRIBUTE_MODIFIERS, attributes);
        return true;
    }
}
