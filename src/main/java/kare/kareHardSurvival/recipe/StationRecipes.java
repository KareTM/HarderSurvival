package kare.kareHardSurvival.recipe;

import kare.kareHardSurvival.item.ItemManager;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.inventory.*;

// Forge, quern and helve, and the tups the helve needs
final class StationRecipes {
    private StationRecipes() {
    }

    static ShapedRecipe forge() {
        var item = ItemManager.createForge();
        ShapedRecipe recipe = new ShapedRecipe(RecipeKeyList.forge, item);
        recipe.shape("CCC", "CTC", "CCC");
        recipe.setIngredient('T', Material.CRAFTING_TABLE);
        recipe.setIngredient('C', RecipeChoice.exactChoice(ItemManager.createHeatedCopper()));
        return recipe;
    }

    static ShapedRecipe ironForge() {
        var item = ItemManager.createIronForge();
        ShapedRecipe recipe = new ShapedRecipe(RecipeKeyList.ironForge, item);
        recipe.shape("III", "IFI", "III");
        recipe.setIngredient('F', RecipeChoice.exactChoice(ItemManager.createForge()));
        recipe.setIngredient('I', RecipeChoice.exactChoice(ItemManager.createWroughtIron()));
        return recipe;
    }

    static ShapedRecipe stonecutter() {
        var item = ItemStack.of(Material.STONECUTTER);
        ShapedRecipe recipe = new ShapedRecipe(RecipeKeyList.stonecutter, item);
        recipe.shape(" C ", "SSS");
        recipe.setIngredient('S', Material.STONE);
        recipe.setIngredient('C', Material.COPPER_INGOT);

        return recipe;
    }

    static ShapedRecipe quernStone() {
        var item = ItemManager.createQuernStone();
        ShapedRecipe recipe = new ShapedRecipe(RecipeKeyList.quernStone, item);
        recipe.shape("W  ", "SSS");
        recipe.setIngredient('W', Material.STICK);
        recipe.setIngredient('S', Material.STONE);

        return recipe;
    }

    static ShapedRecipe quern() {
        var item = ItemManager.createQuern();
        ShapedRecipe recipe = new ShapedRecipe(RecipeKeyList.quern, item);
        recipe.shape(" Q ", "SSS", "SSS");
        recipe.setIngredient('Q', RecipeChoice.exactChoice(ItemManager.createQuernStone()));
        recipe.setIngredient('S', Material.STONE);

        return recipe;
    }

    static ShapedRecipe ironQuern() {
        var item = ItemManager.createIronQuern();
        ShapedRecipe recipe = new ShapedRecipe(RecipeKeyList.ironQuern, item);
        recipe.shape(" I ", "IQI", " I ");
        recipe.setIngredient('Q', RecipeChoice.exactChoice(ItemManager.createQuern()));
        recipe.setIngredient('I', RecipeChoice.exactChoice(ItemManager.createWroughtIron()));

        return recipe;
    }

    static ShapedRecipe helve() {
        var item = ItemManager.createHelve();
        ShapedRecipe recipe = new ShapedRecipe(RecipeKeyList.helve, item);
        recipe.shape("  W", "SPW", "W W");
        recipe.setIngredient('W', RecipeChoice.exactChoice(ItemManager.createWroughtIron()));
        recipe.setIngredient('S', Material.STONE);
        recipe.setIngredient('P', RecipeChoices.itemTag(Tag.PLANKS));
        return recipe;
    }

    static ShapedRecipe wroughtIronTup() {
        var item = ItemManager.createWroughtIronTup();
        ShapedRecipe recipe = new ShapedRecipe(RecipeKeyList.wroughtIronTup, item);
        recipe.shape("WWW");
        recipe.setIngredient('W', RecipeChoice.exactChoice(ItemManager.createWroughtIron()));
        return recipe;
    }
}
