package kare.kareHardSurvival.furnace;

import com.jeff_media.customblockdata.CustomBlockData;
import kare.kareHardSurvival.KareHardSurvival;
import kare.kareHardSurvival.advancement.AdvancementManager;
import kare.kareHardSurvival.advancement.Granter;
import kare.kareHardSurvival.advancement.GranterBuilder;
import kare.kareHardSurvival.item.ItemManager;
import kare.kareHardSurvival.recipe.RecipeKeyList;
import kare.kareHardSurvival.util.FlagHelper;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.BlastFurnace;
import org.bukkit.block.Block;
import org.bukkit.block.Furnace;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.FurnaceBurnEvent;
import org.bukkit.event.inventory.FurnaceExtractEvent;
import org.bukkit.inventory.BlastingRecipe;
import org.bukkit.inventory.FurnaceRecipe;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class FurnaceManager implements Listener {
    static final Plugin plugin = KareHardSurvival.get();

    private record Tier(NamespacedKey flag, double cookSpeed) {
    }

    // what a placed furnace gets from its item, the first flag the item carries wins
    private static final List<Tier> TIERS = List.of(
            new Tier(FlagHelper.flagFurnaceTier1, (double) 1 / FuelHelper.TIER1_SPEED_DIVISOR),
            new Tier(FlagHelper.flagFurnaceTier2, (double) 1 / FuelHelper.TIER2_SPEED_DIVISOR),
            new Tier(FlagHelper.flagFurnaceTier3, (double) 1 / FuelHelper.TIER3_SPEED_DIVISOR),
            new Tier(FlagHelper.flagFurnaceTier3Alt, FuelHelper.TIER3_ALT_SPEED_MULT),
            new Tier(FlagHelper.flagFurnaceTier4, (double) 1 / FuelHelper.TIER4_SPEED_DIVISOR));

    public static void applyTier(Block block, ItemStack item, CustomBlockData data) {
        for (Tier tier : TIERS) {
            if (!FlagHelper.hasFlag(item, tier.flag())) continue;

            FlagHelper.setFlag(data, tier.flag(), true);
            var furnace = (Furnace) block.getState();
            furnace.setCookSpeedMultiplier(tier.cookSpeed());
            furnace.update();
            return;
        }
    }

    public static List<Granter> granters() {
        return granters;
    }

    static List<Granter> granters = new ArrayList<>(List.of(
            GranterBuilder.of(ItemManager.createHeatedCopper()).discover(RecipeKeyList.forge).grant(AdvancementManager.HeatedCopper).build(),
            GranterBuilder.of(ItemStack.of(Material.COPPER_NUGGET)).grant(AdvancementManager.Copper).build(),
            GranterBuilder.of(ItemManager.createCastIron()).grant(AdvancementManager.CastIron).build(),
            GranterBuilder.of(ItemManager.createIronBloom()).grant(AdvancementManager.IronBloom).build(),
            GranterBuilder.of(ItemManager.createPureIronBloom()).grant(AdvancementManager.PureIron).build(),
            GranterBuilder.of(ItemManager.createCoalCoke()).discover(RecipeKeyList.heavyBurden, RecipeKeyList.richBloom).grant(AdvancementManager.Coke).build(),
            GranterBuilder.of(ItemManager.createRichBloom()).grant(AdvancementManager.RichBloom).build(),
            GranterBuilder.of(ItemManager.createPigIronMass()).discover(RecipeKeyList.steelBilletFromPigIron).grant(AdvancementManager.PigIron).build(),
            GranterBuilder.of(ItemManager.createSteelBillet()).grant(AdvancementManager.SteelBillet).build()
    ));

    @EventHandler
    public void onFurnaceExtract(FurnaceExtractEvent event) {
        var result = event.getItemType();
        var p = event.getPlayer();

        for (var rule : granters) {
            if (rule.items().contains(ItemStack.of(result))) {
                rule.grant().accept(p);
            }
        }

        var furnace = (Furnace) event.getBlock().getState();
        SearchResult searchResult = getSearchResult(result, furnace);
        if (searchResult == null) return;

        if (searchResult.foundFurnace() != null && searchResult.foundFurnace().getKey().equals(RecipeKeyList.copperIngot)) {
            AdvancementManager.BulkCopper.grant(p);
        }

        for (var rule : granters) {
            if (searchResult.foundFurnace() != null && rule.items().contains(searchResult.foundFurnace().getResult())) {
                rule.grant().accept(p);
            } else if (searchResult.foundBlast() != null && rule.items().contains(searchResult.foundBlast().getResult())) {
                rule.grant().accept(p);
            }
        }
    }

    @EventHandler
    public void onFurnaceStart(FurnaceBurnEvent e) {
        var fuel = e.getFuel();

        if (FlagHelper.hasFlag(fuel, FlagHelper.flagNoBurn)) {
            e.setCancelled(true);
            return;
        }

        var block = e.getBlock();
        var bd = new CustomBlockData(block, plugin);
        var fuelType = fuel.getType();
        if (FlagHelper.hasFlag(bd, FlagHelper.flagFurnaceTier1)) {
            if (!FuelHelper.fuelTier1.contains(fuelType)) {
                e.setCancelled(true);
                return;
            }
        } else if (FlagHelper.hasFlag(bd, FlagHelper.flagFurnaceTier2)) {
            if (!FuelHelper.fuelTier2.contains(fuelType)) {
                e.setCancelled(true);
                return;
            }
        } else if (FlagHelper.hasFlag(bd, FlagHelper.flagFurnaceTier3)) {
            if (!FuelHelper.fuelTier3.contains(fuelType)) {
                e.setCancelled(true);
                return;
            }
            Bukkit.getScheduler().runTask(plugin, t -> {
                var furnace = (BlastFurnace) e.getBlock().getState();
                furnace.setBurnTime((short) (furnace.getBurnTime() * FuelHelper.TIER3_FUEL_MULT));
                furnace.update();
            });
        } else if (FlagHelper.hasFlag(bd, FlagHelper.flagFurnaceTier3Alt)) {
            if (!FuelHelper.fuelTier3.contains(fuelType)) {
                e.setCancelled(true);
                return;
            }
            Bukkit.getScheduler().runTask(plugin, t -> {
                var furnace = (Furnace) e.getBlock().getState();
                furnace.setBurnTime((short) (furnace.getBurnTime() / FuelHelper.TIER3_ALT_FUEL_DIV + 5));
                furnace.update();
            });
        } else if (FlagHelper.hasFlag(bd, FlagHelper.flagFurnaceTier4)) {
            if (!FuelHelper.fuelTier4.contains(fuel.asOne())) {
                e.setCancelled(true);
                return;
            }
        }

        var inv = ((Furnace) e.getBlock().getState()).getInventory();
        var smelting = inv.getSmelting(); // the input item

        if (smelting == null) return;

        SearchResult searchResult = getSearchResult(smelting);
        if (searchResult == null) return;

        var found = searchResult.foundFurnace != null ? searchResult.foundFurnace : searchResult.foundBlast;

        if (FlagHelper.hasFlag(smelting, FlagHelper.flagNoSmelt)) {
            e.setCancelled(true);
            return;
        } else if (FlagHelper.hasFlag(smelting, FlagHelper.flagSmeltOnlyPlugin)) {
            if (!plugin.namespace().equals(found.getKey().getNamespace())) {
                e.setCancelled(true);
                return;
            }
        }

        if (found.getKey().getNamespace().equals(plugin.namespace()) && !FlagHelper.hasFlag(bd, FlagHelper.flagFurnace)) {
            e.setCancelled(true);
        }

        // bulk copper is a plain ingot, the recipe key carries the requirement
        if (FlagHelper.hasFlag(found.getResult(), FlagHelper.flagRequiresFurnaceTier2) || found.getKey().equals(RecipeKeyList.copperIngot)) {
            if (!FlagHelper.hasFlag(bd, FlagHelper.flagFurnaceTier2) &&
                    !FlagHelper.hasFlag(bd, FlagHelper.flagFurnaceTier3) &&
                    !FlagHelper.hasFlag(bd, FlagHelper.flagFurnaceTier3Alt) &&
                    !FlagHelper.hasFlag(bd, FlagHelper.flagFurnaceTier4)) {
                e.setCancelled(true);
            }
        } else if (FlagHelper.hasFlag(found.getResult(), FlagHelper.flagRequiresFurnaceTier4)) {
            if (!FlagHelper.hasFlag(bd, FlagHelper.flagFurnaceTier4)) {
                e.setCancelled(true);
            }
        }
    }

    private static @Nullable SearchResult getSearchResult(Material result, Furnace furnace) {
        FurnaceRecipe foundFurnace = null;
        BlastingRecipe foundBlast = null;
        for (@NotNull Iterator<Recipe> it = Bukkit.recipeIterator(); it.hasNext(); ) {
            var r = it.next();
            if (r instanceof FurnaceRecipe fr) {
                if (fr.getResult().getType() == result && furnace.hasRecipeUsedCount(fr.getKey())) {
                    foundFurnace = fr;
                    break;
                }
            } else if (r instanceof BlastingRecipe br) {
                if (br.getResult().getType() == result && furnace.hasRecipeUsedCount(br.getKey())) {
                    foundBlast = br;
                    break;
                }
            }
        }

        if (foundFurnace == null && foundBlast == null) return null;
        return new SearchResult(foundFurnace, foundBlast);
    }

    // plugin recipe beats vanilla with the same input (dough vs brick)
    private static @Nullable SearchResult getSearchResult(ItemStack input) {
        FurnaceRecipe foundFurnace = null;
        BlastingRecipe foundBlast = null;
        for (@NotNull Iterator<Recipe> it = Bukkit.recipeIterator(); it.hasNext(); ) {
            var r = it.next();
            if (r instanceof FurnaceRecipe fr) {
                if (fr.getInputChoice().test(input) && (foundFurnace == null || (!ours(foundFurnace) && ours(fr)))) {
                    foundFurnace = fr;
                }
            } else if (r instanceof BlastingRecipe br) {
                if (br.getInputChoice().test(input) && (foundBlast == null || (!ours(foundBlast) && ours(br)))) {
                    foundBlast = br;
                }
            }
        }

        if (foundFurnace == null && foundBlast == null) return null;
        return new SearchResult(foundFurnace, foundBlast);
    }

    private static boolean ours(org.bukkit.Keyed recipe) {
        return recipe.getKey().getNamespace().equals(plugin.namespace());
    }

    private record SearchResult(FurnaceRecipe foundFurnace, BlastingRecipe foundBlast) {
    }
}
