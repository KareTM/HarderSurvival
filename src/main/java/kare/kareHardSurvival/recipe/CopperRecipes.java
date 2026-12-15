package kare.kareHardSurvival.recipe;

import kare.kareHardSurvival.item.ItemManager;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.inventory.*;

// Copper smelting, the copper tools and the shield
final class CopperRecipes {
    private CopperRecipes() {
    }

    static FurnaceRecipe copperNugget() {
        var item = ItemStack.of(Material.COPPER_NUGGET);

        var recipe = new FurnaceRecipe(RecipeKeyList.copperNugget, item, Material.RAW_COPPER, 0.5f, 200);
        recipe.setGroup("copper_nugget");
        return recipe;
    }

    static FurnaceRecipe copperNuggetFromCrushed() {
        var item = ItemStack.of(Material.COPPER_NUGGET);

        var recipe = new FurnaceRecipe(RecipeKeyList.copperNuggetFromCrushed, item, RecipeChoice.exactChoice(ItemManager.createCrushedCopper()), 0.5f, 150);
        recipe.setGroup("copper_nugget");
        return recipe;
    }

    static FurnaceRecipe copperNuggetFromDust() {
        var item = ItemStack.of(Material.COPPER_NUGGET);

        var recipe = new FurnaceRecipe(RecipeKeyList.copperNuggetFromDust, item, RecipeChoice.exactChoice(ItemManager.createCopperDust()), 0.5f, 120);
        recipe.setGroup("copper_nugget");
        return recipe;
    }

    static FurnaceRecipe copperIngot() {
        var item = ItemStack.of(Material.COPPER_INGOT);

        return new FurnaceRecipe(RecipeKeyList.copperIngot, item, Material.RAW_COPPER_BLOCK, 2.5f, 1200);
    }

    static BlastingRecipe copperNuggetBlast() {
        var item = ItemStack.of(Material.COPPER_NUGGET);

        var recipe = new BlastingRecipe(RecipeKeyList.copperNuggetBlast, item, Material.RAW_COPPER, 0.5f, 100);
        recipe.setGroup("copper_nugget");
        return recipe;
    }

    static BlastingRecipe copperNuggetBlastFromCrushed() {
        var item = ItemStack.of(Material.COPPER_NUGGET);

        var recipe = new BlastingRecipe(RecipeKeyList.copperNuggetBlastFromCrushed, item, RecipeChoice.exactChoice(ItemManager.createCrushedCopper()), 0.5f, 75);
        recipe.setGroup("copper_nugget");
        return recipe;
    }

    static BlastingRecipe copperNuggetBlastFromDust() {
        var item = ItemStack.of(Material.COPPER_NUGGET);

        var recipe = new BlastingRecipe(RecipeKeyList.copperNuggetBlastFromDust, item, RecipeChoice.exactChoice(ItemManager.createCopperDust()), 0.5f, 60);
        recipe.setGroup("copper_nugget");
        return recipe;
    }

    static BlastingRecipe copperIngotBlast() {
        var item = ItemStack.of(Material.COPPER_INGOT);

        return new BlastingRecipe(RecipeKeyList.copperIngotBlast, item, Material.RAW_COPPER_BLOCK, 2.5f, 600);
    }

    static ShapedRecipe copperPick() {
        var item = ItemManager.createCopperPick();

        ShapedRecipe recipe = new ShapedRecipe(RecipeKeyList.copperPick, item);
        recipe.shape("CCC", "TS ", " S ");
        recipe.setIngredient('S', Material.STICK);
        recipe.setIngredient('T', RecipeChoices.twineOrString());
        recipe.setIngredient('C', Material.COPPER_INGOT);
        return recipe;
    }

    static ShapedRecipe copperAxe() {
        var item = ItemManager.createCopperAxe();

        ShapedRecipe recipe = new ShapedRecipe(RecipeKeyList.copperAxe, item);
        recipe.shape("CCT", "CS ", " S ");
        recipe.setIngredient('S', Material.STICK);
        recipe.setIngredient('T', RecipeChoices.twineOrString());
        recipe.setIngredient('C', Material.COPPER_INGOT);
        return recipe;
    }

    static ShapedRecipe copperShovel() {
        var item = ItemManager.createCopperShovel();

        ShapedRecipe recipe = new ShapedRecipe(RecipeKeyList.copperShovel, item);
        recipe.shape(" C ", "TS ", " S ");
        recipe.setIngredient('S', Material.STICK);
        recipe.setIngredient('T', RecipeChoices.twineOrString());
        recipe.setIngredient('C', Material.COPPER_INGOT);
        return recipe;
    }

    static FurnaceRecipe heatedCopper() {
        var item = ItemManager.createHeatedCopper();

        return new FurnaceRecipe(RecipeKeyList.heatedCopper, item, Material.COPPER_INGOT, 0.1f, 200);
    }

    static BlastingRecipe heatedCopperBlast() {
        var item = ItemManager.createHeatedCopper();

        return new BlastingRecipe(RecipeKeyList.heatedCopperBlast, item, Material.COPPER_INGOT, 0.1f, 100);
    }

    static ShapedRecipe copperHammer() {
        var item = ItemManager.createCopperHammer();

        ShapedRecipe recipe = new ShapedRecipe(RecipeKeyList.copperHammer, item);
        recipe.shape("CCC", "CSC", " ST");
        recipe.setIngredient('S', Material.STICK);
        recipe.setIngredient('C', Material.COPPER_INGOT);
        recipe.setIngredient('T', RecipeChoices.twineOrString());
        return recipe;
    }

    static ShapedRecipe copperSword() {
        var item = ItemManager.createCopperSword();

        ShapedRecipe recipe = new ShapedRecipe(RecipeKeyList.copperSword, item);
        recipe.shape(" C ", " C ", " ST");
        recipe.setIngredient('S', Material.STICK);
        recipe.setIngredient('C', Material.COPPER_INGOT);
        recipe.setIngredient('T', RecipeChoices.twineOrString());
        return recipe;
    }

    static ShapedRecipe shield() {
        ShapedRecipe recipe = new ShapedRecipe(RecipeKeyList.shield, ItemStack.of(Material.SHIELD));
        recipe.shape("PCP", "PPP", " P ");
        recipe.setIngredient('P', RecipeChoices.itemTag(Tag.PLANKS));
        recipe.setIngredient('C', Material.COPPER_INGOT);
        return recipe;
    }
}
