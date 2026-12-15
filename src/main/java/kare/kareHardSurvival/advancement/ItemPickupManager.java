package kare.kareHardSurvival.advancement;

import kare.kareHardSurvival.KareHardSurvival;
import kare.kareHardSurvival.item.ItemManager;
import kare.kareHardSurvival.recipe.RecipeKeyList;
import kare.kareHardSurvival.util.FlagHelper;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

import java.util.ArrayList;
import java.util.List;

public class ItemPickupManager implements Listener {
    static final Plugin plugin = KareHardSurvival.get();

    private static List<Granter> allRules = List.of();

    public static List<Granter> allRules() {
        return allRules;
    }

    public ItemPickupManager() {
        allRules = rules;
    }

    List<Granter> rules = withLogs(List.of(
            GranterBuilder.of(ItemStack.of(Material.TERRACOTTA)).discover(RecipeKeyList.furnace)
                    .grant(AdvancementManager.Terracotta).condition(p -> AdvancementManager.Terracotta.getProgression(p) != 0).build(),
            GranterBuilder.of(ItemStack.of(Material.COBBLESTONE)).discover(RecipeKeyList.furnaceCore).build(),
            GranterBuilder.of(ItemManager.createCrushedCopper()).discover(RecipeKeyList.copperNuggetFromCrushed, RecipeKeyList.copperNuggetBlastFromCrushed)
                    .grant(AdvancementManager.CrushedCopper).build(),
            GranterBuilder.of(ItemManager.createCopperDust()).discover(RecipeKeyList.copperNuggetFromDust, RecipeKeyList.copperNuggetBlastFromDust)
                    .grant(AdvancementManager.CopperDust).build(),
            GranterBuilder.of(ItemManager.createCrushedIron()).grant(AdvancementManager.CrushedIron).build(),
            GranterBuilder.of(ItemManager.createIronPellet()).discover(RecipeKeyList.castIronFromPellet)
                    .grant(AdvancementManager.CrushedIron).build(),
            GranterBuilder.of(ItemManager.createIronDust()).discover(RecipeKeyList.pureIronBurden)
                    .grant(AdvancementManager.IronDust).build(),
            GranterBuilder.of(ItemManager.createCharcoalDust()).discover(RecipeKeyList.pureIronBurden).build(),
            GranterBuilder.of(ItemStack.of(Material.IRON_NUGGET)).discover(RecipeKeyList.castIronFromNuggets).build(),
            GranterBuilder.of(ItemStack.of(Material.IRON_BLOCK)).discover(RecipeKeyList.castIronFromBlock).build(),
            GranterBuilder.of(ItemStack.of(Material.RAW_IRON)).discover(RecipeKeyList.ironBurden, RecipeKeyList.denseIron).build(),
            GranterBuilder.of(ItemManager.createFlour()).discover(RecipeKeyList.dough, RecipeKeyList.doughTwo,
                    RecipeKeyList.doughThree, RecipeKeyList.doughFour).step(AdvancementManager.Dough, 1).build(),
            GranterBuilder.of(ItemManager.createDough()).discover(RecipeKeyList.bread, RecipeKeyList.breadCampfire)
                    .step(AdvancementManager.Dough, 2).build(),
            GranterBuilder.of(ItemStack.of(Material.LEATHER)).discover(RecipeKeyList.bundleFromTwine, RecipeKeyList.leatherPouch).build(),
            GranterBuilder.of(ItemStack.of(Material.NETHER_BRICK)).discover(RecipeKeyList.ovenPadding).build()
            ));

    private static List<Granter> withLogs(List<Granter> base) {
        List<Granter> all = new ArrayList<>(base);
        for (Material log : Tag.LOGS_THAT_BURN.getValues())
            all.add(GranterBuilder.of(ItemStack.of(log)).discover(RecipeKeyList.logPile).build());
        return all;
    }

    private static boolean matches(ItemStack wanted, ItemStack picked) {
        String id = FlagHelper.getItemId(wanted);
        return id != null ? id.equals(FlagHelper.getItemId(picked)) : wanted.getType() == picked.getType();
    }

    @EventHandler
    public void onItemPickup(EntityPickupItemEvent event) {
        if (!(event.getEntity() instanceof Player p)) return;

        var picked = event.getItem().getItemStack();

        for (var rule : rules) {
            for (var item : rule.items()) {
                if (matches(item, picked) && rule.condition().test(p))
                    rule.grant().accept(p);
            }
        }
    }
}
