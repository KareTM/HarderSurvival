package kare.kareHardSurvival.Helpers.Forge;

import kare.kareHardSurvival.Helpers.FlagHelper;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.enchantments.EnchantmentOffer;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.enchantment.EnchantItemEvent;
import org.bukkit.event.enchantment.PrepareItemEnchantEvent;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public class HammerEnchanting implements Listener {
    private static final int FALLBACK_POWER = 15;

    private record Pick(Enchantment enchantment, int level) { }

    private static List<Enchantment> allowed() {
        List<Enchantment> list = new ArrayList<>(List.of(Enchantment.EFFICIENCY, Enchantment.UNBREAKING));
        Enchantment economic = EconomicEnchantment.enchantment();
        if (economic != null) list.add(economic);
        return list;
    }

    private static boolean isHammer(ItemStack item) {
        return item != null && FlagHelper.hasFlag(item, FlagHelper.flagHammer);
    }

    private static int levelFor(Enchantment enchantment, int power) {
        for (int level = enchantment.getMaxLevel(); level >= enchantment.getStartLevel(); level--) {
            if (power >= enchantment.getMinModifiedCost(level) && power <= enchantment.getMaxModifiedCost(level)) return level;
        }
        return 0;
    }

    private static Pick pick(int power) {
        List<Pick> fits = new ArrayList<>();
        int totalWeight = 0;
        for (Enchantment enchantment : allowed()) {
            int level = levelFor(enchantment, power);
            if (level > 0) {
                fits.add(new Pick(enchantment, level));
                totalWeight += enchantment.getWeight();
            }
        }
        if (fits.isEmpty()) return new Pick(Enchantment.UNBREAKING, 1);

        int roll = ThreadLocalRandom.current().nextInt(Math.max(totalWeight, 1));
        for (Pick fit : fits) {
            roll -= fit.enchantment().getWeight();
            if (roll < 0) return fit;
        }
        return fits.getFirst();
    }

    private static Pick axeFallback(int power) {
        return new Pick(Enchantment.EFFICIENCY, Math.max(levelFor(Enchantment.EFFICIENCY, power), 1));
    }

    @EventHandler
    public void onPrepare(PrepareItemEnchantEvent event) {
        boolean hammer = isHammer(event.getItem());
        Enchantment economic = EconomicEnchantment.enchantment();
        List<Enchantment> allowed = allowed();

        for (EnchantmentOffer offer : event.getOffers()) {
            if (offer == null) continue;
            boolean replace = hammer ? !allowed.contains(offer.getEnchantment()) : offer.getEnchantment().equals(economic);
            if (!replace) continue;

            Pick pick = hammer ? pick(offer.getCost()) : axeFallback(offer.getCost());
            offer.setEnchantment(pick.enchantment());
            offer.setEnchantmentLevel(pick.level());
        }
    }

    @EventHandler
    public void onEnchant(EnchantItemEvent event) {
        Map<Enchantment, Integer> toAdd = event.getEnchantsToAdd();
        if (isHammer(event.getItem())) {
            List<Enchantment> allowed = allowed();
            toAdd.keySet().removeIf(enchantment -> !allowed.contains(enchantment));
            if (toAdd.isEmpty()) {
                Pick pick = pick(event.getExpLevelCost());
                toAdd.put(pick.enchantment(), pick.level());
            }
        } else if (toAdd.keySet().removeIf(enchantment -> enchantment.equals(EconomicEnchantment.enchantment())) && toAdd.isEmpty()) {
            Pick pick = axeFallback(event.getExpLevelCost());
            toAdd.put(pick.enchantment(), pick.level());
        }
    }

    // for trades that copied axe enchants onto a hammer
    public static void restrictIfHammer(ItemStack item) {
        if (!isHammer(item) || item.getEnchantments().isEmpty()) return;

        List<Enchantment> allowed = allowed();
        for (Enchantment enchantment : List.copyOf(item.getEnchantments().keySet())) {
            if (!allowed.contains(enchantment)) item.removeEnchantment(enchantment);
        }
        if (item.getEnchantments().isEmpty()) {
            Pick pick = pick(FALLBACK_POWER);
            item.addUnsafeEnchantment(pick.enchantment(), pick.level());
        }
    }
}
