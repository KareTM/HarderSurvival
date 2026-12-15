package kare.kareHardSurvival.pouch;

import kare.kareHardSurvival.KareHardSurvival;
import kare.kareHardSurvival.item.ItemEditor;
import kare.kareHardSurvival.ui.GuiKit;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

// Taking one item out of someone else's worn pouch, from behind
public class Pickpocket implements Listener {
    static final Plugin plugin = KareHardSurvival.get();

    private static final NamespacedKey readyAtKey = new NamespacedKey(plugin, "pouch_ready_at");
    private static final long COOLDOWN_MILLIS = 60_000;
    // cosine of the widest angle off straight behind
    private static final double BEHIND = -0.5;
    private static final double REACH_SQUARED = 9;

    // victim to thief, one thief at a time
    private static final Map<UUID, UUID> thieves = new HashMap<>();

    private static final class Holder implements InventoryHolder {
        private final UUID victim;
        private Inventory inventory;

        private Holder(UUID victim) {
            this.victim = victim;
        }

        @Override
        public @NotNull Inventory getInventory() {
            return inventory;
        }
    }

    private static boolean onCooldown(ItemStack pouch) {
        Long readyAt = pouch.getItemMeta().getPersistentDataContainer().get(readyAtKey, PersistentDataType.LONG);
        return readyAt != null && readyAt > System.currentTimeMillis();
    }

    private static void startCooldown(Player victim) {
        ItemStack pouch = PouchManager.worn(victim);
        if (!PouchManager.isPouch(pouch)) return;

        long readyAt = System.currentTimeMillis() + COOLDOWN_MILLIS;
        ItemEditor.editMeta(pouch, meta -> meta.getPersistentDataContainer().set(readyAtKey, PersistentDataType.LONG, readyAt));
        victim.getInventory().setItem(EquipmentSlot.LEGS, pouch);
    }

    private static boolean isBehind(Player victim, Player thief) {
        Vector facing = victim.getLocation().getDirection().setY(0);
        Vector toThief = thief.getLocation().toVector().subtract(victim.getLocation().toVector());
        if (toThief.lengthSquared() > REACH_SQUARED) return false;

        toThief.setY(0);
        if (facing.lengthSquared() < 1e-6 || toThief.lengthSquared() < 1e-6) return false;
        return facing.normalize().dot(toThief.normalize()) < BEHIND;
    }

    private static void closeLater(Player player) {
        Bukkit.getScheduler().runTask(plugin, () -> player.closeInventory());
    }

    // the owner opening the pouch or leaving puts the thief out
    static void interrupt(UUID victim) {
        UUID thief = thieves.remove(victim);
        if (thief == null) return;

        Player player = Bukkit.getPlayer(thief);
        if (player != null) closeLater(player);
    }

    @EventHandler(ignoreCancelled = true)
    public void onInteract(PlayerInteractEntityEvent event) {
        // this event and its At subclass can both arrive for one click, the open view tells them apart
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (!(event.getRightClicked() instanceof Player victim)) return;

        Player thief = event.getPlayer();
        if (!thief.isSneaking() || !thief.getInventory().getItemInMainHand().isEmpty()) return;

        ItemStack pouch = PouchManager.worn(victim);
        if (!PouchManager.isPouch(pouch)) return;

        event.setCancelled(true);
        if (thieves.containsKey(victim.getUniqueId())) return;
        if (victim.getOpenInventory().getTopInventory().getHolder() instanceof PouchManager.PouchHolder) return;

        if (!isBehind(victim, thief)) {
            thief.sendActionBar(Component.text("Get behind them"));
            return;
        }
        if (onCooldown(pouch)) {
            thief.sendActionBar(Component.text("Their pouch was disturbed recently"));
            return;
        }

        var holder = new Holder(victim.getUniqueId());
        Inventory inventory = Bukkit.createInventory(holder, InventoryType.DROPPER, GuiKit.pouchTitle("Pickpocketing " + victim.getName()));
        holder.inventory = inventory;
        inventory.setContents(PouchManager.read(pouch));
        thieves.put(victim.getUniqueId(), thief.getUniqueId());
        thief.openInventory(inventory);
        victim.playSound(victim.getLocation(), Sound.BLOCK_BELL_USE, 1.0f, 1.2f);
    }

    @EventHandler(ignoreCancelled = true)
    public void onClick(InventoryClickEvent event) {
        var top = event.getView().getTopInventory();
        if (!(top.getHolder() instanceof Holder holder)) return;

        event.setCancelled(true);
        if (event.getClickedInventory() != top || !(event.getWhoClicked() instanceof Player thief)) return;

        take(thief, holder, event.getSlot());
    }

    @EventHandler(ignoreCancelled = true)
    public void onDrag(InventoryDragEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof Holder) event.setCancelled(true);
    }

    // one item, then the pouch is shut for a minute
    private void take(Player thief, Holder holder, int slot) {
        Player victim = Bukkit.getPlayer(holder.victim);
        ItemStack pouch = victim == null ? null : PouchManager.worn(victim);
        boolean ownerHasItOpen = victim != null && victim.getOpenInventory().getTopInventory().getHolder() instanceof PouchManager.PouchHolder;
        if (!PouchManager.isPouch(pouch) || ownerHasItOpen) {
            closeLater(thief);
            return;
        }

        ItemStack[] contents = PouchManager.read(pouch);
        ItemStack stack = slot < contents.length ? contents[slot] : null;
        if (stack == null || stack.isEmpty()) {
            closeLater(thief);
            return;
        }

        ItemStack taken = stack.asOne();
        stack.subtract();
        if (stack.getAmount() <= 0) contents[slot] = null;
        PouchManager.write(pouch, contents);
        victim.getInventory().setItem(EquipmentSlot.LEGS, pouch);
        startCooldown(victim);

        thief.getInventory().addItem(taken).values()
                .forEach(left -> thief.getWorld().dropItemNaturally(thief.getLocation(), left));
        closeLater(thief);
    }

    // a hit throws the thief out and shuts the pouch
    @EventHandler(ignoreCancelled = true)
    public void onDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player thief)) return;
        if (!(thief.getOpenInventory().getTopInventory().getHolder() instanceof Holder holder)) return;

        Player victim = Bukkit.getPlayer(holder.victim);
        if (victim != null) startCooldown(victim);
        closeLater(thief);
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        if (!(event.getInventory().getHolder() instanceof Holder holder)) return;

        thieves.remove(holder.victim, event.getPlayer().getUniqueId());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        interrupt(event.getPlayer().getUniqueId());
    }
}
