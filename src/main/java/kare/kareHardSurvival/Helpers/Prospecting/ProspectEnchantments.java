package kare.kareHardSurvival.Helpers.Prospecting;

import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import kare.kareHardSurvival.Helpers.FlagHelper;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.enchantments.EnchantmentOffer;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.enchantment.EnchantItemEvent;
import org.bukkit.event.enchantment.PrepareItemEnchantEvent;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.inventory.ItemStack;

public class ProspectEnchantments implements Listener {
    private static final NamespacedKey FAR_SIGHT = NamespacedKey.fromString("karehardsurvival:far_sight");

    private static Enchantment farSight() {
        return RegistryAccess.registryAccess().getRegistry(RegistryKey.ENCHANTMENT).get(FAR_SIGHT);
    }

    public static int farSightLevel(ItemStack tool) {
        Enchantment farSight = farSight();
        return farSight == null || tool == null || tool.isEmpty() ? 0 : tool.getEnchantmentLevel(farSight);
    }

    private static boolean isProspector(ItemStack item) {
        return item != null && FlagHelper.hasFlag(item, FlagHelper.flagProspect);
    }

    public static void removeUnlessProspector(ItemStack item) {
        Enchantment farSight = farSight();
        if (farSight != null && item.containsEnchantment(farSight) && !isProspector(item)) item.removeEnchantment(farSight);
    }

    @EventHandler
    public void onPrepare(PrepareItemEnchantEvent event) {
        Enchantment farSight = farSight();
        if (farSight == null || isProspector(event.getItem())) return;

        for (EnchantmentOffer offer : event.getOffers()) {
            if (offer != null && offer.getEnchantment().equals(farSight)) {
                offer.setEnchantment(Enchantment.EFFICIENCY);
                offer.setEnchantmentLevel(1);
            }
        }
    }

    @EventHandler
    public void onEnchant(EnchantItemEvent event) {
        Enchantment farSight = farSight();
        if (farSight == null || isProspector(event.getItem())) return;

        var toAdd = event.getEnchantsToAdd();
        if (toAdd.keySet().removeIf(enchantment -> enchantment.equals(farSight)) && toAdd.isEmpty()) {
            toAdd.put(Enchantment.EFFICIENCY, 1);
        }
    }

    @EventHandler
    public void onAnvil(PrepareAnvilEvent event) {
        ItemStack result = event.getResult();
        if (result != null && farSightLevel(result) > 0 && !isProspector(result)) event.setResult(null);
    }
}
