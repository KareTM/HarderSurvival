package kare.kareHardSurvival.Listeners;

import kare.kareHardSurvival.Advancements.AdvancementManager;
import kare.kareHardSurvival.Helpers.FlagHelper;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.enchantment.EnchantItemEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

public class EnchantAdvancementManager implements Listener {
    private final Plugin plugin;

    public EnchantAdvancementManager(Plugin plugin) {
        this.plugin = plugin;
    }

    private static void check(Player player, ItemStack item) {
        if (item == null || item.isEmpty() || item.getEnchantments().isEmpty()) return;

        if (FlagHelper.hasFlag(item, FlagHelper.flagHammer)) AdvancementManager.HammerEnchants.grant(player);
        if (FlagHelper.hasFlag(item, FlagHelper.flagProspect)) AdvancementManager.ProspectEnchants.grant(player);
    }

    @EventHandler
    public void onHeld(PlayerItemHeldEvent event) {
        check(event.getPlayer(), event.getPlayer().getInventory().getItem(event.getNewSlot()));
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        check(player, event.getCurrentItem());
        check(player, event.getCursor());
    }

    @EventHandler
    public void onPickup(EntityPickupItemEvent event) {
        if (event.getEntity() instanceof Player player) check(player, event.getItem().getItemStack());
    }

    // enchants apply after the event, look a tick later
    @EventHandler
    public void onEnchant(EnchantItemEvent event) {
        Bukkit.getScheduler().runTask(plugin, () -> check(event.getEnchanter(), event.getItem()));
    }
}
