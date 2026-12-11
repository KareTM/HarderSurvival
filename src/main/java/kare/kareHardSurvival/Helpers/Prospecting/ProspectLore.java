package kare.kareHardSurvival.Helpers.Prospecting;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.ItemLore;
import kare.kareHardSurvival.Helpers.FlagHelper;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.plugin.Plugin;

import java.util.ArrayList;
import java.util.List;

// the lore is stored on the item, so refresh it whenever the pick may have changed
public class ProspectLore implements Listener {
    private final Plugin plugin;

    public ProspectLore(Plugin plugin) {
        this.plugin = plugin;
    }

    public static boolean refresh(ItemStack tool) {
        if (tool == null || tool.isEmpty() || !FlagHelper.hasFlag(tool, FlagHelper.flagProspect)) return false;

        ProspectSettings settings = ProspectSettings.of(tool);
        List<Component> lines = new ArrayList<>();
        if (!tool.getEnchantments().isEmpty()) lines.add(Component.empty());
        lines.add(line("Prospecting Cooldown - " + settings.cooldownText()));
        lines.add(line("Prospecting Range - " + settings.radius()));

        ItemLore current = tool.getData(DataComponentTypes.LORE);
        if (current != null && current.lines().equals(lines)) return false;
        tool.setData(DataComponentTypes.LORE, ItemLore.lore(lines));
        return true;
    }

    public static void refreshAll(Player player) {
        PlayerInventory inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (refresh(stack)) inventory.setItem(slot, stack);
        }
    }

    private static Component line(String text) {
        return Component.text(text).decoration(TextDecoration.ITALIC, false).color(NamedTextColor.GRAY);
    }

    private void later(Player player) {
        plugin.getServer().getScheduler().runTask(plugin, () -> {
            if (player.isOnline()) refreshAll(player);
        });
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onAnvil(PrepareAnvilEvent event) {
        ItemStack result = event.getResult();
        if (refresh(result)) event.setResult(result);
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        later(event.getPlayer());
    }

    @EventHandler
    public void onHeld(PlayerItemHeldEvent event) {
        later(event.getPlayer());
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (event.getWhoClicked() instanceof Player player) later(player);
    }
}
