package kare.kareHardSurvival.world;

import kare.kareHardSurvival.KareHardSurvival;
import kare.kareHardSurvival.item.ItemManager;
import kare.kareHardSurvival.util.FlagHelper;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.AbstractVillager;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Villager;
import org.bukkit.entity.WanderingTrader;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.VillagerAcquireTradeEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.MerchantRecipe;
import org.bukkit.plugin.Plugin;

import java.util.ArrayList;
import java.util.List;

public class VillagerManager implements Listener {
    static final Plugin plugin = KareHardSurvival.get();

    List<Villager> villagersScheduled = new ArrayList<>();

    // what a terracotta furnace fetches, and how many they will take
    private static final int MASON_EMERALDS = 2;
    private static final int MASON_USES = 8;
    private static final int TRADER_EMERALDS = 3;
    private static final int TRADER_USES = 3;

    // added when someone opens the trader, so merchants that already exist get it too
    @EventHandler
    public void onInteractMerchant(PlayerInteractEntityEvent event) {
        if (event.getRightClicked() instanceof Villager mason && mason.getProfession() == Villager.Profession.MASON) {
            addFurnaceTrade(mason, MASON_EMERALDS, MASON_USES);
        } else if (event.getRightClicked() instanceof WanderingTrader trader) {
            addFurnaceTrade(trader, TRADER_EMERALDS, TRADER_USES);
        }
    }

    private static void addFurnaceTrade(AbstractVillager merchant, int emeralds, int uses) {
        List<MerchantRecipe> trades = new ArrayList<>(merchant.getRecipes());
        boolean has = trades.stream().anyMatch(trade -> trade.getIngredients().stream()
                .anyMatch(ingredient -> "furnace".equals(FlagHelper.getItemId(ingredient))));
        if (has) return;

        var trade = new MerchantRecipe(ItemStack.of(Material.EMERALD, emeralds), 0, uses, true, 2, 0.05f);
        trade.addIngredient(ItemManager.createFurnace());
        trades.add(trade);
        merchant.setRecipes(trades);
    }

    @EventHandler
    public void onAcquireTrades(VillagerAcquireTradeEvent event) {
        var villager = event.getEntityType() == EntityType.VILLAGER ? (Villager) event.getEntity() : null;
        if (villager == null) return;

        // toolsmith, armorer, weaponsmith
        if (villager.getProfession() != Villager.Profession.TOOLSMITH
                && villager.getProfession() != Villager.Profession.ARMORER
                && villager.getProfession() != Villager.Profession.WEAPONSMITH)
            return;

        if (villagersScheduled.contains(villager)) return;
        else villagersScheduled.add(villager);

        // after vanilla made the trades
        Bukkit.getScheduler().runTask(plugin, () -> {
            var trades = villager.getRecipes();
            if (trades.isEmpty()) return;

            for (int i = 0; i < trades.size(); i++) {
                MerchantRecipe recipe = trades.get(i);

                ItemStack result = ItemRemapper.remap(recipe.getResult(), villager.getProfession(), ItemRemapper.ItemSource.VILLAGER);
                boolean changed = result != null;
                if (result == null) result = recipe.getResult();

                // vanilla ingots they ask for are cast iron too
                List<ItemStack> ingredients = new ArrayList<>();
                for (ItemStack ingredient : recipe.getIngredients()) {
                    ItemStack swapped = ItemRemapper.remap(ingredient, villager.getProfession(), ItemRemapper.ItemSource.VILLAGER);
                    changed |= swapped != null;
                    ingredients.add(swapped != null ? swapped : ingredient.clone());
                }

                if (!changed) continue;

                MerchantRecipe newTrade = new MerchantRecipe(result, recipe.getMaxUses());
                ingredients.forEach(newTrade::addIngredient);

                newTrade.setVillagerExperience(recipe.getVillagerExperience());

                villager.setRecipe(i, newTrade);
            }

            villagersScheduled.remove(villager);
        });
    }
}
