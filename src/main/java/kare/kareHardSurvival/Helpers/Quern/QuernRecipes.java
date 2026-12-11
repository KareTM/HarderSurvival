package kare.kareHardSurvival.Helpers.Quern;

import kare.kareHardSurvival.Items.ItemManager;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class QuernRecipes {
    private static final List<Recipe> recipes = new ArrayList<>() {
        {
            add(new Recipe(ItemStack.of(Material.RAW_COPPER), ItemManager.createCrushedCopper(), 1, 1, 1));
            add(new Recipe(ItemManager.createCrushedCopper(), ItemManager.createCopperDust(), 1, 1, 2));
            add(new Recipe(ItemStack.of(Material.RAW_IRON), ItemManager.createCrushedIron(), 1, 1, 1));
            add(new Recipe(ItemManager.createCrushedIron(), ItemManager.createIronDust(), 3, 1, 2));
            add(new Recipe(ItemManager.createDenseIronOre(), ItemManager.createIronPellet(), 1, 1, 2));
            add(new Recipe(ItemStack.of(Material.CHARCOAL), ItemManager.createCharcoalDust(), 2, 1, 2));
            add(new Recipe(ItemStack.of(Material.COBBLESTONE), ItemStack.of(Material.GRAVEL), 1, 1, 4));
            add(new Recipe(ItemStack.of(Material.GRAVEL), ItemStack.of(Material.SAND), 1, 1, 4));
            add(new Recipe(ItemStack.of(Material.SANDSTONE), ItemStack.of(Material.SAND), 1, 4, 2));
            add(new Recipe(ItemStack.of(Material.RED_SANDSTONE), ItemStack.of(Material.RED_SAND), 1, 4, 2));
            add(new Recipe(ItemStack.of(Material.GLOWSTONE), ItemStack.of(Material.GLOWSTONE_DUST), 1, 4, 2));
            add(new Recipe(ItemStack.of(Material.BONE), ItemStack.of(Material.BONE_MEAL), 1, 4, 4));
            add(new Recipe(ItemStack.of(Material.WHEAT), ItemManager.createFlour(), 1, 2, 4));
            add(new Recipe(ItemStack.of(Material.AMETHYST_BLOCK), ItemStack.of(Material.AMETHYST_SHARD), 1, 4, 2));

            Material[][] flowers = {
                    {Material.DANDELION, Material.YELLOW_DYE}, {Material.POPPY, Material.RED_DYE},
                    {Material.BLUE_ORCHID, Material.LIGHT_BLUE_DYE}, {Material.ALLIUM, Material.MAGENTA_DYE},
                    {Material.AZURE_BLUET, Material.LIGHT_GRAY_DYE}, {Material.RED_TULIP, Material.RED_DYE},
                    {Material.ORANGE_TULIP, Material.ORANGE_DYE}, {Material.WHITE_TULIP, Material.LIGHT_GRAY_DYE},
                    {Material.PINK_TULIP, Material.PINK_DYE}, {Material.OXEYE_DAISY, Material.LIGHT_GRAY_DYE},
                    {Material.CORNFLOWER, Material.BLUE_DYE}, {Material.LILY_OF_THE_VALLEY, Material.WHITE_DYE},
                    {Material.WITHER_ROSE, Material.BLACK_DYE}, {Material.TORCHFLOWER, Material.ORANGE_DYE},
                    {Material.PITCHER_PLANT, Material.CYAN_DYE}, {Material.OPEN_EYEBLOSSOM, Material.ORANGE_DYE},
                    {Material.CLOSED_EYEBLOSSOM, Material.GRAY_DYE}, {Material.SUNFLOWER, Material.YELLOW_DYE},
                    {Material.LILAC, Material.MAGENTA_DYE}, {Material.ROSE_BUSH, Material.RED_DYE},
                    {Material.PEONY, Material.PINK_DYE}};
            for (Material[] flower : flowers) {
                add(new Recipe(ItemStack.of(flower[0]), ItemStack.of(flower[1]), 1, 3, 4).group("flowers"));
            }
        }};


    public static List<List<Recipe>> display() {
        List<List<Recipe>> entries = new ArrayList<>();
        Map<String, List<Recipe>> groups = new HashMap<>();
        for (Recipe recipe : recipes) {
            if (recipe.group == null) {
                entries.add(List.of(recipe));
                continue;
            }

            List<Recipe> members = groups.get(recipe.group);
            if (members == null) {
                members = new ArrayList<>();
                groups.put(recipe.group, members);
                entries.add(members);
            }
            members.add(recipe);
        }
        return entries;
    }

    public static Recipe getRecipeByInput(ItemStack input) {
        for (Recipe recipe : recipes) {
            if (recipe.input.asOne().equals(input.asOne())) return recipe;
        }

        return null;
    }

    public static int getSim(ItemStack input, Recipe recipe) {
        return getSim(input, recipe, 1);
    }

    // capacity = tier multiplier
    public static int getSim(ItemStack input, Recipe recipe, int capacity) {
        var in = input.getAmount();
        int mult = 0;
        while (mult < recipe.max_simultaneous * capacity && in >= (mult + 1) * recipe.in_num) {
            mult++;
        }

        return mult;
    }

    public static ItemStack getRecipeOutput(Recipe recipe, int mult) {
        return recipe.output.asQuantity(recipe.out_num * mult);
    }

    public static class Recipe {
        public ItemStack input;
        public ItemStack output;
        public int in_num;
        public int out_num;
        public int max_simultaneous;
        public String group;

        public Recipe(ItemStack input, ItemStack output, int numerator, int denominator, int max_sim) {
            this.input = input;
            this.output = output;
            in_num = numerator;
            out_num = denominator;
            max_simultaneous = max_sim;
        }

        public Recipe group(String group) {
            this.group = group;
            return this;
        }
    }
}
