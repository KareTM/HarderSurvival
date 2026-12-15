package kare.kareHardSurvival.advancement;

import com.fren_gor.ultimateAdvancementAPI.AdvancementTab;
import com.fren_gor.ultimateAdvancementAPI.UltimateAdvancementAPI;
import com.fren_gor.ultimateAdvancementAPI.advancement.Advancement;
import com.fren_gor.ultimateAdvancementAPI.advancement.BaseAdvancement;
import com.fren_gor.ultimateAdvancementAPI.advancement.RootAdvancement;
import com.fren_gor.ultimateAdvancementAPI.advancement.display.AdvancementDisplay;
import com.fren_gor.ultimateAdvancementAPI.advancement.display.AdvancementFrameType;
import com.fren_gor.ultimateAdvancementAPI.advancement.multiParents.MultiParentsAdvancement;
import com.google.common.base.Preconditions;
import kare.kareHardSurvival.item.ItemManager;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

import static com.fren_gor.ultimateAdvancementAPI.advancement.display.AdvancementFrameType.GOAL;
import static com.fren_gor.ultimateAdvancementAPI.advancement.display.AdvancementFrameType.TASK;

import java.util.ArrayList;
import java.util.List;

public class AdvancementManager {
    public static RootAdvancement Root;
    public static BaseAdvancement NoLog;
    public static BaseAdvancement Handaxe;
    public static BaseAdvancement Flint;
    public static BaseAdvancement Sticks;
    public static MultiParentsAdvancement Knife;
    public static MultiParentsAdvancement Axe;
    public static BaseAdvancement Grass;
    public static BaseAdvancement Twine;
    public static BaseAdvancement Bundle;
    public static BaseAdvancement Pouch;
    public static BaseAdvancement Log;
    public static BaseAdvancement Crafting;
    public static MultiParentsAdvancement Carving;
    public static MultiParentsAdvancement Pick;
    public static BaseAdvancement Campfire;
    public static BaseAdvancement Terracotta;
    public static BaseAdvancement Furnace;
    public static BaseAdvancement Quern;
    public static BaseAdvancement CrushedCopper;
    public static BaseAdvancement Dough;
    public static BaseAdvancement CopperDust;
    public static MultiParentsAdvancement CrushedIron;
    public static BaseAdvancement IronDust;
    public static BaseAdvancement PureIron;
    public static MultiParentsAdvancement IronMill;
    public static BaseAdvancement Prospecting;
    public static BaseAdvancement ProspectEnchants;
    public static MultiParentsAdvancement Copper;
    public static BaseAdvancement Stonecutter;
    public static BaseAdvancement CopperPick;
    public static BaseAdvancement CopperFurnace;
    public static BaseAdvancement BulkCopper;
    public static BaseAdvancement HeatedCopper;
    public static BaseAdvancement HammerTime;
    public static MultiParentsAdvancement Forge;
    public static BaseAdvancement ForgedPickaxe;
    public static BaseAdvancement SuitedUp;
    public static BaseAdvancement ForgedHammer;
    public static BaseAdvancement HammerEnchants;
    public static BaseAdvancement CastIron;
    public static BaseAdvancement IronBurden;
    public static BaseAdvancement Charcoal;
    public static BaseAdvancement IronBloom;
    public static BaseAdvancement WroughtIron;
    public static BaseAdvancement IronHammer;
    public static BaseAdvancement IronForge;
    public static BaseAdvancement IronPick;
    public static BaseAdvancement IronArmor;
    public static BaseAdvancement Helve;
    public static BaseAdvancement BlastFurnace;
    public static BaseAdvancement Coke;
    public static BaseAdvancement RichBloom;
    public static BaseAdvancement Nether;
    public static BaseAdvancement Padding;
    public static BaseAdvancement CopperFurnaceUpgrade;
    public static MultiParentsAdvancement Oven;
    public static BaseAdvancement SteelCharge;
    public static BaseAdvancement CarbonBurden;
    public static BaseAdvancement PigIron;
    public static MultiParentsAdvancement SteelBillet;
    public static MultiParentsAdvancement SteelIngot;
    public static BaseAdvancement SteelHammer;
    public static BaseAdvancement SteelPick;
    public static BaseAdvancement SteelArmor;

    // shift so nothing is negative
    private static final float ORIGIN_X = 2;
    private static final float ORIGIN_Y = 3;

    Plugin plugin;
    UltimateAdvancementAPI api;
    static AdvancementTab tab;

    private final List<BaseAdvancement> registered = new ArrayList<>();

    public AdvancementManager(Plugin plugin) {
        this.plugin = plugin;
        api = UltimateAdvancementAPI.getInstance(plugin);
        tab = api.createAdvancementTab(plugin.namespace());
    }

    // parents first
    public void registerAll() {
        Root = new RootAdvancement(tab, "kare_hard_survival", new AdvancementDisplay(Material.BEEF, "Kare's Harder Survival", AdvancementFrameType.TASK,
                false, false, gridX(-2), gridY(0),
                "Square frames are steps you will need to follow, rounded frames are optional goals that make progress easier"), "textures/block/red_terracotta.png", 1);

        NoLog = adv("no_log", -1, 0, Material.OAK_LOG, TASK, "That Hurts?",
                "Just try punching a tree").always().after(Root);
        Handaxe = adv("handaxe", 0, 0, ItemManager.createHandaxe(), TASK, "The Handaxe",
                "Breaking stone with your hand somehow is fine").after(NoLog);
        Flint = adv("flint", 1, 1, Material.FLINT, TASK, "Acquire Flintware",
                "The Handaxe can chip Flint from Stone").after(Handaxe);
        Sticks = adv("sticks", 1, -1, Material.STICK, TASK, "A Sticky Situation",
                "Chopping Leaves for Sticks with the new fancy tool").after(Handaxe);
        Knife = adv("knife", 2, 1, ItemManager.createFlintKnife(false), TASK, "London Moment",
                "Craft a Flint Knife").always().afterAll(Flint, Sticks);
        Axe = adv("axe", 2, -1, ItemManager.createFlintAxe(false), TASK, "Back to Wood",
                "Craft a Flint Axe").always().afterAll(Flint, Sticks);
        Grass = adv("grass", 3, 1, Material.SHORT_GRASS, TASK, "Grass is Greener",
                "Cut Grass with your Knife").after(Knife);
        Twine = adv("twine", 5, 1, ItemManager.createTwine(), TASK, "Plant Fiber",
                "Craft grass into twine").after(Grass);
        Bundle = adv("bundle", 6, 2, Material.BUNDLE, GOAL, "Tied Together",
                "Craft a Bundle, Twine can be used in place of String").after(Twine);
        Pouch = adv("pouch", 7, 2, ItemManager.createLeatherPouch(), GOAL, "Deep Pockets",
                "Craft a Leather Pouch from three Bundles, an extra place to store items",
                "which has to be worn in the legs slot, but be careful, someone sneaking up may pickpocket one item from it")
                .after(Bundle);
        Log = adv("log", 3, -1, Material.STRIPPED_OAK_LOG, TASK, "That Took Forever",
                "Chop down a tree").after(Axe);
        Crafting = adv("crafting", 4, -1, ItemManager.createCraftingTable(), TASK, "What does Unfinished Mean?",
                "Craft a crafting table").after(Log);
        Carving = adv("carving", 5, 0, Material.CRAFTING_TABLE, TASK, "A Whole New World",
                "Finish carving (breaking) a Crafting Table using your Knife").progress(3).afterAll(Crafting, Knife);
        Pick = adv("pick", 6, 1, ItemManager.createFlintPick(), TASK, "So We Back in the Mine",
                "Craft a Flint Pickaxe to swing from side to side").afterAll(Carving, Twine);
        Campfire = adv("campfire", 6, -1, Material.CAMPFIRE, TASK, "This Campfire is Lit",
                "Light a Campfire by breaking it with Flint").after(Carving);
        Terracotta = adv("terracotta", 7, -1, Material.TERRACOTTA, TASK, "Hardened Clay",
                "Use the Campfire to smelt Clay").progress(2).after(Campfire);
        Furnace = adv("furnace", 8, -1, ItemManager.createFurnace(), TASK, "Smelter? I Barely Even Know Her",
                "Craft a Terracotta Furnace, which uses Coal, Charcoal or Logs as Fuel").after(Terracotta);
        Quern = adv("quern", 9, -2, ItemManager.createQuern(), GOAL, "A Mill Stone",
                "Craft a Quern which allows for further raw ore processing").after(Furnace);
        CrushedCopper = adv("crushed_copper", 10, -2, ItemManager.createCrushedCopper(), GOAL, "Milling Around",
                "Insert Raw Copper Ore into the Quern, then right click while sneaking to start milling it into " +
                        "Crushed Copper, which smelts 25% faster than the raw ore").after(Quern);
        Dough = adv("dough", 10, -3, ItemManager.createDough(), GOAL, "Rolling in Dough",
                "Mill Wheat into Flour in the Quern, then combine two Flour with a Water Bottle or a Water Bucket to make Dough, " +
                        "smelt in a furnace or on campfire for Bread")
                .progress(2).after(Quern);
        CopperDust = adv("copper_dust", 11, -2, ItemManager.createCopperDust(), GOAL, "A Light Dusting",
                "Milling Crushed Copper allows further refinement into Copper Dust, which smelts 40% faster than raw ore")
                .after(CrushedCopper);
        Copper = adv("copper", 9, 0, Material.COPPER_NUGGET, TASK, "Terrible Rates",
                "Smelt Raw Copper in your shiny new Terracotta Furnace").afterAll(Furnace, Pick);
        Stonecutter = adv("stonecutter", 10, 2, Material.STONECUTTER, GOAL, "Stonecutter? More Like Planksplitter",
                "Craft a Stonecutter, which will help you split planks more efficiently as well as get sticks from them").after(Copper);
        CopperPick = adv("copper_pick", 10, -1, Material.COPPER_PICKAXE, TASK, "Get an Upgrade",
                "Make a Crafted Copper Pickaxe, which will extract more Raw Copper from Copper Ore").after(Copper);
        CopperFurnace = adv("copper_furnace", 10, 1, ItemManager.createFurnaceCopper(), TASK, "A Copper Plated This Furnace?",
                "The Copper Plated Furnace is both faster and more fuel efficient than a Terracotta Furnace, "
                        + "at the cost of not being able to use Logs as Fuel").after(Copper);
        HammerTime = adv("hammer", 10, 0, ItemManager.createCopperHammer(), TASK, "It's Hammer Time",
                "Make a Crafted Copper Hammer, for all your hammering needs").after(Copper);
        HeatedCopper = adv("heated_copper", 11, 1, ItemManager.createHeatedCopper(), TASK, "Things are Heating Up",
                "Heat up some Copper in your new Copper Plated Furnace").after(CopperFurnace);
        BulkCopper = adv("bulk_copper", 11, 2, ItemStack.of(Material.COPPER_INGOT), GOAL, "Bulk Copper Smelting",
                "Smelt Copper in bulk, by using a Raw Copper Block, 9x the output, 6x the time").after(CopperFurnace);
        Forge = adv("forge", 12, 0, ItemManager.createForge(), TASK, "The Tool Maker",
                "Craft a Forge, where you will spend a lot of time clicking").afterAll(HeatedCopper, HammerTime);
        ForgedPickaxe = adv("forged_pickaxe", 13, 0, ItemManager.createForgedCopperPick(), TASK, "Get a Second Upgrade",
                "Forge a new, and better pickaxe, unlocking iron mining").after(Forge);
        SuitedUp = adv("suited_up", 13, -1, Material.COPPER_CHESTPLATE, GOAL, "Suit Up",
                "Forge an armor piece out of Copper").after(Forge);
        ForgedHammer = adv("forged_hammer", 13, 1, ItemManager.createForgedCopperHammer(), GOAL, "Bang On",
                "Upgrade your hammer, if ye so desire").after(Forge);
        Prospecting = adv("prospecting", 13, 2, ItemManager.createForgedCopperProspectorPick(), GOAL, "X Marks the Spot",
                "Forge a Prospector Pickaxe, when you right click a block, you probe the ground around it for ores and geodes, " +
                        "with somewhat imprecise hints, which improve with prospecting tool tier").after(Forge);
        HammerEnchants = adv("hammer_enchants", 14, 1, Material.ENCHANTED_BOOK, GOAL, "Penny Wise",
                "Hold an enchanted Hammer. What each enchantment does at the Forge:",
                "Efficiency: fewer actions per recipe, up to 20%",
                "Unbreaking: the Hammer wears out less per hit",
                "Economic: a chance to keep one ingot, 25%, 50% or 100% at level I, II or III")
                .after(ForgedHammer);
        ProspectEnchants = adv("prospect_enchants", 14, 2, Material.ENCHANTED_BOOK, GOAL, "Second Sight",
                "Hold an enchanted Prospector Pickaxe. What each enchantment does to a scan:",
                "Efficiency: shorter cooldown, up to 25%",
                "Fortune: lists 4 to 6 deposits instead of 3",
                "Silk Touch: finer scan on Copper and Iron picks, Steel also checks every block within 8 of you",
                "Far Sight: 4 more range, cannot be combined with Fortune or Silk Touch",
                "Unbreaking: scans wear the pick out less")
                .after(Prospecting);
        IronBurden = adv("iron_burden", 14, 0, ItemManager.createIronBurden(), TASK, "A Heavy Burden",
                "Craft an Iron Burden, using Charcoal and a Raw Iron Block").after(ForgedPickaxe);
        CastIron = adv("cast_iron", 14, -1, ItemManager.createCastIron(), GOAL, "Casted",
                "You may get cheaper Cast Iron, by smelting Dense Raw Iron, which is useless for tools and armor but useful for buckets and " +
                        "other stuff you don't want to use wrought iron for").after(ForgedPickaxe);
        Charcoal = adv("charcoal", 15, -1, Material.CHARCOAL, GOAL, "Controlled Burn",
                "Turn a Log Pile into charcoal and mine the blocks it leaves behind",
                "A full pile takes three minutes, and up to fifteen for the biggest stacks, ",
                "but not all logs will turn into charcoal")
                .vanilla().after(CastIron);
        CrushedIron = adv("crushed_iron", 14, -2, ItemManager.createCrushedIron(), GOAL, "Grind Your Gears",
                "Mill Raw Iron in the Quern into Crushed Iron, or mill Dense Raw Iron into an Iron Pellet, " +
                        "which smelts into Cast Iron twice as fast").afterAll(CopperDust, ForgedPickaxe);
        IronDust = adv("iron_dust", 15, -2, ItemManager.createIronDust(), GOAL, "Dust to Dust",
                "Mill three Crushed Iron into Iron Dust, the start of a purer way to refine Iron").after(CrushedIron);
        PureIron = adv("pure_iron", 16, -2, ItemManager.createPureIronBloom(), GOAL, "Twice as Nice",
                "Mill Charcoal into Charcoal Dust, mix with Iron Dust into a Pure Iron Burden which smelts faster than a plain Burden " +
                        "and results into a Pure Iron Bloom that forges into two Wrought Iron Ingots").after(IronDust);
        IronBloom = adv("iron_bloom", 15, 0, ItemManager.createIronBloom(), TASK, "Blooming Metal",
                "Smelt an Iron Burden into an Iron Bloom, it may take a while, so stock some Fuel").after(IronBurden);
        WroughtIron = adv("wrought_iron", 16, 0, Material.IRON_INGOT, TASK, "Wrought About It",
                "Forge an Wrought Iron Ingot from an Iron Bloom").after(IronBloom);
        IronMill = adv("iron_mill", 17, -2, ItemManager.createIronQuern(), GOAL, "Iron Will",
                "Craft an Iron Mill, a plated Quern that mills three times as much per turn, runs quieter and can be started by a redstone pulse")
                .oneParentVisible().afterAll(PureIron, WroughtIron);
        IronHammer = adv("iron_hammer", 17, -1, ItemManager.createWroughtIronHammer(), GOAL, "Heavy Duty",
                "Forge an Wrought Iron Hammer, which will cut your forging times in half, or money back guarantee").after(WroughtIron);
        IronForge = adv("iron_forge", 18, -1, ItemManager.createIronForge(), TASK, "Forging Ahead",
                "Craft an Iron Forge, a sturdier Forge which is required to work Steel").after(IronHammer);
        IronPick = adv("iron_pick", 17, 0, Material.IRON_PICKAXE, TASK, "Iron Peak",
                "Forge an Wrought Iron Pickaxe, and watch your Raw Iron multiply").after(WroughtIron);
        IronArmor = adv("iron_armor", 17, 2, Material.IRON_CHESTPLATE, GOAL, "Armored Core",
                "Forge any piece of Iron Armor, truly wonderful protection").after(WroughtIron);
        Helve = adv("helve", 17, 3, ItemManager.createHelve(), GOAL, "Helve Yeah",
                "Craft a Helve Hammer and place it on a Forge, a redstone pulse swings it, working Blooms and Billets for you, but it requires a Tup to work")
                .after(WroughtIron);
        BlastFurnace = adv("blast_furnace", 17, 1, ItemManager.createWroughtIronBlastFurnace(), TASK, "Blast It",
                "Craft a Blast Furnace, the fastest furnace to date, cannot use Charcoal").after(WroughtIron);
        Coke = adv("coke", 18, 1, ItemManager.createCoalCoke(), TASK, "Cooked & Charred",
                "Smelt Coal (slow) or Charcoal (slower) into Coal Coke, which burns hotter, not necessarily longer").after(BlastFurnace);
        RichBloom = adv("rich_bloom", 19, 2, ItemManager.createRichBloom(), GOAL, "Become Rich",
                "With your new Coal Coke, craft a Heavy Burden, to smelt into Rich Bloom, netting you a bulk way of forging Wrought Iron").after(Coke);
        Nether = adv("nether", 18, 0, ItemStack.of(Material.OBSIDIAN), TASK, "Down Below",
                "Venture down, into the depths, the Nether awaits").after(IronPick);
        Padding = adv("padding", 19, 0, ItemManager.createPadding(), TASK, "They Put Me in a Padded Room",
                "Mine out (or smelt and craft) some Nether Bricks, to create Oven Padding for your new furnaces, you will need several of those").after(Nether);
        CopperFurnaceUpgrade = adv("copper_upgrade", 20, -1, ItemManager.createCopperOven(), GOAL, "Blast from the Past",
                "Craft a Padded Copper Oven, using your Copper Plated Furnaces and this new nifty Padding, which will massively speed up the furnace, " +
                        "at the cost of losing the ability to use Charcoal as fuel").after(Padding);
        Oven = adv("oven", 20, 1, ItemManager.createBlastOven(), TASK, "Not for Baking",
                "Craft a Blast Oven, faster, but requires improving your fuel to Coal Coke, Blaze Rods or Lava").afterAll(Padding, Coke);
        SteelCharge = adv("steel_charge", 21, 1, ItemManager.createSteelCharge(), TASK, "Charge Ahead",
                "Craft a Steel Charge, a way to turn your Wrought Iron Ingots into Steel").after(Oven);
        CarbonBurden = adv("carbon_burden", 21, 0, ItemManager.createHighCarbonBurden(), TASK, "Burdensome",
                "Craft a High Carbon Burden, which prepares Iron Burdens for Steel processing, may be more expensive but bypasses forging Wrought Iron").after(Oven);
        PigIron = adv("pig_iron", 22, 0, ItemManager.createPigIronMass(), TASK, "Oink?",
                "After smelting the Burden, a Pig Iron Mass is created, an intermediary step in your Steel making process").after(CarbonBurden);
        SteelBillet = adv("steel_billet", 23, 1, ItemManager.createSteelBillet(), TASK, "Still a Little Raw",
                "Obtain the Steel Billet, smelting from either Steel Charge or from Pig Iron Mass").oneParentVisible().afterAll(SteelCharge, PigIron);
        SteelIngot = adv("steel_ingot", 24, 1, ItemManager.createSteel(), TASK, "Proper Steel",
                "The final step in the Steel making chain, forge your Billet into Steel Ingots on an Iron Forge").oneParentVisible().afterAll(SteelBillet, IronForge);
        SteelArmor = adv("steel_armor", 25, -1, ItemManager.createSteelChestplate(), GOAL, "Protected",
                "Armor like you have not seen before").after(SteelIngot);
        SteelHammer = adv("steel_hammer", 25, 1, ItemManager.createSteelHammer(), TASK, "One Hit Wonder",
                "The best hammer your skills can craft, a whooping 75% reduction").after(SteelIngot);
        SteelPick = adv("steel_pick", 25, 0, ItemManager.createSteelPick(), TASK, "All Breaker",
                "This handy Pickaxe can break almost anything, it may be slightly slow but it's capable").after(SteelIngot);

        tab.registerAdvancements(Root, registered.toArray(new BaseAdvancement[0]));
    }

    public static AdvancementTab getTab() {
        return tab;
    }

    private Spec adv(String key, float x, float y, Material icon, AdvancementFrameType frame, String title, String... description) {
        return new Spec(key, new AdvancementDisplay(icon, title, frame, true, true, gridX(x), gridY(y), description));
    }

    private Spec adv(String key, float x, float y, ItemStack icon, AdvancementFrameType frame, String title, String... description) {
        return new Spec(key, new AdvancementDisplay(icon, title, frame, true, true, gridX(x), gridY(y), description));
    }

    private static float gridX(float x) {
        Preconditions.checkArgument(x + ORIGIN_X >= 0, "x " + x + " is left of the origin; increase ORIGIN_X and every position moves with it.");
        return x + ORIGIN_X;
    }

    private static float gridY(float y) {
        Preconditions.checkArgument(y + ORIGIN_Y >= 0, "y " + y + " is above the origin; increase ORIGIN_Y and every position moves with it.");
        return y + ORIGIN_Y;
    }

    private final class Spec {
        private final String key;
        private final AdvancementDisplay display;
        private int progression = 1;
        private boolean always;
        private boolean oneParentVisible;
        private boolean vanilla;

        private Spec(String key, AdvancementDisplay display) {
            this.key = key;
            this.display = display;
        }

        Spec progress(int steps) {
            progression = steps;
            return this;
        }

        Spec always() {
            always = true;
            return this;
        }

        // visible two steps ahead of what is granted
        Spec vanilla() {
            vanilla = true;
            return this;
        }

        Spec oneParentVisible() {
            oneParentVisible = true;
            return this;
        }

        BaseAdvancement after(Advancement parent) {
            BaseAdvancement advancement = always
                    ? new BaseAdvancement(key, display, parent, progression)
                    : vanilla
                    ? new VanillaVisibleBaseAdvancement(key, display, parent, progression)
                    : new ParentVisibleBaseAdvancement(key, display, parent, progression);
            registered.add(advancement);
            return advancement;
        }

        MultiParentsAdvancement afterAll(BaseAdvancement... parents) {
            MultiParentsAdvancement advancement = always
                    ? new MultiParentsAdvancement(key, display, progression, parents)
                    : oneParentVisible
                    ? new OneParentVisibleMultiParentAdvancement(key, display, progression, parents)
                    : new ParentVisibleMultiParentAdvancement(key, display, progression, parents);
            registered.add(advancement);
            return advancement;
        }
    }
}
