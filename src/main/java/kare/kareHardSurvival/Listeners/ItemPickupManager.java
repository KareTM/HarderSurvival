package kare.kareHardSurvival.Listeners;

import kare.kareHardSurvival.Advancements.AdvancementManager;
import kare.kareHardSurvival.Helpers.FlagHelper;
import kare.kareHardSurvival.Helpers.Granter.Granter;
import kare.kareHardSurvival.Helpers.Granter.GranterBuilder;
import kare.kareHardSurvival.Helpers.RecipeKeyList;
import kare.kareHardSurvival.Items.ItemManager;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

import java.util.List;


public class ItemPickupManager implements Listener {
    static Plugin plugin;

    private static List<Granter> allRules = List.of();

    public static List<Granter> allRules() {
        return allRules;
    }

    public ItemPickupManager(Plugin plugin) {
        ItemPickupManager.plugin = plugin;
        allRules = rules;
    }

    List<Granter> rules = List.of(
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
            GranterBuilder.of(ItemStack.of(Material.RAW_IRON)).discover(RecipeKeyList.ironBurden, RecipeKeyList.denseIron).build(),
            GranterBuilder.of(ItemManager.createFlour()).discover(RecipeKeyList.dough, RecipeKeyList.doughTwo,
                    RecipeKeyList.doughThree, RecipeKeyList.doughFour).step(AdvancementManager.Dough, 1).build(),
            GranterBuilder.of(ItemManager.createDough()).discover(RecipeKeyList.bread, RecipeKeyList.breadCampfire)
                    .step(AdvancementManager.Dough, 2).build(),
            GranterBuilder.of(ItemStack.of(Material.NETHER_BRICK)).discover(RecipeKeyList.ovenPadding).build()
            );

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
