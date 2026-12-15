package kare.kareHardSurvival.recipe;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.PotionContents;
import kare.kareHardSurvival.item.ItemManager;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.*;
import org.bukkit.potion.PotionType;

// Dough and bread
final class FoodRecipes {
    private FoodRecipes() {
    }

    // the water is used up, CraftManager returns the bottle
    static ShapelessRecipe dough() {
        var recipe = new ShapelessRecipe(RecipeKeyList.dough, ItemManager.createDough());
        recipe.addIngredient(RecipeChoice.exactChoice(ItemManager.createFlour()));
        recipe.addIngredient(RecipeChoice.exactChoice(ItemManager.createFlour()));
        recipe.addIngredient(RecipeChoice.exactChoice(waterBottle(), ItemStack.of(Material.WATER_BUCKET)));
        recipe.setGroup("dough");
        return recipe;
    }

    // bucket: up to 4, 2 flour each
    static ShapelessRecipe doughBatch(NamespacedKey key, int amount) {
        var recipe = new ShapelessRecipe(key, ItemManager.createDough().asQuantity(amount));
        for (int i = 0; i < amount * 2; i++) {
            recipe.addIngredient(RecipeChoice.exactChoice(ItemManager.createFlour()));
        }
        recipe.addIngredient(RecipeChoice.exactChoice(ItemStack.of(Material.WATER_BUCKET)));
        recipe.setGroup("dough");
        return recipe;
    }

    static FurnaceRecipe bread() {
        return new FurnaceRecipe(RecipeKeyList.bread, ItemStack.of(Material.BREAD),
                RecipeChoice.exactChoice(ItemManager.createDough()), 0.35f, 200);
    }

    static CampfireRecipe breadCampfire() {
        return new CampfireRecipe(RecipeKeyList.breadCampfire, ItemStack.of(Material.BREAD),
                RecipeChoice.exactChoice(ItemManager.createDough()), 0.35f, 300);
    }

    private static ItemStack waterBottle() {
        var bottle = ItemStack.of(Material.POTION);
        bottle.setData(DataComponentTypes.POTION_CONTENTS, PotionContents.potionContents().potion(PotionType.WATER).build());
        return bottle;
    }
}
