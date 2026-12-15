package kare.kareHardSurvival.recipe;

import kare.kareHardSurvival.item.ItemManager;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.inventory.*;

// Flint tools, twine, the unfinished crafting table and the clay campfire
final class FlintRecipes {
    private FlintRecipes() {
    }

    static ShapedRecipe flintAxeSimple() {
        var item = ItemManager.createFlintAxe(false);
        ShapedRecipe recipe = new ShapedRecipe(RecipeKeyList.flintAxeSimple, item);
        recipe.shape("FF", "FS");
        recipe.setIngredient('F', Material.FLINT);
        recipe.setIngredient('S', Material.STICK);

        return recipe;
    }

    static ShapedRecipe flintKnifeSimple() {
        var item = ItemManager.createFlintKnife(false);
        ShapedRecipe recipe = new ShapedRecipe(RecipeKeyList.flintKnifeSimple, item);
        recipe.shape("F ", "S ");
        recipe.setIngredient('F', Material.FLINT);
        recipe.setIngredient('S', Material.STICK);

        return recipe;
    }

    static ShapedRecipe unfinishedCraftingTable() {
        var item = ItemManager.createCraftingTable();
        ShapedRecipe recipe = new ShapedRecipe(RecipeKeyList.unfinishedCraftingTable, item);
        recipe.shape("PP", "PP");
        recipe.setIngredient('P', RecipeChoices.itemTag(Tag.PLANKS));

        return recipe;
    }

    static StonecuttingRecipe craftingTable() {
        var item = ItemStack.of(Material.CRAFTING_TABLE);
        StonecuttingRecipe recipe = new StonecuttingRecipe(RecipeKeyList.craftingTable, item, RecipeChoice.exactChoice(ItemManager.createCraftingTable()));

        return recipe;
    }

    static ShapelessRecipe twine() {
        var item = ItemManager.createTwine();
        ShapelessRecipe recipe = new ShapelessRecipe(RecipeKeyList.twine, item);
        recipe.addIngredient(Material.SHORT_GRASS);
        recipe.addIngredient(Material.SHORT_GRASS);
        recipe.addIngredient(Material.SHORT_GRASS);

        return recipe;
    }

    static ShapedRecipe flintKnife() {
        var item = ItemManager.createFlintKnife(true);
        ShapedRecipe recipe = new ShapedRecipe(RecipeKeyList.flintKnife, item);
        recipe.shape("F  ", "S  ", "T  ");
        recipe.setIngredient('F', Material.FLINT);
        recipe.setIngredient('S', Material.STICK);
        recipe.setIngredient('T', RecipeChoices.twineOrString());

        return recipe;
    }

    static ShapedRecipe flintAxe() {
        var item = ItemManager.createFlintAxe(true);
        ShapedRecipe recipe = new ShapedRecipe(RecipeKeyList.flintAxe, item);
        recipe.shape("FFT", "FS ", " S ");
        recipe.setIngredient('F', Material.FLINT);
        recipe.setIngredient('S', Material.STICK);
        recipe.setIngredient('T', RecipeChoices.twineOrString());

        return recipe;
    }

    static ShapedRecipe flintPick() {
        var item = ItemManager.createFlintPick();
        ShapedRecipe recipe = new ShapedRecipe(RecipeKeyList.flintPick, item);
        recipe.shape("FFF", "TS ", " S ");
        recipe.setIngredient('F', Material.FLINT);
        recipe.setIngredient('S', Material.STICK);
        recipe.setIngredient('T', RecipeChoices.twineOrString());
        return recipe;
    }

    static ShapedRecipe flintShovel() {
        var item = ItemManager.createFlintShovel();
        ShapedRecipe recipe = new ShapedRecipe(RecipeKeyList.flintShovel, item);
        recipe.shape(" F ", "TS ", " S ");
        recipe.setIngredient('F', Material.FLINT);
        recipe.setIngredient('S', Material.STICK);
        recipe.setIngredient('T', RecipeChoices.twineOrString());
        return recipe;
    }

    static ShapedRecipe campfire() {
        var item = ItemStack.of(Material.CAMPFIRE);

        ShapedRecipe recipe = new ShapedRecipe(RecipeKeyList.campfire, item);
        recipe.shape(" S ", "SLS");
        recipe.setIngredient('S', Material.STICK);
        recipe.setIngredient('L', RecipeChoices.itemTag(Tag.LOGS));

        return recipe;
    }

    static CampfireRecipe terracotta() {
        var item = ItemStack.of(Material.TERRACOTTA);

        return new CampfireRecipe(RecipeKeyList.terracotta, item, Material.CLAY, 0.3f, 600);
    }
}
