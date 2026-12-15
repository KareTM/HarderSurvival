package kare.kareHardSurvival.item;

import kare.kareHardSurvival.prospecting.ProspectTier;
import kare.kareHardSurvival.pack.PackConfig;
import kare.kareHardSurvival.util.FlagHelper;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.util.TriState;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.Tag;
import org.bukkit.block.BlockType;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.function.Predicate;
import java.util.function.Supplier;

// ItemRegistry finds the create* methods by reflection
public class ItemManager {
    private record Stats(double damage, double speedModifier) {}

    private record Tier(String id, String name, String family, int durability, float mining,
                        Supplier<List<BlockType>> pickBlocks, NamespacedKey pickFlag, NamespacedKey hammerFlag,
                        NamespacedKey[] axeFlags, Stats pick, Stats axe, Stats shovel, Stats hammer, Stats sword) {
        Material material(String tool) {
            return Material.valueOf(family + "_" + tool);
        }
    }

    private static final Tier CRAFTED_COPPER = new Tier("copper", "Crafted Copper", "COPPER", 100, 2.5f,
            ItemManager::stoneBreakable, FlagHelper.flagPickTier2, FlagHelper.flagHammerTier1,
            new NamespacedKey[]{FlagHelper.flagSticks, FlagHelper.flagAxe},
            new Stats(2, -2.8), new Stats(5, -3.2), new Stats(2, -3), new Stats(7, -3.5), new Stats(4, -2.4));

    private static final Tier FORGED_COPPER = new Tier("forged_copper", "Forged Copper", "COPPER", 160, 3.5f,
            ItemManager::forgedBreakable, FlagHelper.flagPickTier3, FlagHelper.flagHammerTier2,
            new NamespacedKey[0],
            new Stats(2.5, -2.8), new Stats(7, -3.2), new Stats(2.5, -3), new Stats(8, -3.5), new Stats(5, -2.4));

    private static final Tier WROUGHT_IRON = new Tier("wrought_iron", "Wrought Iron", "IRON", 275, 4.5f,
            ItemManager::ironBreakable, FlagHelper.flagPickTier4, FlagHelper.flagHammerTier3,
            new NamespacedKey[0],
            new Stats(4, -2.5), new Stats(8, -3.0), new Stats(4, -2.8), new Stats(9, -3.5), new Stats(6, -2.0));

    private static final Tier STEEL = new Tier("steel", "Steel", "IRON", 500, 6.f,
            ItemManager::anyPickaxeBlock, FlagHelper.flagPickTier5, FlagHelper.flagHammerTier4,
            new NamespacedKey[0],
            new Stats(5, -2.5), new Stats(9, -3.0), new Stats(5, -2.8), new Stats(10, -3.5), new Stats(7, -2.0));

    public static @NotNull ItemStack createHandaxe() {
        return ItemBuilder.of(Material.FLINT)
                .id("handaxe")
                .durability(20)
                .toolSpeed(1.25f)
                .name("Handaxe")
                .maxStack(1)
                .flag(FlagHelper.flagSticks, FlagHelper.flagFlint, FlagHelper.flagNoCraft)
                .build();
    }

    public static @NotNull ItemStack createFlintAxe(boolean withTwine) {
        var builder = ItemBuilder.of(Material.STONE_AXE).id(withTwine ? "flint_axe" : "flint_axe_untwined").noTool().durability(40);
        if (!withTwine) builder.damage(20).lore(Component.text("Missing twine - Half Durability"));
        return builder
                .name("Flint Axe")
                .mines(Tag.MINEABLE_AXE, 1.5f, TriState.NOT_SET)
                .melee(4, -3.2)
                .flag(FlagHelper.flagSticks, FlagHelper.flagAxe)
                .build();
    }

    public static @NotNull ItemStack createFlintShovel() {
        return ItemBuilder.of(Material.STONE_SHOVEL)
                .id("flint_shovel")
                .noTool()
                .durability(30)
                .name("Flint Shovel")
                .mines(Tag.MINEABLE_SHOVEL, 1.5f, TriState.NOT_SET)
                .melee(1.5, -3)
                .build();
    }

    public static @NotNull ItemStack createFlintKnife(boolean withTwine) {
        var builder = ItemBuilder.of(Material.STONE_SWORD).id(withTwine ? "flint_knife" : "flint_knife_untwined").noWeapon().durability(40);
        if (!withTwine) builder.damage(20).lore(Component.text("Missing twine - Half Durability"));
        return builder
                .name("Flint Knife")
                .weapon(1)
                .melee(2, -2)
                .toolSpeed(1.5f)
                .flag(FlagHelper.flagSticks, FlagHelper.flagGrass, FlagHelper.flagCarvingTool)
                .build();
    }

    public static @NotNull ItemStack createFlintPick() {
        return ItemBuilder.of(Material.STONE_PICKAXE)
                .id("flint_pick")
                .durability(40)
                .name("Flint Pickaxe")
                .mines(stoneBreakable(), 1.75f, TriState.TRUE)
                .melee(1.5, -2.8)
                .flag(FlagHelper.flagPickTier1)
                .build();
    }

    public static @NotNull ItemStack createCopperPick() { return pick(CRAFTED_COPPER); }
    public static @NotNull ItemStack createCopperAxe() { return axe(CRAFTED_COPPER); }
    public static @NotNull ItemStack createCopperShovel() { return shovel(CRAFTED_COPPER); }
    public static @NotNull ItemStack createCopperHammer() { return hammer(CRAFTED_COPPER); }
    public static @NotNull ItemStack createCopperSword() { return sword(CRAFTED_COPPER); }

    public static @NotNull ItemStack createForgedCopperPick() { return pick(FORGED_COPPER); }
    public static @NotNull ItemStack createForgedCopperAxe() { return axe(FORGED_COPPER); }
    public static @NotNull ItemStack createForgedCopperShovel() { return shovel(FORGED_COPPER); }
    public static @NotNull ItemStack createForgedCopperHammer() { return hammer(FORGED_COPPER); }
    public static @NotNull ItemStack createForgedCopperSword() { return sword(FORGED_COPPER); }

    public static @NotNull ItemStack createWroughtIronPick() { return pick(WROUGHT_IRON); }
    public static @NotNull ItemStack createWroughtIronAxe() { return axe(WROUGHT_IRON); }
    public static @NotNull ItemStack createWroughtIronShovel() { return shovel(WROUGHT_IRON); }
    public static @NotNull ItemStack createWroughtIronHammer() { return hammer(WROUGHT_IRON); }
    public static @NotNull ItemStack createWroughtIronSword() { return sword(WROUGHT_IRON); }

    public static @NotNull ItemStack createSteelPick() { return pick(STEEL); }
    public static @NotNull ItemStack createSteelAxe() { return axe(STEEL); }
    public static @NotNull ItemStack createSteelShovel() { return shovel(STEEL); }
    public static @NotNull ItemStack createSteelHammer() { return hammer(STEEL); }
    public static @NotNull ItemStack createSteelSword() { return sword(STEEL); }

    public static @NotNull ItemStack createSteelHelmet() {
        return steelArmor("steel_helmet", Material.LEATHER_HELMET, "Steel Helmet", "helmet", EquipmentSlotGroup.HEAD, 3);
    }

    public static @NotNull ItemStack createSteelChestplate() {
        return steelArmor("steel_chestplate", Material.LEATHER_CHESTPLATE, "Steel Chestplate", "chestplate", EquipmentSlotGroup.CHEST, 7);
    }

    public static @NotNull ItemStack createSteelLeggings() {
        return steelArmor("steel_leggings", Material.LEATHER_LEGGINGS, "Steel Leggings", "leggings", EquipmentSlotGroup.LEGS, 6);
    }

    public static @NotNull ItemStack createSteelBoots() {
        return steelArmor("steel_boots", Material.LEATHER_BOOTS, "Steel Boots", "boots", EquipmentSlotGroup.FEET, 3);
    }

    public static @NotNull ItemStack createForgedCopperProspectorPick() {
        return prospector("forged_copper_prospector_pick", Material.COPPER_PICKAXE, "Forged Copper Prospector Pickaxe",
                150, ProspectTier.COPPER, 2.5, -2.8);
    }

    public static @NotNull ItemStack createWroughtIronProspectorPick() {
        return prospector("wrought_iron_prospector_pick", Material.IRON_PICKAXE, "Wrought Iron Prospector Pickaxe",
                250, ProspectTier.IRON, 4, -2.5);
    }

    public static @NotNull ItemStack createSteelProspectorPick() {
        return prospector("steel_prospector_pick", Material.IRON_PICKAXE, "Steel Prospector Pickaxe",
                450, ProspectTier.STEEL, 5, -2.5);
    }

    public static @NotNull ItemStack createCrushedCopper() {
        return component("crushed_copper", Material.LEAF_LITTER, "Crushed Copper")
                .flag(FlagHelper.flagNoBurn).flag(FlagHelper.flagNoCompost).build();
    }

    public static @NotNull ItemStack createCopperDust() {
        return component("copper_dust", Material.GLOWSTONE_DUST, "Copper Dust")
                .flag(FlagHelper.flagNoCraft).flag(FlagHelper.flagNoPotion).build();
    }

    public static @NotNull ItemStack createHeatedCopper() {
        return ItemBuilder.of(Material.COPPER_INGOT)
                .id("heated_copper")
                .name("Heated Copper Ingot")
                .flag(FlagHelper.flagRequiresFurnaceTier2)
                .build();
    }

    public static @NotNull ItemStack createCastIron() {
        return ItemBuilder.of(Material.IRON_INGOT)
                .id("cast_iron")
                .name("Cast Iron Ingot")
                .flag(FlagHelper.flagRequiresFurnaceTier2)
                .build();
    }

    public static @NotNull ItemStack createWroughtIron() {
        return ItemBuilder.of(Material.IRON_INGOT)
                .id("wrought_iron")
                .name("Wrought Iron Ingot")
                .build();
    }

    public static @NotNull ItemStack createSteel() {
        return ItemBuilder.of(Material.IRON_INGOT)
                .id("steel")
                .name("Steel Ingot")
                .flag(FlagHelper.flagCraftOnlyPlugin)
                .build();
    }

    public static @NotNull ItemStack createTwine() {
        return component("twine", Material.PALE_HANGING_MOSS, "Twine").build();
    }

    public static @NotNull ItemStack createFurnaceCore() {
        return component("furnace_core", Material.FURNACE, "Furnace Core")
                .lore(Component.text("Crafting Component").color(NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false))
                .build();
    }

    public static @NotNull ItemStack createCrushedIron() {
        return component("crushed_iron", Material.GRAVEL, "Crushed Iron")
                .flag(FlagHelper.flagCraftOnlyPlugin).build();
    }

    public static @NotNull ItemStack createIronDust() {
        return component("iron_dust", Material.GUNPOWDER, "Iron Dust")
                .flag(FlagHelper.flagCraftOnlyPlugin, FlagHelper.flagNoPotion).build();
    }

    public static @NotNull ItemStack createCharcoalDust() {
        return component("charcoal_dust", Material.FIREWORK_STAR, "Charcoal Dust")
                .flag(FlagHelper.flagCraftOnlyPlugin).build();
    }

    public static @NotNull ItemStack createIronBurden() {
        return component("iron_burden", Material.COAL_BLOCK, "Iron Burden")
                .flag(FlagHelper.flagNoBurn, FlagHelper.flagCraftOnlyPlugin)
                .build();
    }

    public static @NotNull ItemStack createPureIronBurden() {
        return component("pure_iron_burden", Material.SMOOTH_BASALT, "Pure Iron Burden")
                .flag(FlagHelper.flagNoBurn, FlagHelper.flagCraftOnlyPlugin).build();
    }

    public static @NotNull ItemStack createDenseIronOre() {
        return component("dense_iron_ore", Material.RAW_IRON, "Dense Raw Iron")
                .flag(FlagHelper.flagNoBurn, FlagHelper.flagNoCraft)
                .build();
    }

    public static @NotNull ItemStack createIronPellet() {
        return component("iron_pellet", Material.DEAD_TUBE_CORAL, "Iron Pellet")
                .flag(FlagHelper.flagNoBurn, FlagHelper.flagNoCraft).build();
    }

    public static @NotNull ItemStack createIronBloom() {
        return component("iron_bloom", Material.ANCIENT_DEBRIS, "Iron Bloom")
                .flag(FlagHelper.flagRequiresFurnaceTier2, FlagHelper.flagNoBurn, FlagHelper.flagNoCraft, FlagHelper.flagNoSmelt)
                .build();
    }

    public static @NotNull ItemStack createPureIronBloom() {
        return component("pure_iron_bloom", Material.ANCIENT_DEBRIS, "Pure Iron Bloom")
                .flag(FlagHelper.flagRequiresFurnaceTier2, FlagHelper.flagNoBurn, FlagHelper.flagNoCraft, FlagHelper.flagNoSmelt)
                .build();
    }

    public static @NotNull ItemStack createCoalCoke() {
        return component("coal_coke", Material.COAL, "Coal Coke")
                .flag(FlagHelper.flagCraftOnlyPlugin, FlagHelper.flagNoSmelt)
                .build();
    }

    public static @NotNull ItemStack createHeavyBurden() {
        return component("heavy_burden", Material.COAL_BLOCK, "Heavy Iron Burden")
                .flag(FlagHelper.flagNoBurn, FlagHelper.flagNoCraft)
                .build();
    }

    public static @NotNull ItemStack createRichBloom() {
        return component("rich_bloom", Material.ANCIENT_DEBRIS, "Rich Iron Bloom")
                .flag(FlagHelper.flagNoBurn, FlagHelper.flagNoCraft, FlagHelper.flagNoSmelt)
                .build();
    }

    public static @NotNull ItemStack createPadding() {
        return component("padding", Material.CREAKING_HEART, "Oven Padding")
                .flag(FlagHelper.flagNoBurn, FlagHelper.flagCraftOnlyPlugin, FlagHelper.flagNoSmelt)
                .build();
    }

    public static @NotNull ItemStack createSteelCharge() {
        return component("steel_charge", Material.COAL_BLOCK, "Steel Charge")
                .flag(FlagHelper.flagNoBurn, FlagHelper.flagNoCraft)
                .build();
    }

    public static @NotNull ItemStack createSteelBillet() {
        return component("steel_billet", Material.TUFF, "Steel Billet")
                .flag(FlagHelper.flagRequiresFurnaceTier4, FlagHelper.flagNoBurn, FlagHelper.flagNoCraft, FlagHelper.flagNoSmelt)
                .build();
    }

    public static @NotNull ItemStack createHighCarbonBurden() {
        return component("high_carbon_burden", Material.COAL_BLOCK, "High Carbon Burden")
                .flag(FlagHelper.flagNoBurn, FlagHelper.flagNoCraft)
                .build();
    }

    public static @NotNull ItemStack createPigIronMass() {
        return component("pig_iron_mass", Material.DRIPSTONE_BLOCK, "Pig Iron Mass")
                .flag(FlagHelper.flagRequiresFurnaceTier4, FlagHelper.flagNoBurn, FlagHelper.flagNoCraft)
                .build();
    }

    public static @NotNull ItemStack createCraftingTable() {
        return ItemBuilder.of(Material.CRAFTING_TABLE)
                .id("crafting_table")
                .name("Unfinished Crafting Table")
                .lore(Component.text("Requires carving by knife").color(NamedTextColor.RED).decoration(TextDecoration.ITALIC, false))
                .flag(FlagHelper.flagRequiresCarving)
                .build();
    }

    public static @NotNull ItemStack createFurnace() {
        return placeable("furnace", Material.FURNACE, "Terracotta Furnace")
                .flag(FlagHelper.flagFurnaceTier1, FlagHelper.flagFurnace)
                .build();
    }

    public static @NotNull ItemStack createFurnaceCopper() {
        return placeable("furnace_copper", Material.FURNACE, "Copper Plated Furnace")
                .flag(FlagHelper.flagFurnaceTier2, FlagHelper.flagFurnace)
                .build();
    }

    public static @NotNull ItemStack createWroughtIronBlastFurnace() {
        return placeable("wrought_iron_blast_furnace", Material.BLAST_FURNACE, "Wrought Iron Blast Furnace")
                .flag(FlagHelper.flagFurnaceTier3, FlagHelper.flagFurnace)
                .build();
    }

    public static @NotNull ItemStack createCopperOven() {
        return placeable("copper_oven", Material.FURNACE, "Padded Copper Oven")
                .flag(FlagHelper.flagFurnaceTier3Alt, FlagHelper.flagFurnace)
                .build();
    }

    public static @NotNull ItemStack createBlastOven() {
        return placeable("blast_oven", Material.BLAST_FURNACE, "Blast Oven")
                .flag(FlagHelper.flagFurnaceTier4, FlagHelper.flagFurnace)
                .build();
    }

    public static @NotNull ItemStack createForge() {
        return placeable("forge", Material.SMITHING_TABLE, "Forge")
                .flag(FlagHelper.flagForge)
                .build();
    }

    public static @NotNull ItemStack createIronForge() {
        return placeable("iron_forge", Material.SMITHING_TABLE, "Iron Forge")
                .flag(FlagHelper.flagForge, FlagHelper.flagIronForge)
                .build();
    }

    // without the pack it is dyed leather leggings in a brown nobody mixes by accident
    private static final Color POUCH_COLOR = Color.fromRGB(0x9A5B27);

    public static @NotNull ItemStack createLeatherPouch() {
        var builder = PackConfig.enabled()
                ? ItemBuilder.of(Material.PITCHER_POD).wearable(EquipmentSlot.LEGS).equippableAsset("pouch").flag(FlagHelper.flagNoPlace)
                : ItemBuilder.of(Material.LEATHER_LEGGINGS).plainWearable().dyedColor(POUCH_COLOR).hideDye();
        return builder
                .id("leather_pouch")
                .name("Leather Pouch")
                .maxStack(1)
                .lore(Component.empty(),
                        Component.text("When on Legs:").color(NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false),
                        Component.text("Sneak and press the offhand key").color(NamedTextColor.WHITE).decoration(TextDecoration.ITALIC, false),
                        Component.text("with both hands empty to open").color(NamedTextColor.WHITE).decoration(TextDecoration.ITALIC, false))
                .flag(FlagHelper.flagNoCraft)
                .build();
    }

    public static @NotNull ItemStack createLogPile() {
        return ItemBuilder.of(Material.STRIPPED_BAMBOO_BLOCK)
                .id("log_pile")
                .name("Log Pile")
                .lore(Component.text("Fill it with logs, seal it on all sides by blocks that do not burn,").color(NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false),
                        Component.text("set it on fire and cover it within 5 seconds to stop it burning away").color(NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false),
                        Component.text("Any piles that touch can burn together, up to a 3x3x3,").color(NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false),
                        Component.text("any bigger and the fuel burns up the entire pile").color(NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false)
                )
                .flag(FlagHelper.flagNoCraft)
                .build();
    }

    public static @NotNull ItemStack createHelve() {
        return placeable("helve", Material.GRINDSTONE, "Helve Hammer")
                .flag(FlagHelper.flagHelve)
                .build();
    }

    public static @NotNull ItemStack createWroughtIronTup() {
        return component("wrought_iron_tup", Material.HEAVY_CORE, "Wrought Iron Tup")
                .maxStack(1).durability(150)
                .flag(FlagHelper.flagTup, FlagHelper.flagTupIron, FlagHelper.flagNoBurn, FlagHelper.flagCraftOnlyPlugin)
                .build();
    }

    public static @NotNull ItemStack createSteelTup() {
        return component("steel_tup", Material.HEAVY_CORE, "Steel Tup")
                .maxStack(1).durability(300)
                .flag(FlagHelper.flagTup, FlagHelper.flagTupSteel, FlagHelper.flagNoBurn, FlagHelper.flagCraftOnlyPlugin)
                .build();
    }

    public static @NotNull ItemStack createFlour() {
        return component("flour", Material.SUGAR, "Flour")
                .flag(FlagHelper.flagCraftOnlyPlugin, FlagHelper.flagNoPotion).build();
    }

    public static @NotNull ItemStack createDough() {
        return component("dough", Material.CLAY_BALL, "Dough")
                .flag(FlagHelper.flagCraftOnlyPlugin, FlagHelper.flagSmeltOnlyPlugin).build();
    }

    public static @NotNull ItemStack createQuernStone() {
        return component("quern_stone", Material.GRINDSTONE, "Quern Stone")
                .build();
    }

    public static @NotNull ItemStack createQuern() {
        return placeable("quern", Material.SMOOTH_STONE_SLAB, "Quern")
                .flag(FlagHelper.flagQuern)
                .build();
    }

    public static @NotNull ItemStack createIronQuern() {
        return placeable("iron_quern", Material.SMOOTH_STONE_SLAB, "Iron Mill")
                .flag(FlagHelper.flagQuern, FlagHelper.flagIronQuern)
                .build();
    }

    private static ItemStack pick(Tier t) {
        return ItemBuilder.of(t.material("PICKAXE"))
                .id(t.id() + "_pick")
                .durability(t.durability())
                .name(t.name() + " Pickaxe")
                .mines(t.pickBlocks().get(), t.mining(), TriState.TRUE)
                .melee(t.pick().damage(), t.pick().speedModifier())
                .flag(t.pickFlag())
                .build();
    }

    private static ItemStack axe(Tier t) {
        var builder = ItemBuilder.of(t.material("AXE"))
                .id(t.id() + "_axe")
                .durability(t.durability())
                .name(t.name() + " Axe")
                .mines(Tag.MINEABLE_AXE, t.mining(), TriState.TRUE)
                .melee(t.axe().damage(), t.axe().speedModifier())
                .flag(t.axeFlags());
        if (!Arrays.asList(t.axeFlags()).contains(FlagHelper.flagAxe))
            builder.lore(Component.text("Break logs while sneaking to use Tree Felling Mode").color(NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        return builder.build();
    }

    private static ItemStack shovel(Tier t) {
        return ItemBuilder.of(t.material("SHOVEL"))
                .id(t.id() + "_shovel")
                .durability(t.durability())
                .name(t.name() + " Shovel")
                .mines(Tag.MINEABLE_SHOVEL, t.mining(), TriState.TRUE)
                .melee(t.shovel().damage(), t.shovel().speedModifier())
                .build();
    }

    private static ItemStack hammer(Tier t) {
        return ItemBuilder.of(t.material("AXE"))
                .id(t.id() + "_hammer")
                .noTool()
                .durability(t.durability())
                .name(t.name() + " Hammer")
                .melee(t.hammer().damage(), t.hammer().speedModifier())
                .flag(FlagHelper.flagHammer, t.hammerFlag())
                .build();
    }

    private static ItemStack sword(Tier t) {
        return ItemBuilder.of(t.material("SWORD"))
                .id(t.id() + "_sword")
                .durability(t.durability())
                .name(t.name() + " Sword")
                .melee(t.sword().damage(), t.sword().speedModifier())
                .build();
    }

    private static ItemStack prospector(String id, Material base, String name, int durability, ProspectTier tier,
                                        double damage, double speedModifier) {
        return ItemBuilder.of(base)
                .id(id)
                .durability(durability)
                .name(name)
                .noTool()
                .lore(Component.text("Prospecting Cooldown - " + tier.cooldownText()).decoration(TextDecoration.ITALIC, false).color(NamedTextColor.GRAY),
                        Component.text("Prospecting Range - " + tier.radius).decoration(TextDecoration.ITALIC, false).color(NamedTextColor.GRAY))
                .melee(damage, speedModifier)
                .useCooldown(tier.cooldownTicks / 20f, FlagHelper.flagProspect)
                .flag(FlagHelper.flagProspect)
                .intFlag(FlagHelper.flagProspectTier, tier.level)
                .build();
    }

    private static ItemStack steelArmor(String id, Material base, String name, String piece, EquipmentSlotGroup slot, double armor) {
        return ItemBuilder.of(base)
                .id(id)
                .durability(450)
                .name(name)
                .dyedColor(Color.fromRGB(0xFFFFFE))
                .armor(piece, slot, armor, 1)
                .equippableAsset("steel")
                .hideDye()
                .build();
    }

    private static ItemBuilder component(String id, Material material, String name) {
        return ItemBuilder.of(material).id(id).name(name).flag(FlagHelper.flagNoPlace);
    }

    private static ItemBuilder placeable(String id, Material material, String name) {
        return ItemBuilder.of(material).id(id).name(name).customName(name);
    }

    @SafeVarargs
    private static List<BlockType> pickaxeBlocks(Collection<Material>... excluded) {
        var all = new HashSet<>(Tag.MINEABLE_PICKAXE.getValues());
        for (Collection<Material> group : excluded) all.removeAll(group);

        var blocks = new ArrayList<BlockType>();
        all.forEach(material -> blocks.add(Registry.BLOCK.get(material.getKey())));
        return blocks;
    }

    // no iron on purpose, the forged pick unlocks it
    private static List<BlockType> stoneBreakable() {
        Set<Material> ironBlocks = Set.of(Material.IRON_ORE, Material.DEEPSLATE_IRON_ORE, Material.RAW_IRON_BLOCK, Material.IRON_BLOCK);
        return pickaxeBlocks(Tag.NEEDS_IRON_TOOL.getValues(), Tag.NEEDS_DIAMOND_TOOL.getValues(), ironBlocks);
    }

    private static List<BlockType> forgedBreakable() {
        return pickaxeBlocks(Tag.NEEDS_IRON_TOOL.getValues(), Tag.NEEDS_DIAMOND_TOOL.getValues());
    }

    private static List<BlockType> ironBreakable() {
        return pickaxeBlocks(Tag.NEEDS_DIAMOND_TOOL.getValues());
    }

    private static List<BlockType> anyPickaxeBlock() {
        return pickaxeBlocks(Set.of());
    }
}
