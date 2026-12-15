package kare.kareHardSurvival.forge;

import com.fren_gor.ultimateAdvancementAPI.advancement.Advancement;
import kare.kareHardSurvival.advancement.AdvancementManager;
import kare.kareHardSurvival.advancement.Granter;
import kare.kareHardSurvival.advancement.GranterBuilder;
import kare.kareHardSurvival.item.ItemManager;
import kare.kareHardSurvival.recipe.RecipeKeyList;
import kare.kareHardSurvival.util.FlagHelper;
import kare.kareHardSurvival.util.InventoryHelpers;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.*;
import java.util.function.Supplier;

public class ForgeRecipes {
    private static final Map<NamespacedKey, ForgeRecipe> recipes = new LinkedHashMap<>() {
        {
            put(RecipeKeyList.copperAxe, new ForgeRecipe(RecipeKeyList.copperAxe, Component.text("Forged Copper Axe"),
                    ItemManager.createForgedCopperAxe(), 5, ItemManager.createHeatedCopper().asQuantity(3), ItemStack.of(Material.STICK, 2)));
            put(RecipeKeyList.copperPick, new ForgeRecipe(RecipeKeyList.copperPick, Component.text("Forged Copper Pickaxe"),
                    ItemManager.createForgedCopperPick(), 5, ItemManager.createHeatedCopper().asQuantity(3), ItemStack.of(Material.STICK, 2)));
            put(RecipeKeyList.copperShovel, new ForgeRecipe(RecipeKeyList.copperShovel, Component.text("Forged Copper Shovel"),
                    ItemManager.createForgedCopperShovel(), 3, ItemManager.createHeatedCopper().asQuantity(1), ItemStack.of(Material.STICK, 2)));
            put(RecipeKeyList.copperHammer, new ForgeRecipe(RecipeKeyList.copperHammer, Component.text("Forged Copper Hammer"),
                    ItemManager.createForgedCopperHammer(), 7, ItemManager.createHeatedCopper().asQuantity(5), ItemStack.of(Material.STICK, 2)));
            put(RecipeKeyList.copperSword, new ForgeRecipe(RecipeKeyList.copperSword, Component.text("Forged Copper Sword"),
                    ItemManager.createForgedCopperSword(), 4, ItemManager.createHeatedCopper().asQuantity(2), ItemStack.of(Material.STICK, 1)));
            put(RecipeKeyList.copperProPick, new ForgeRecipe(RecipeKeyList.copperProPick, Component.text("Forged Copper Prospector Pickaxe"),
                    ItemManager.createForgedCopperProspectorPick(), 6, ItemManager.createHeatedCopper().asQuantity(4), ItemStack.of(Material.STICK, 2)));
            put(RecipeKeyList.copperHelmet, new ForgeRecipe(RecipeKeyList.copperHelmet, Component.text("Copper Helmet"),
                    ItemStack.of(Material.COPPER_HELMET), 7, ItemManager.createHeatedCopper().asQuantity(5)));
            put(RecipeKeyList.copperChestplate, new ForgeRecipe(RecipeKeyList.copperChestplate, Component.text("Copper Chestplate"),
                    ItemStack.of(Material.COPPER_CHESTPLATE), 9, ItemManager.createHeatedCopper().asQuantity(8)));
            put(RecipeKeyList.copperLeggings, new ForgeRecipe(RecipeKeyList.copperLeggings, Component.text("Copper Leggings"),
                    ItemStack.of(Material.COPPER_LEGGINGS), 8, ItemManager.createHeatedCopper().asQuantity(7)));
            put(RecipeKeyList.copperBoots, new ForgeRecipe(RecipeKeyList.copperBoots, Component.text("Copper Boots"),
                    ItemStack.of(Material.COPPER_BOOTS), 6, ItemManager.createHeatedCopper().asQuantity(4)));
            put(RecipeKeyList.wroughtIron, new ForgeRecipe(RecipeKeyList.wroughtIron, Component.text("Wrought Iron Ingot"),
                    ItemManager.createWroughtIron(), 10, ItemManager.createIronBloom().asQuantity(1)));
            put(RecipeKeyList.wroughtIronRich, new ForgeRecipe(RecipeKeyList.wroughtIronRich, Component.text("Wrought Iron Ingot"),
                    ItemManager.createWroughtIron().asQuantity(4), 20, ItemManager.createRichBloom().asQuantity(1)));
            put(RecipeKeyList.wroughtIronPure, new ForgeRecipe(RecipeKeyList.wroughtIronPure, Component.text("Wrought Iron Ingot"),
                    ItemManager.createWroughtIron().asQuantity(2), 12, ItemManager.createPureIronBloom().asQuantity(1)));
            put(RecipeKeyList.ironAxe, new ForgeRecipe(RecipeKeyList.ironAxe, Component.text("Wrought Iron Axe"),
                    ItemManager.createWroughtIronAxe(), 9, ItemManager.createWroughtIron().asQuantity(3), ItemStack.of(Material.STICK, 2)));
            put(RecipeKeyList.ironPick, new ForgeRecipe(RecipeKeyList.ironPick, Component.text("Wrought Iron Pickaxe"),
                    ItemManager.createWroughtIronPick(), 9, ItemManager.createWroughtIron().asQuantity(3), ItemStack.of(Material.STICK, 2)));
            put(RecipeKeyList.ironShovel, new ForgeRecipe(RecipeKeyList.ironShovel, Component.text("Wrought Iron Shovel"),
                    ItemManager.createWroughtIronShovel(), 6, ItemManager.createWroughtIron().asQuantity(1), ItemStack.of(Material.STICK, 2)));
            put(RecipeKeyList.ironHammer, new ForgeRecipe(RecipeKeyList.ironHammer, Component.text("Wrought Iron Hammer"),
                    ItemManager.createWroughtIronHammer(), 15, ItemManager.createWroughtIron().asQuantity(5), ItemStack.of(Material.STICK, 2)));
            put(RecipeKeyList.ironSword, new ForgeRecipe(RecipeKeyList.ironSword, Component.text("Wrought Iron Sword"),
                    ItemManager.createWroughtIronSword(), 7, ItemManager.createWroughtIron().asQuantity(2), ItemStack.of(Material.STICK, 1)));
            put(RecipeKeyList.ironProPick, new ForgeRecipe(RecipeKeyList.ironProPick, Component.text("Wrought Iron Prospector Pickaxe"),
                    ItemManager.createWroughtIronProspectorPick(), 10, ItemManager.createWroughtIron().asQuantity(4), ItemStack.of(Material.STICK, 2)));
            put(RecipeKeyList.ironHelmet, new ForgeRecipe(RecipeKeyList.ironHelmet, Component.text("Wrought Iron Helmet"),
                    ItemStack.of(Material.IRON_HELMET), 16, ItemManager.createWroughtIron().asQuantity(5)));
            put(RecipeKeyList.ironChestplate, new ForgeRecipe(RecipeKeyList.ironChestplate, Component.text("Wrought Iron Chestplate"),
                    ItemStack.of(Material.IRON_CHESTPLATE), 20, ItemManager.createWroughtIron().asQuantity(8)));
            put(RecipeKeyList.ironLeggings, new ForgeRecipe(RecipeKeyList.ironLeggings, Component.text("Wrought Iron Leggings"),
                    ItemStack.of(Material.IRON_LEGGINGS), 18, ItemManager.createWroughtIron().asQuantity(7)));
            put(RecipeKeyList.ironBoots, new ForgeRecipe(RecipeKeyList.ironBoots, Component.text("Wrought Iron Boots"),
                    ItemStack.of(Material.IRON_BOOTS), 14, ItemManager.createWroughtIron().asQuantity(4)));
            put(RecipeKeyList.steelIngot, new ForgeRecipe(RecipeKeyList.steelIngot, Component.text("Steel Ingot"),
                    ItemManager.createSteel(), 22, ItemManager.createSteelBillet().asQuantity(1)));
            put(RecipeKeyList.steelAxe, new ForgeRecipe(RecipeKeyList.steelAxe, Component.text("Steel Axe"),
                    ItemManager.createSteelAxe(), 18, ItemManager.createSteel().asQuantity(3), ItemStack.of(Material.STICK, 2)));
            put(RecipeKeyList.steelPick, new ForgeRecipe(RecipeKeyList.steelPick, Component.text("Steel Pickaxe"),
                    ItemManager.createSteelPick(), 18, ItemManager.createSteel().asQuantity(3), ItemStack.of(Material.STICK, 2)));
            put(RecipeKeyList.steelProPick, new ForgeRecipe(RecipeKeyList.steelProPick, Component.text("Steel Prospector Pickaxe"),
                    ItemManager.createSteelProspectorPick(), 20, ItemManager.createSteel().asQuantity(4), ItemStack.of(Material.STICK, 2)));
            put(RecipeKeyList.steelShovel, new ForgeRecipe(RecipeKeyList.steelShovel, Component.text("Steel Shovel"),
                    ItemManager.createSteelShovel(), 12, ItemManager.createSteel().asQuantity(1), ItemStack.of(Material.STICK, 2)));
            put(RecipeKeyList.steelHammer, new ForgeRecipe(RecipeKeyList.steelHammer, Component.text("Steel Hammer"),
                    ItemManager.createSteelHammer(), 25, ItemManager.createSteel().asQuantity(5), ItemStack.of(Material.STICK, 2)));
            put(RecipeKeyList.steelSword, new ForgeRecipe(RecipeKeyList.steelSword, Component.text("Steel Sword"),
                    ItemManager.createSteelSword(), 14, ItemManager.createSteel().asQuantity(2), ItemStack.of(Material.STICK, 1)));
            put(RecipeKeyList.steelHelmet, new ForgeRecipe(RecipeKeyList.steelHelmet, Component.text("Steel Helmet"),
                    ItemManager.createSteelHelmet(), 28, ItemManager.createSteel().asQuantity(5)));
            put(RecipeKeyList.steelChestplate, new ForgeRecipe(RecipeKeyList.steelChestplate, Component.text("Steel Chestplate"),
                    ItemManager.createSteelChestplate(), 32, ItemManager.createSteel().asQuantity(8)));
            put(RecipeKeyList.steelLeggings, new ForgeRecipe(RecipeKeyList.steelLeggings, Component.text("Steel Leggings"),
                    ItemManager.createSteelLeggings(), 30, ItemManager.createSteel().asQuantity(7)));
            put(RecipeKeyList.steelBoots, new ForgeRecipe(RecipeKeyList.steelBoots, Component.text("Steel Boots"),
                    ItemManager.createSteelBoots(), 26, ItemManager.createSteel().asQuantity(4)));
        }
    };

    // the advancement that unlocks each recipe, unlisted = from the start
    private static final Map<NamespacedKey, Supplier<Advancement>> UNLOCKS = new HashMap<>();

    static {
        unlock(() -> AdvancementManager.IronBloom, RecipeKeyList.wroughtIron);
        unlock(() -> AdvancementManager.RichBloom, RecipeKeyList.wroughtIronRich);
        unlock(() -> AdvancementManager.PureIron, RecipeKeyList.wroughtIronPure);
        unlock(() -> AdvancementManager.WroughtIron, RecipeKeyList.ironAxe, RecipeKeyList.ironPick, RecipeKeyList.ironShovel,
                RecipeKeyList.ironHammer, RecipeKeyList.ironSword, RecipeKeyList.ironProPick, RecipeKeyList.ironHelmet,
                RecipeKeyList.ironChestplate, RecipeKeyList.ironLeggings, RecipeKeyList.ironBoots);
        unlock(() -> AdvancementManager.SteelBillet, RecipeKeyList.steelIngot);
        unlock(() -> AdvancementManager.SteelIngot, RecipeKeyList.steelAxe, RecipeKeyList.steelPick, RecipeKeyList.steelProPick,
                RecipeKeyList.steelShovel, RecipeKeyList.steelHammer, RecipeKeyList.steelSword, RecipeKeyList.steelHelmet,
                RecipeKeyList.steelChestplate, RecipeKeyList.steelLeggings, RecipeKeyList.steelBoots);
    }

    private static final Set<NamespacedKey> IRON_FORGE_ONLY = Set.of(RecipeKeyList.steelIngot, RecipeKeyList.steelAxe,
            RecipeKeyList.steelPick, RecipeKeyList.steelProPick, RecipeKeyList.steelShovel, RecipeKeyList.steelHammer,
            RecipeKeyList.steelSword, RecipeKeyList.steelHelmet, RecipeKeyList.steelChestplate,
            RecipeKeyList.steelLeggings, RecipeKeyList.steelBoots);

    public static boolean requiresIronForge(ForgeRecipe recipe) {
        return IRON_FORGE_ONLY.contains(recipe.key);
    }

    private static void unlock(Supplier<Advancement> advancement, NamespacedKey... keys) {
        for (NamespacedKey key : keys) UNLOCKS.put(key, advancement);
    }

    // single input slot, ingot recipes only
    private static final List<NamespacedKey> HELVE_RECIPES = List.of(RecipeKeyList.wroughtIron, RecipeKeyList.wroughtIronRich,
            RecipeKeyList.wroughtIronPure, RecipeKeyList.steelIngot);

    // lore from the helve gui must not break matching
    private static ItemStack unlored(ItemStack stack) {
        ItemStack copy = stack.clone();
        copy.unsetData(io.papermc.paper.datacomponent.DataComponentTypes.LORE);
        return copy;
    }

    public static ForgeRecipe helveRecipeFor(ItemStack input) {
        if (input == null || input.isEmpty()) return null;

        ItemStack probe = unlored(InventoryHelpers.stripIFUUID(input.asOne()));
        for (NamespacedKey key : HELVE_RECIPES) {
            ForgeRecipe recipe = recipes.get(key);
            if (recipe != null && recipe.itemsRequirement.size() == 1
                    && unlored(recipe.itemsRequirement.get(0).asOne()).equals(probe)) return recipe;
        }
        return null;
    }

    public static int getTupReduction(ItemStack tup) {
        if (FlagHelper.hasFlag(tup, FlagHelper.flagTupSteel)) return 50;
        if (FlagHelper.hasFlag(tup, FlagHelper.flagTupIron)) return 25;
        return 0;
    }

    public static int actionsFor(ForgeRecipe recipe, int reduction) {
        return Math.max((int) Math.round((100.0 - reduction) * recipe.actionCount / 100.0), 1);
    }

    public static boolean isUnlocked(Player player, ForgeRecipe recipe) {
        Supplier<Advancement> unlock = UNLOCKS.get(recipe.key);
        if (unlock == null) return true;

        Advancement advancement = unlock.get();
        return advancement.getProgression(player) >= advancement.getMaxProgression();
    }

    public static List<Granter> rules = List.of(
            GranterBuilder.of(ItemManager.createForgedCopperPick()).grant(AdvancementManager.ForgedPickaxe).build(),
            GranterBuilder.of(ItemManager.createForgedCopperHammer()).grant(AdvancementManager.ForgedHammer).build(),
            GranterBuilder.of(ItemStack.of(Material.COPPER_HELMET))
                    .addItems(List.of(ItemStack.of(Material.COPPER_CHESTPLATE), ItemStack.of(Material.COPPER_LEGGINGS),
                            ItemStack.of(Material.COPPER_BOOTS))).grant(AdvancementManager.SuitedUp).build(),
            // pure iron skips the bloom steps, grant them here
            GranterBuilder.of(ItemManager.createWroughtIron()).discover(RecipeKeyList.furnaceIron, RecipeKeyList.ironForge, RecipeKeyList.ironQuern,
                    RecipeKeyList.helve, RecipeKeyList.wroughtIronTup)
                    .grant(AdvancementManager.IronBurden).grant(AdvancementManager.IronBloom).grant(AdvancementManager.WroughtIron).build(),
            GranterBuilder.of(ItemManager.createWroughtIronHammer()).grant(AdvancementManager.IronHammer).build(),
            GranterBuilder.of(ItemManager.createWroughtIronPick()).grant(AdvancementManager.IronPick).build(),
            GranterBuilder.of(ItemStack.of(Material.IRON_HELMET))
                    .addItems(List.of(ItemStack.of(Material.IRON_CHESTPLATE), ItemStack.of(Material.IRON_LEGGINGS),
                            ItemStack.of(Material.IRON_BOOTS))).grant(AdvancementManager.IronArmor).build(),
            GranterBuilder.of(ItemManager.createForgedCopperProspectorPick()).addItems(List.of(
                    ItemManager.createWroughtIronProspectorPick(), ItemManager.createSteelProspectorPick()))
                    .grant(AdvancementManager.Prospecting).build(),
            GranterBuilder.of(ItemManager.createSteel()).discover(RecipeKeyList.steelTup).grant(AdvancementManager.SteelIngot).build(),
            GranterBuilder.of(ItemManager.createSteelHammer()).grant(AdvancementManager.SteelHammer).build(),
            GranterBuilder.of(ItemManager.createSteelPick()).grant(AdvancementManager.SteelPick).build(),
            GranterBuilder.of(ItemManager.createSteelHelmet()).addItems(List.of(ItemManager.createSteelChestplate(),
                    ItemManager.createSteelLeggings(), ItemManager.createSteelBoots())).grant(AdvancementManager.SteelArmor).build()
    );

    public static int getReduction(ItemStack item) {
        if (item == null)
            return 0;

        int tier = 0;

        var eff = item.getEnchantmentLevel(Enchantment.EFFICIENCY);
        var eff_reduction = switch (eff) {
            case 1 -> 5;
            case 2 -> 10;
            case 3 -> 13;
            case 4 -> 16;
            case 5 -> 20;
            default -> 0;
        };

        if (FlagHelper.hasFlag(item, FlagHelper.flagHammerTier1)) tier = 1;
        else if (FlagHelper.hasFlag(item, FlagHelper.flagHammerTier2)) tier = 2;
        else if (FlagHelper.hasFlag(item, FlagHelper.flagHammerTier3)) tier = 3;
        else if (FlagHelper.hasFlag(item, FlagHelper.flagHammerTier4)) tier = 4;

        return eff_reduction + switch (tier) {
            case 1 -> 0;
            case 2 -> 25;
            case 3 -> 50;
            case 4 -> 75;
            default -> -1;
        };
    }

    public static final List<NamespacedKey> recipeKeys = List.of(recipes.keySet().toArray(new NamespacedKey[0]));

    public static NamespacedKey getNextRecipeKey(NamespacedKey current) {
        if (current == null || !recipes.containsKey(current))
            return recipeKeys.getFirst();

        int idx = recipeKeys.indexOf(current);
        if (idx == -1 || idx + 1 >= recipes.size()) return recipeKeys.getFirst();
        return recipeKeys.get(idx + 1);
    }

    public static ForgeRecipe getRecipe(NamespacedKey key) {
        if (key == null || !recipes.containsKey(key))
            return null;
        return recipes.get(key);
    }

    public static List<ForgeRecipe> getAllRecipes() {
        return new ArrayList<>(recipes.values());
    }

    public static void recipeLore(ItemMeta meta, ForgeRecipe recipe) {
        meta.lore(new ArrayList<>() {
            {
                add(Component.text("Cost:").decoration(TextDecoration.ITALIC, false));
                for (ItemStack req : recipe.itemsRequirement) {
                    TextComponent text = Component.text("  " + req.getAmount() + "x ").color(NamedTextColor.BLUE).
                            append(req.displayName()).decoration(TextDecoration.ITALIC, false);
                    add(text);
                }
                add(Component.text(""));
                add(Component.text("Needs ").decoration(TextDecoration.ITALIC, false).color(NamedTextColor.GRAY).
                        append(Component.text(recipe.actionCount).color(NamedTextColor.RED)).
                        append(Component.text(" actions").decoration(TextDecoration.ITALIC, false)));
                add(Component.text(""));
                add(Component.text("Click to select this recipe").decoration(TextDecoration.ITALIC, false).color(NamedTextColor.WHITE));
            }
        });
    }

    public static void recipeLore(ItemMeta meta, ForgeRecipe recipe, int reduction) {
        int usedCount = Math.max((int) Math.round((100.0 - reduction) * recipe.actionCount / 100.0), 1);

        meta.lore(new ArrayList<>() {
            {
                add(Component.text("Cost:").decoration(TextDecoration.ITALIC, false));
                for (ItemStack req : recipe.itemsRequirement) {
                    TextComponent text = Component.text("  " + req.getAmount() + "x ").color(NamedTextColor.BLUE).
                            append(req.displayName()).decoration(TextDecoration.ITALIC, false);
                    add(text);
                }
                add(Component.text(""));
                add(Component.text("Needs ").decoration(TextDecoration.ITALIC, false).color(NamedTextColor.GRAY).
                        append(Component.text(usedCount).color(NamedTextColor.RED).decoration(TextDecoration.BOLD, true)).
                        append(Component.text(" actions").decoration(TextDecoration.ITALIC, false)));
                add(Component.text(""));
                add(Component.text("Click to select another").decoration(TextDecoration.ITALIC, false).color(NamedTextColor.WHITE));
            }
        });
    }

    public static class ForgeRecipe {
        public NamespacedKey key;
        public Component name;
        public ItemStack output;
        public List<ItemStack> itemsRequirement;
        public int actionCount;

        public ForgeRecipe(NamespacedKey key, Component name, ItemStack output, int actionCount, ItemStack... itemsRequirement) {
            this.key = key;
            this.name = name;
            this.output = output;
            this.actionCount = actionCount;
            this.itemsRequirement = List.of(itemsRequirement);
        }
    }
}
