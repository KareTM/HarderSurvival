package kare.kareHardSurvival.recipe;

import kare.kareHardSurvival.item.ItemManager;
import org.bukkit.Material;
import org.bukkit.inventory.*;

// Iron blooms, cast iron, the burdens that feed them and coke
final class IronRecipes {
    private IronRecipes() {
    }

    static ShapedRecipe ironBurden() {
        var item = ItemManager.createIronBurden();
        ShapedRecipe recipe = new ShapedRecipe(RecipeKeyList.ironBurden, item);
        recipe.shape(" C ", "CIC", " C ");
        recipe.setIngredient('I', Material.RAW_IRON_BLOCK);
        recipe.setIngredient('C', Material.CHARCOAL);

        return recipe;
    }

    static ShapedRecipe denseIronOre() {
        var item = ItemManager.createDenseIronOre();
        ShapedRecipe recipe = new ShapedRecipe(RecipeKeyList.denseIron, item);
        recipe.shape("II", "II");
        recipe.setIngredient('I', Material.RAW_IRON);

        return recipe;
    }

    static FurnaceRecipe castIronFromPellet() {
        var item = ItemManager.createCastIron();

        return new FurnaceRecipe(RecipeKeyList.castIronFromPellet, item, RecipeChoice.exactChoice(ItemManager.createIronPellet()), 0.75f, 200);
    }

    static BlastingRecipe castIronBlastFromPellet() {
        var item = ItemManager.createCastIron();

        return new BlastingRecipe(RecipeKeyList.castIronBlastFromPellet, item, RecipeChoice.exactChoice(ItemManager.createIronPellet()), 0.75f, 100);
    }

    static ShapedRecipe pureIronBurden() {
        var item = ItemManager.createPureIronBurden();
        ShapedRecipe recipe = new ShapedRecipe(RecipeKeyList.pureIronBurden, item);
        recipe.shape("DDD", "CCC", "DDD");
        recipe.setIngredient('D', RecipeChoice.exactChoice(ItemManager.createIronDust()));
        recipe.setIngredient('C', RecipeChoice.exactChoice(ItemManager.createCharcoalDust()));

        return recipe;
    }

    static FurnaceRecipe pureIronBloom() {
        var item = ItemManager.createPureIronBloom();

        return new FurnaceRecipe(RecipeKeyList.pureIronBloom, item, RecipeChoice.exactChoice(ItemManager.createPureIronBurden()), 1.0f, 700);
    }

    static BlastingRecipe pureIronBloomBlast() {
        var item = ItemManager.createPureIronBloom();

        return new BlastingRecipe(RecipeKeyList.pureIronBloomBlast, item, RecipeChoice.exactChoice(ItemManager.createPureIronBurden()), 1.0f, 350);
    }

    static FurnaceRecipe castIron() {
        var item = ItemManager.createCastIron();

        return new FurnaceRecipe(RecipeKeyList.castIron, item, RecipeChoice.exactChoice(ItemManager.createDenseIronOre()), 0.75f, 400);
    }

    static ShapelessRecipe castIronFromNuggets() {
        ShapelessRecipe recipe = new ShapelessRecipe(RecipeKeyList.castIronFromNuggets, ItemManager.createCastIron());
        recipe.addIngredient(9, Material.IRON_NUGGET);

        return recipe;
    }

    static ShapelessRecipe castIronFromBlock() {
        var item = ItemManager.createCastIron();
        item.setAmount(9);
        ShapelessRecipe recipe = new ShapelessRecipe(RecipeKeyList.castIronFromBlock, item);
        recipe.addIngredient(Material.IRON_BLOCK);

        return recipe;
    }

    static FurnaceRecipe ironBloom() {
        var item = ItemManager.createIronBloom();

        return new FurnaceRecipe(RecipeKeyList.ironBloom, item, RecipeChoice.exactChoice(ItemManager.createIronBurden()), 1.0f, 800);
    }

    static BlastingRecipe castIronBlast() {
        var item = ItemManager.createCastIron();

        return new BlastingRecipe(RecipeKeyList.castIronBlast, item, RecipeChoice.exactChoice(ItemManager.createDenseIronOre()), 0.75f, 200);
    }

    static BlastingRecipe ironBloomBlast() {
        var item = ItemManager.createIronBloom();

        return new BlastingRecipe(RecipeKeyList.ironBloomBlast, item, RecipeChoice.exactChoice(ItemManager.createIronBurden()), 1.0f, 400);
    }

    static BlastingRecipe coalCoke() {
        var item = ItemManager.createCoalCoke();

        return new BlastingRecipe(RecipeKeyList.coalCoke, item, RecipeChoice.exactChoice(ItemStack.of(Material.COAL)), 0.2f, 800);
    }

    static BlastingRecipe charcoalCoke() {
        var item = ItemManager.createCoalCoke();

        return new BlastingRecipe(RecipeKeyList.charcoalCoke, item, RecipeChoice.exactChoice(ItemStack.of(Material.CHARCOAL)), 0.2f, 1000);
    }

    static ShapedRecipe heavyBurden() {
        var item = ItemManager.createHeavyBurden();
        ShapedRecipe recipe = new ShapedRecipe(RecipeKeyList.heavyBurden, item);
        recipe.shape("CIC", "ICI", "CIC");
        recipe.setIngredient('I', Material.RAW_IRON_BLOCK);
        recipe.setIngredient('C', RecipeChoice.exactChoice(ItemManager.createCoalCoke()));

        return recipe;
    }

    static BlastingRecipe richBloom() {
        var item = ItemManager.createRichBloom();

        return new BlastingRecipe(RecipeKeyList.richBloom, item, RecipeChoice.exactChoice(ItemManager.createHeavyBurden()), 2.0f, 800);
    }
}
