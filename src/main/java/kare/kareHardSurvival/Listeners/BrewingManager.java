package kare.kareHardSurvival.Listeners;

import kare.kareHardSurvival.Helpers.FlagHelper;
import org.bukkit.block.BrewingStand;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.BrewEvent;
import org.bukkit.plugin.Plugin;

public class BrewingManager implements Listener {
    static Plugin plugin;

    public BrewingManager(Plugin plugin) {
        BrewingManager.plugin = plugin;
    }

    @EventHandler
    public void onBrewStart(BrewEvent event) {
        var stand = (BrewingStand) event.getBlock().getState();
        var used = stand.getInventory().getIngredient();

        if (used == null)
            return;

        if (FlagHelper.hasFlag(used, FlagHelper.flagNoPotion)) {
            event.setCancelled(true);
        }
    }
}
