package kare.kareHardSurvival.recipe;

import kare.kareHardSurvival.item.ItemManager;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.ShapedRecipe;

// Bundles with twine and the pouch made from them
final class LeatherRecipes {
    private LeatherRecipes() {
    }

    // the vanilla recipe only takes string
    static ShapedRecipe bundleFromTwine() {
        ShapedRecipe recipe = new ShapedRecipe(RecipeKeyList.bundleFromTwine, ItemStack.of(Material.BUNDLE));
        recipe.shape("T", "L");
        recipe.setIngredient('T', RecipeChoice.exactChoice(ItemManager.createTwine()));
        recipe.setIngredient('L', Material.LEATHER);

        return recipe;
    }

    static ShapedRecipe leatherPouch() {
        ShapedRecipe recipe = new ShapedRecipe(RecipeKeyList.leatherPouch, ItemManager.createLeatherPouch());
        recipe.shape(" L ", " T ", "BBB");
        recipe.setIngredient('L', Material.LEATHER);
        recipe.setIngredient('T', RecipeChoices.twineOrString());
        recipe.setIngredient('B', RecipeChoices.itemTag(Tag.ITEMS_BUNDLES));

        return recipe;
    }
}
