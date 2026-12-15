package kare.kareHardSurvival.recipe;

import kare.kareHardSurvival.KareHardSurvival;
import kare.kareHardSurvival.advancement.AdvancementManager;
import kare.kareHardSurvival.advancement.Granter;
import kare.kareHardSurvival.advancement.GranterBuilder;
import kare.kareHardSurvival.item.ItemManager;
import kare.kareHardSurvival.util.FlagHelper;
import org.bukkit.Bukkit;
import org.bukkit.Keyed;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.inventory.*;
import org.bukkit.plugin.Plugin;

import java.util.ArrayList;
import java.util.List;

public class CraftManager implements Listener {
    static final Plugin plugin = KareHardSurvival.get();

    public static List<Granter> granters() {
        return granters;
    }

    static List<Granter> granters = new ArrayList<>(List.of(
            GranterBuilder.of(ItemManager.createFlintKnife(false)).grant(AdvancementManager.Knife).build(),
            GranterBuilder.of(ItemManager.createFlintAxe(false)).grant(AdvancementManager.Axe).build(),
            GranterBuilder.of(ItemManager.createCraftingTable()).grant(AdvancementManager.Crafting).build(),
            GranterBuilder.of(ItemManager.createTwine()).grant(AdvancementManager.Twine).discover(RecipeKeyList.flintPick,
                    RecipeKeyList.flintKnife, RecipeKeyList.flintAxe, RecipeKeyList.flintShovel).build(),
            GranterBuilder.of(ItemManager.createFlintPick()).grant(AdvancementManager.Pick).build(),
            GranterBuilder.of(ItemManager.createFurnace()).grant(AdvancementManager.Furnace).discover(RecipeKeyList.copperNugget, RecipeKeyList.quern, RecipeKeyList.quernStone).build(),
            GranterBuilder.of(ItemManager.createQuern()).grant(AdvancementManager.Quern).discover().build(),
            GranterBuilder.of(ItemManager.createIronQuern()).grant(AdvancementManager.IronMill).build(),
            GranterBuilder.of(ItemManager.createHelve()).grant(AdvancementManager.Helve).build(),
            GranterBuilder.of(ItemManager.createLeatherPouch()).grant(AdvancementManager.Pouch).build(),
            // batches give 2-4, the granter matches the exact stack
            GranterBuilder.of(ItemManager.createDough()).addItems(List.of(ItemManager.createDough().asQuantity(2),
                    ItemManager.createDough().asQuantity(3), ItemManager.createDough().asQuantity(4))).step(AdvancementManager.Dough, 2).build(),
            GranterBuilder.of(ItemManager.createCopperPick()).grant(AdvancementManager.CopperPick).build(),
            GranterBuilder.of(ItemStack.of(Material.COPPER_INGOT)).discover(RecipeKeyList.copperPick, RecipeKeyList.copperAxe, RecipeKeyList.copperShovel,
                    RecipeKeyList.furnaceCopper, RecipeKeyList.copperHammer, RecipeKeyList.stonecutter, RecipeKeyList.copperSword, RecipeKeyList.shield).build(),
            GranterBuilder.of(ItemManager.createFurnaceCopper()).discover(RecipeKeyList.heatedCopper, RecipeKeyList.copperIngot).grant(AdvancementManager.CopperFurnace).build(),
            GranterBuilder.of(ItemManager.createCopperHammer()).grant(AdvancementManager.HammerTime).build(),
            GranterBuilder.of(ItemManager.createForge()).grant(AdvancementManager.Forge).build(),
            GranterBuilder.of(ItemManager.createIronForge()).grant(AdvancementManager.IronForge).build(),
            GranterBuilder.of(ItemStack.of(Material.STONECUTTER)).grant(AdvancementManager.Stonecutter).build(),
            GranterBuilder.of(ItemManager.createIronBurden()).discover(RecipeKeyList.ironBloom).grant(AdvancementManager.IronBurden).build(),
            GranterBuilder.of(ItemManager.createPureIronBurden()).discover(RecipeKeyList.pureIronBloom).build(),
            GranterBuilder.of(ItemManager.createWroughtIronBlastFurnace()).discover(RecipeKeyList.copperNuggetBlast, RecipeKeyList.copperIngotBlast,
                            RecipeKeyList.heatedCopperBlast, RecipeKeyList.ironBloomBlast, RecipeKeyList.castIronBlast, RecipeKeyList.castIronBlastFromPellet, RecipeKeyList.pureIronBloomBlast, RecipeKeyList.coalCoke, RecipeKeyList.charcoalCoke).
                    grant(AdvancementManager.BlastFurnace).build(),
            GranterBuilder.of(ItemStack.of(Material.NETHER_BRICKS)).discover(RecipeKeyList.ovenPadding).build(),
            GranterBuilder.of(ItemManager.createPadding()).discover(RecipeKeyList.furnaceNether, RecipeKeyList.furnaceCopperUpgrade).grant(AdvancementManager.Padding).build(),
            GranterBuilder.of(ItemManager.createBlastOven()).discover(RecipeKeyList.steelCharge, RecipeKeyList.highCarbonBurden).grant(AdvancementManager.Oven).build(),
            GranterBuilder.of(ItemManager.createCopperOven()).discover().grant(AdvancementManager.CopperFurnaceUpgrade).build(),
            GranterBuilder.of(ItemManager.createSteelCharge()).discover(RecipeKeyList.steelBillet).grant(AdvancementManager.SteelCharge).build(),
            GranterBuilder.of(ItemManager.createHighCarbonBurden()).discover(RecipeKeyList.pigIronMass).grant(AdvancementManager.CarbonBurden).build()
    ));

    static {
        for (var plank : Tag.PLANKS.getValues()) {
            var item = ItemStack.of(plank);
            granters.add(GranterBuilder.of(item).discover(RecipeKeyList.unfinishedCraftingTable, RecipeKeyList.sticksFromPlanks).build());
        }
    }

    // hide results the items refuse to craft
    @EventHandler
    public void onPrepare(PrepareItemCraftEvent event) {
        var recipe = event.getRecipe();
        boolean vanilla = recipe instanceof Keyed keyed && !keyed.getKey().getNamespace().equals(plugin.namespace());

        for (var item : event.getInventory().getMatrix()) {
            if (item == null) continue;
            if (FlagHelper.hasFlag(item, FlagHelper.flagNoCraft)
                    || (vanilla && FlagHelper.hasFlag(item, FlagHelper.flagCraftOnlyPlugin))) {
                event.getInventory().setResult(null);
                return;
            }
        }
    }

    @EventHandler
    public void onCraft(CraftItemEvent event) {
        var result = event.getInventory().getResult();
        if (result == null) return;

        for (var item : event.getInventory().getMatrix()) {
            if (item == null)
                continue;
            if (FlagHelper.hasFlag(item, FlagHelper.flagNoCraft)) {
                event.setCancelled(true);
                return;
            } else if (FlagHelper.hasFlag(item, FlagHelper.flagCraftOnlyPlugin)) {
                var recipe = (CraftingRecipe) event.getRecipe();
                if (!recipe.getKey().getNamespace().equals(plugin.namespace())) {
                    event.setCancelled(true);
                }
            }
        }

        returnBottle(event);

        var p = (Player) event.getWhoClicked();

        if (Tag.ITEMS_BUNDLES.isTagged(result.getType()))
            AdvancementManager.Bundle.grant(p);

        for (var rule : granters) {
            if (rule.items().contains(result)) {
                rule.grant().accept(p);
            }
        }
    }

    // bucket comes back empty, a bottle needs an empty bottle
    private void returnBottle(CraftItemEvent event) {
        if (!(event.getRecipe() instanceof Keyed keyed) || !keyed.getKey().equals(RecipeKeyList.dough)) return;

        var inventory = event.getInventory();
        ItemStack[] matrix = inventory.getMatrix();
        for (int i = 0; i < matrix.length; i++) {
            ItemStack held = matrix[i];
            if (held == null || held.getType() != Material.POTION) continue;

            final int slot = i;
            Bukkit.getScheduler().runTask(plugin, () -> {
                ItemStack[] after = inventory.getMatrix();
                if (after[slot] == null || after[slot].isEmpty()) {
                    after[slot] = ItemStack.of(Material.GLASS_BOTTLE);
                    inventory.setMatrix(after);
                }
            });
            return;
        }
    }
}
