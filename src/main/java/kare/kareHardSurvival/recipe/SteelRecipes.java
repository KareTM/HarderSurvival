package kare.kareHardSurvival.recipe;

import kare.kareHardSurvival.item.ItemManager;
import org.bukkit.Material;
import org.bukkit.inventory.*;

// Steel billets, the burdens that feed them and the steel tup
final class SteelRecipes {
    private SteelRecipes() {
    }

    static ShapedRecipe steelCharge() {
        var item = ItemManager.createSteelCharge();
        ShapedRecipe recipe = new ShapedRecipe(RecipeKeyList.steelCharge, item);
        recipe.shape(" C ", "CIC", " C ");
        recipe.setIngredient('I', RecipeChoice.exactChoice(ItemManager.createWroughtIron()));
        recipe.setIngredient('C', Material.COAL);

        return recipe;
    }

    static BlastingRecipe steelBillet() {
        var item = ItemManager.createSteelBillet();

        return new BlastingRecipe(RecipeKeyList.steelBillet, item, RecipeChoice.exactChoice(ItemManager.createSteelCharge()), 3.0f, 1600);
    }

    static ShapedRecipe highCarbonBurden() {
        var item = ItemManager.createHighCarbonBurden();
        ShapedRecipe recipe = new ShapedRecipe(RecipeKeyList.highCarbonBurden, item);
        recipe.shape("CCC", "CBC", "CCC");
        recipe.setIngredient('B', RecipeChoice.exactChoice(ItemManager.createIronBurden()));
        recipe.setIngredient('C', Material.COAL);

        return recipe;
    }

    static BlastingRecipe pigIronMass() {
        var item = ItemManager.createPigIronMass();

        return new BlastingRecipe(RecipeKeyList.pigIronMass, item, RecipeChoice.exactChoice(ItemManager.createHighCarbonBurden()), 1.0f, 800);
    }

    static BlastingRecipe steelBilletFromPigIron() {
        var item = ItemManager.createSteelBillet();

        return new BlastingRecipe(RecipeKeyList.steelBilletFromPigIron, item, RecipeChoice.exactChoice(ItemManager.createPigIronMass()), 3.0f, 2000);
    }

    static ShapedRecipe steelTup() {
        var item = ItemManager.createSteelTup();
        ShapedRecipe recipe = new ShapedRecipe(RecipeKeyList.steelTup, item);
        recipe.shape("SSS");
        recipe.setIngredient('S', RecipeChoice.exactChoice(ItemManager.createSteel()));
        return recipe;
    }
}
