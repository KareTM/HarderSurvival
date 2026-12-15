package kare.kareHardSurvival.recipe;

import kare.kareHardSurvival.item.ItemManager;
import org.bukkit.Material;
import org.bukkit.inventory.*;

// The furnace tiers and the parts they are upgraded with
final class FurnaceRecipes {
    private FurnaceRecipes() {
    }

    static ShapedRecipe furnace() {
        var item = ItemManager.createFurnace();

        ShapedRecipe recipe = new ShapedRecipe(RecipeKeyList.furnace, item);
        recipe.shape("TTT", "T T", "TTT");
        recipe.setIngredient('T', Material.TERRACOTTA);

        return recipe;
    }

    static ShapedRecipe furnaceCore() {
        var item = ItemManager.createFurnaceCore();

        ShapedRecipe recipe = new ShapedRecipe(RecipeKeyList.furnaceCore, item);
        recipe.shape("CCC", "C C", "CCC");
        recipe.setIngredient('C', Material.COBBLESTONE);

        return recipe;
    }

    static ShapedRecipe furnaceCopper() {
        var item = ItemManager.createFurnaceCopper();

        ShapedRecipe recipe = new ShapedRecipe(RecipeKeyList.furnaceCopper, item);
        recipe.shape("CCC", "CFC", "CCC");
        recipe.setIngredient('C', Material.COPPER_INGOT);
        recipe.setIngredient('F',RecipeChoice.exactChoice(ItemManager.createFurnaceCore()));

        return recipe;
    }

    static ShapedRecipe furnaceIron() {
        var item = ItemManager.createWroughtIronBlastFurnace();

        ShapedRecipe recipe = new ShapedRecipe(RecipeKeyList.furnaceIron, item);
        recipe.shape("CCC", "CFC", "CCC");
        recipe.setIngredient('C', RecipeChoice.exactChoice(ItemManager.createWroughtIron()));
        recipe.setIngredient('F', RecipeChoice.exactChoice(ItemManager.createFurnaceCore()));

        return recipe;
    }

    static ShapedRecipe furnaceNether() {
        var item = ItemManager.createBlastOven();

        ShapedRecipe recipe = new ShapedRecipe(RecipeKeyList.furnaceNether, item);
        recipe.shape("PPP", " F ", "PPP");
        recipe.setIngredient('P', RecipeChoice.exactChoice(ItemManager.createPadding()));
        recipe.setIngredient('F', RecipeChoice.exactChoice(ItemManager.createFurnaceCore()));

        return recipe;
    }

    static ShapedRecipe furnaceCopperUpgrade() {
        var item = ItemManager.createCopperOven();

        ShapedRecipe recipe = new ShapedRecipe(RecipeKeyList.furnaceCopperUpgrade, item);
        recipe.shape(" P ", "PFP", " P ");
        recipe.setIngredient('P', RecipeChoice.exactChoice(ItemManager.createPadding()));
        recipe.setIngredient('F', RecipeChoice.exactChoice(ItemManager.createFurnaceCopper()));

        return recipe;
    }

    static ShapedRecipe ovenPadding() {
        var item = ItemManager.createPadding();
        ShapedRecipe recipe = new ShapedRecipe(RecipeKeyList.ovenPadding, item);
        recipe.shape("CIC", "ICI", "CIC");
        recipe.setIngredient('I', RecipeChoice.exactChoice(ItemManager.createWroughtIron()));
        recipe.setIngredient('C', Material.NETHER_BRICKS);

        return recipe;
    }
}
