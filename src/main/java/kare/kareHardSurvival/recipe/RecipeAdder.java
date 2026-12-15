package kare.kareHardSurvival.recipe;

import org.bukkit.Server;

// Registers the plugin's recipes. The order is the order the server walks them in when two fit one grid.
public class RecipeAdder {
    private final Server s;

    public RecipeAdder(Server s) {
        this.s = s;
    }

    public void addAllRecipes() {
        s.addRecipe(FlintRecipes.flintAxeSimple());
        s.addRecipe(FlintRecipes.flintKnifeSimple());
        s.addRecipe(FlintRecipes.unfinishedCraftingTable());
        s.addRecipe(FlintRecipes.craftingTable());
        s.addRecipe(FlintRecipes.twine());
        s.addRecipe(FlintRecipes.flintKnife());
        s.addRecipe(FlintRecipes.flintAxe());
        s.addRecipe(FlintRecipes.flintPick());
        s.addRecipe(FlintRecipes.flintShovel());
        s.addRecipe(FlintRecipes.campfire());
        s.addRecipe(FlintRecipes.terracotta());
        s.addRecipe(FurnaceRecipes.furnace());
        s.addRecipe(CopperRecipes.copperNugget());
        s.addRecipe(CopperRecipes.copperNuggetFromCrushed());
        s.addRecipe(CopperRecipes.copperNuggetFromDust());
        s.addRecipe(CopperRecipes.copperIngot());
        s.addRecipe(CopperRecipes.copperNuggetBlast());
        s.addRecipe(CopperRecipes.copperNuggetBlastFromCrushed());
        s.addRecipe(CopperRecipes.copperNuggetBlastFromDust());
        s.addRecipe(CopperRecipes.copperIngotBlast());
        s.addRecipe(CopperRecipes.copperPick());
        s.addRecipe(CopperRecipes.copperAxe());
        s.addRecipe(CopperRecipes.copperShovel());
        s.addRecipe(FurnaceRecipes.furnaceCore());
        s.addRecipe(FurnaceRecipes.furnaceCopper());
        s.addRecipe(CopperRecipes.heatedCopper());
        s.addRecipe(CopperRecipes.heatedCopperBlast());
        s.addRecipe(CopperRecipes.copperHammer());
        s.addRecipe(CopperRecipes.copperSword());
        s.addRecipe(CopperRecipes.shield());
        s.addRecipe(StationRecipes.forge());
        s.addRecipe(StationRecipes.ironForge());
        s.addRecipe(StationRecipes.stonecutter());
        s.addRecipe(IronRecipes.ironBloom());
        s.addRecipe(IronRecipes.ironBloomBlast());
        s.addRecipe(IronRecipes.castIron());
        s.addRecipe(IronRecipes.castIronBlast());
        s.addRecipe(IronRecipes.castIronFromNuggets());
        s.addRecipe(IronRecipes.castIronFromBlock());
        s.addRecipe(IronRecipes.ironBurden());
        s.addRecipe(IronRecipes.denseIronOre());
        s.addRecipe(IronRecipes.castIronFromPellet());
        s.addRecipe(IronRecipes.castIronBlastFromPellet());
        s.addRecipe(IronRecipes.pureIronBurden());
        s.addRecipe(IronRecipes.pureIronBloom());
        s.addRecipe(IronRecipes.pureIronBloomBlast());
        s.addRecipe(FurnaceRecipes.furnaceIron());
        s.addRecipe(IronRecipes.coalCoke());
        s.addRecipe(IronRecipes.charcoalCoke());
        s.addRecipe(IronRecipes.heavyBurden());
        s.addRecipe(IronRecipes.richBloom());
        s.addRecipe(FurnaceRecipes.ovenPadding());
        s.addRecipe(FurnaceRecipes.furnaceNether());
        s.addRecipe(FurnaceRecipes.furnaceCopperUpgrade());
        s.addRecipe(SteelRecipes.steelCharge());
        s.addRecipe(SteelRecipes.steelBillet());
        s.addRecipe(SteelRecipes.highCarbonBurden());
        s.addRecipe(SteelRecipes.pigIronMass());
        s.addRecipe(SteelRecipes.steelBilletFromPigIron());
        s.addRecipe(StationRecipes.quernStone());
        s.addRecipe(StationRecipes.quern());
        s.addRecipe(StationRecipes.ironQuern());
        s.addRecipe(StationRecipes.helve());
        s.addRecipe(FoodRecipes.dough());
        s.addRecipe(FoodRecipes.doughBatch(RecipeKeyList.doughTwo, 2));
        s.addRecipe(FoodRecipes.doughBatch(RecipeKeyList.doughThree, 3));
        s.addRecipe(FoodRecipes.doughBatch(RecipeKeyList.doughFour, 4));
        s.addRecipe(FoodRecipes.bread());
        s.addRecipe(FoodRecipes.breadCampfire());
        s.addRecipe(StationRecipes.wroughtIronTup());
        s.addRecipe(SteelRecipes.steelTup());

        for (var recipe : WoodRecipes.planksSplitting())
            s.addRecipe(recipe);
        for (var recipe : WoodRecipes.planksCutting())
            s.addRecipe(recipe);
        for (var recipe : WoodRecipes.sticks())
            s.addRecipe(recipe);
        s.addRecipe(WoodRecipes.sticksFromPlanks());
        s.addRecipe(WoodRecipes.logPile());
        s.addRecipe(LeatherRecipes.bundleFromTwine());
        s.addRecipe(LeatherRecipes.leatherPouch());
    }
}
