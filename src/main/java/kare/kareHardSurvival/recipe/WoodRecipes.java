package kare.kareHardSurvival.recipe;

import kare.kareHardSurvival.KareHardSurvival;
import kare.kareHardSurvival.item.ItemManager;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Tag;
import org.bukkit.inventory.*;
import org.bukkit.plugin.Plugin;

import java.util.ArrayList;
import java.util.List;

// Planks and sticks from logs
final class WoodRecipes {
    private static final Plugin plugin = KareHardSurvival.get();

    private WoodRecipes() {
    }

    static List<ShapelessRecipe> planksSplitting() {
        Material[] logs = {
                Material.OAK_LOG,
                Material.SPRUCE_LOG,
                Material.BIRCH_LOG,
                Material.JUNGLE_LOG,
                Material.ACACIA_LOG,
                Material.DARK_OAK_LOG,
                Material.MANGROVE_LOG,
                Material.CHERRY_LOG,
                Material.PALE_OAK_LOG
        };

        List<ShapelessRecipe> planks = new ArrayList<>();
        List<NamespacedKey> keys = new ArrayList<>();

        for (Material log : logs) {
            String baseName = log.name()
                    .replace("_LOG", "");

            Material stripped = Material.matchMaterial("STRIPPED_" + baseName + "_LOG");
            if (stripped == null) continue;

            Material plank = Material.matchMaterial(baseName + "_PLANKS");
            if (plank == null) continue;

            ItemStack result = ItemStack.of(plank);

            NamespacedKey key = new NamespacedKey(plugin, "split_" + baseName.toLowerCase());
            keys.add(key);

            ShapelessRecipe recipe = new ShapelessRecipe(key, result);
            recipe.addIngredient(stripped);

            NamespacedKey keyL = new NamespacedKey(plugin, "split_" + log.name().toLowerCase());
            keys.add(keyL);

            ShapelessRecipe recipeL = new ShapelessRecipe(keyL, result.add());
            recipeL.addIngredient(log);

            planks.add(recipe);
            planks.add(recipeL);
        }

        RecipeKeyList.planks = keys.toArray(new NamespacedKey[0]);
        return planks;
    }

    static List<StonecuttingRecipe> planksCutting() {
        Material[] logs = {
                Material.OAK_LOG,
                Material.SPRUCE_LOG,
                Material.BIRCH_LOG,
                Material.JUNGLE_LOG,
                Material.ACACIA_LOG,
                Material.DARK_OAK_LOG,
                Material.MANGROVE_LOG,
                Material.CHERRY_LOG,
                Material.PALE_OAK_LOG
        };

        List<StonecuttingRecipe> planks = new ArrayList<>();
        List<NamespacedKey> keys = new ArrayList<>();

        for (Material log : logs) {
            String baseName = log.name()
                    .replace("_LOG", "");

            Material stripped = Material.matchMaterial("STRIPPED_" + baseName + "_LOG");
            if (stripped == null) continue;

            Material plank = Material.matchMaterial(baseName + "_PLANKS");
            if (plank == null) continue;

            ItemStack result = ItemStack.of(plank, 2);

            NamespacedKey key = new NamespacedKey(plugin, "stonecut_" + baseName.toLowerCase());
            keys.add(key);

            StonecuttingRecipe recipe = new StonecuttingRecipe(key, result, stripped);

            NamespacedKey keyL = new NamespacedKey(plugin, "stonecut_" + log.name().toLowerCase());
            keys.add(keyL);

            StonecuttingRecipe recipeL = new StonecuttingRecipe(keyL, result.add(2), log);

            planks.add(recipe);
            planks.add(recipeL);
        }

        RecipeKeyList.planksCut = keys.toArray(new NamespacedKey[0]);
        return planks;
    }

    // eight logs, whatever mix; the logs that went in are put into the item at the crafting table
    static ShapelessRecipe logPile() {
        ShapelessRecipe recipe = new ShapelessRecipe(RecipeKeyList.logPile, ItemManager.createLogPile());
        for (int i = 0; i < 8; i++) recipe.addIngredient(RecipeChoices.itemTag(Tag.LOGS_THAT_BURN));

        return recipe;
    }

    // two planks make two sticks, for when planks are all you have
    static ShapedRecipe sticksFromPlanks() {
        ShapedRecipe recipe = new ShapedRecipe(RecipeKeyList.sticksFromPlanks, ItemStack.of(Material.STICK, 2));
        recipe.shape("P", "P");
        recipe.setIngredient('P', RecipeChoices.itemTag(Tag.PLANKS));
        return recipe;
    }

    static List<StonecuttingRecipe> sticks() {
        Material[] planks = {
                Material.OAK_PLANKS,
                Material.SPRUCE_PLANKS,
                Material.BIRCH_PLANKS,
                Material.JUNGLE_PLANKS,
                Material.ACACIA_PLANKS,
                Material.DARK_OAK_PLANKS,
                Material.MANGROVE_PLANKS,
                Material.CHERRY_PLANKS,
                Material.PALE_OAK_PLANKS,
                Material.BAMBOO_PLANKS
        };

        List<StonecuttingRecipe> stickArray = new ArrayList<>();
        List<NamespacedKey> keys = new ArrayList<>();

        for (Material plank : planks) {
            String baseName = plank.name();

            ItemStack result = ItemStack.of(Material.STICK, 4);

            NamespacedKey key = new NamespacedKey(plugin, "stonecut_" + baseName.toLowerCase() +"_to_sticks");
            keys.add(key);

            StonecuttingRecipe recipe = new StonecuttingRecipe(key, result, plank);

            stickArray.add(recipe);
        }

        RecipeKeyList.sticksCut = keys.toArray(new NamespacedKey[0]);
        return stickArray;
    }
}
