package kare.kareHardSurvival.pouch;

import kare.kareHardSurvival.KareHardSurvival;
import kare.kareHardSurvival.item.ItemEditor;
import kare.kareHardSurvival.recipe.RecipeKeyList;
import kare.kareHardSurvival.ui.GuiKit;
import kare.kareHardSurvival.util.FlagHelper;
import org.bukkit.Bukkit;
import org.bukkit.Keyed;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.Tag;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BundleMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

// The leather pouch: a worn backpack whose contents live in the item
public class PouchManager implements Listener {
    static final Plugin plugin = KareHardSurvival.get();

    private static final String POUCH_ID = "leather_pouch";
    private static final NamespacedKey contentsKey = new NamespacedKey(plugin, "pouch_contents");

    static final class PouchHolder implements InventoryHolder {
        private Inventory inventory;

        @Override
        public @NotNull Inventory getInventory() {
            return inventory;
        }
    }

    public static boolean isPouch(ItemStack item) {
        return item != null && POUCH_ID.equals(FlagHelper.getItemId(item));
    }

    private static boolean isFilledBundle(ItemStack item) {
        return item != null && Tag.ITEMS_BUNDLES.isTagged(item.getType())
                && item.getItemMeta() instanceof BundleMeta bundle && bundle.hasItems();
    }

    // a pouch does not go in a pouch
    private static boolean refused(ItemStack item) {
        return isPouch(item);
    }

    static ItemStack[] read(ItemStack pouch) {
        byte[] bytes = pouch.getItemMeta().getPersistentDataContainer().get(contentsKey, PersistentDataType.BYTE_ARRAY);
        return bytes == null ? new ItemStack[9] : ItemStack.deserializeItemsFromBytes(bytes);
    }

    static void write(ItemStack pouch, ItemStack[] contents) {
        byte[] bytes = ItemStack.serializeItemsAsBytes(contents);
        ItemEditor.editMeta(pouch, meta -> meta.getPersistentDataContainer().set(contentsKey, PersistentDataType.BYTE_ARRAY, bytes));
    }

    static ItemStack worn(Player player) {
        return player.getInventory().getItem(EquipmentSlot.LEGS);
    }

    // the one way in: sneak and swap hands with both of them empty
    @EventHandler
    public void onSwapHands(PlayerSwapHandItemsEvent event) {
        Player player = event.getPlayer();
        if (!player.isSneaking() || !isPouch(worn(player))) return;
        if (!player.getInventory().getItemInMainHand().isEmpty() || !player.getInventory().getItemInOffHand().isEmpty()) return;

        event.setCancelled(true);
        open(player, worn(player));
    }

    private void open(Player player, ItemStack pouch) {
        // opening it yourself puts a thief out
        Pickpocket.interrupt(player.getUniqueId());

        var holder = new PouchHolder();
        Inventory inventory = Bukkit.createInventory(holder, InventoryType.DROPPER, GuiKit.pouchTitle("Leather Pouch"));
        holder.inventory = inventory;
        inventory.setContents(read(pouch));
        player.openInventory(inventory);
        player.playSound(player.getLocation(), Sound.ITEM_ARMOR_EQUIP_LEATHER, 0.8f, 1.0f);
    }

    @EventHandler(ignoreCancelled = true)
    public void onClick(InventoryClickEvent event) {
        var top = event.getView().getTopInventory();
        if (!(top.getHolder() instanceof PouchHolder)) return;

        Player player = (Player) event.getWhoClicked();
        boolean inTop = event.getClickedInventory() == top;

        // the worn pouch has to stay where it is while it is open
        boolean refuse = isPouch(event.getCurrentItem()) || isPouch(event.getCursor());
        if (inTop && refused(event.getCursor())) refuse = true;
        if (!inTop && event.getAction() == InventoryAction.MOVE_TO_OTHER_INVENTORY && refused(event.getCurrentItem())) refuse = true;
        if (inTop && event.getClick() == ClickType.NUMBER_KEY && refused(player.getInventory().getItem(event.getHotbarButton()))) refuse = true;
        if (inTop && event.getClick() == ClickType.SWAP_OFFHAND && refused(player.getInventory().getItemInOffHand())) refuse = true;

        if (refuse) {
            event.setCancelled(true);
            return;
        }

        Bukkit.getScheduler().runTask(plugin, () -> save(player, top));
    }

    @EventHandler(ignoreCancelled = true)
    public void onDrag(InventoryDragEvent event) {
        var top = event.getView().getTopInventory();
        if (!(top.getHolder() instanceof PouchHolder)) return;

        boolean intoPouch = event.getRawSlots().stream().anyMatch(slot -> slot < top.getSize());
        if (intoPouch && refused(event.getOldCursor())) {
            event.setCancelled(true);
            return;
        }

        Bukkit.getScheduler().runTask(plugin, () -> save((Player) event.getWhoClicked(), top));
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        var top = event.getInventory();
        if (!(top.getHolder() instanceof PouchHolder)) return;

        save((Player) event.getPlayer(), top);
    }

    // every click already saved into the item, so a pouch that is gone by now (death) took its contents with it
    private void save(Player player, Inventory inventory) {
        ItemStack pouch = worn(player);
        if (!isPouch(pouch)) return;

        write(pouch, inventory.getContents());
        player.getInventory().setItem(EquipmentSlot.LEGS, pouch);
    }

    @EventHandler
    public void onPrepare(PrepareItemCraftEvent event) {
        if (!(event.getRecipe() instanceof Keyed keyed) || !keyed.getKey().equals(RecipeKeyList.leatherPouch)) return;

        for (ItemStack item : event.getInventory().getMatrix()) {
            if (isFilledBundle(item)) {
                event.getInventory().setResult(null);
                return;
            }
        }
    }
}
