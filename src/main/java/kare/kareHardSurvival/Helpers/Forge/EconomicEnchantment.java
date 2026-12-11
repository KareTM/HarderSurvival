package kare.kareHardSurvival.Helpers.Forge;

import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import kare.kareHardSurvival.Helpers.FlagHelper;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

// keeps one of the main material, never sticks
public class EconomicEnchantment implements Listener {
    private static final NamespacedKey KEY = NamespacedKey.fromString("karehardsurvival:economic");
    private static final double[] SAVE_CHANCE = {0, 0.25, 0.5, 1.0};

    public static Enchantment enchantment() {
        return RegistryAccess.registryAccess().getRegistry(RegistryKey.ENCHANTMENT).get(KEY);
    }

    // 0 until the datapack is loaded
    public static int level(ItemStack tool) {
        if (tool == null || tool.isEmpty()) return 0;
        Enchantment economic = enchantment();
        return economic == null ? 0 : tool.getEnchantmentLevel(economic);
    }

    public static boolean saves(int level) {
        if (level <= 0) return false;
        return ThreadLocalRandom.current().nextDouble() < SAVE_CHANCE[Math.min(level, SAVE_CHANCE.length - 1)];
    }

    public static ItemStack materialToSave(List<ItemStack> requirements) {
        for (ItemStack requirement : requirements) {
            if (requirement.getType() != Material.STICK) return requirement;
        }
        return requirements.getFirst();
    }

    public static void removeUnlessHammer(ItemStack item) {
        Enchantment economic = enchantment();
        if (economic != null && item.containsEnchantment(economic) && !FlagHelper.hasFlag(item, FlagHelper.flagHammer)) {
            item.removeEnchantment(economic);
        }
    }

    @EventHandler
    public void onAnvil(PrepareAnvilEvent event) {
        ItemStack result = event.getResult();
        if (result != null && level(result) > 0 && !FlagHelper.hasFlag(result, FlagHelper.flagHammer)) {
            event.setResult(null);
        }
    }
}
