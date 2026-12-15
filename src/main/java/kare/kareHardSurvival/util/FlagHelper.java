package kare.kareHardSurvival.util;

import com.jeff_media.customblockdata.CustomBlockData;
import kare.kareHardSurvival.KareHardSurvival;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

import java.util.UUID;

public class FlagHelper {
    private static final Plugin plugin = KareHardSurvival.get();

    public static final NamespacedKey flagSticks = new NamespacedKey(plugin, "stick_cutter");
    public static final NamespacedKey flagFlint = new NamespacedKey(plugin, "flint_extractor");
    public static final NamespacedKey flagAxe = new NamespacedKey(plugin, "log_breaker");
    public static final NamespacedKey flagGrass = new NamespacedKey(plugin, "grass_cutter");
    public static final NamespacedKey flagCarvingTool = new NamespacedKey(plugin, "carving_tool");

    public static final NamespacedKey flagRequiresCarving = new NamespacedKey(plugin, "requires_carving");
    public static final NamespacedKey flagNoPlace = new NamespacedKey(plugin, "no_place");
    public static final NamespacedKey flagNoBurn = new NamespacedKey(plugin, "no_burn");
    public static final NamespacedKey flagNoCraft = new NamespacedKey(plugin, "no_craft");
    public static final NamespacedKey flagNoPotion = new NamespacedKey(plugin, "no_potion");
    public static final NamespacedKey flagNoCompost = new NamespacedKey(plugin, "no_compost");
    public static final NamespacedKey flagCraftOnlyPlugin = new NamespacedKey(plugin, "only_plugin");
    public static final NamespacedKey flagNoSmelt = new NamespacedKey(plugin, "no_smelt");
    public static final NamespacedKey flagSmeltOnlyPlugin = new NamespacedKey(plugin, "smelt_only_plugin");
    public static final NamespacedKey flagPlaceholder = new NamespacedKey(plugin, "placeholder");

    public static final NamespacedKey flagPickTier1 = new NamespacedKey(plugin, "pick_tier_1");
    public static final NamespacedKey flagPickTier2 = new NamespacedKey(plugin, "pick_tier_2");
    public static final NamespacedKey flagPickTier3 = new NamespacedKey(plugin, "pick_tier_3");
    public static final NamespacedKey flagPickTier4 = new NamespacedKey(plugin, "pick_tier_4");
    public static final NamespacedKey flagPickTier5 = new NamespacedKey(plugin, "pick_tier_5");

    public static final NamespacedKey flagForge = new NamespacedKey(plugin, "forge");
    public static final NamespacedKey flagIronForge = new NamespacedKey(plugin, "iron_forge");

    public static final NamespacedKey flagJoinTipCount = new NamespacedKey(plugin, "join_tip_count");
    public static final NamespacedKey flagJoinTipOff = new NamespacedKey(plugin, "join_tip_off");
    public static final NamespacedKey flagForgeFocus = new NamespacedKey(plugin, "forge_focus");

    public static final NamespacedKey flagHelve = new NamespacedKey(plugin, "helve");
    public static final NamespacedKey flagTup = new NamespacedKey(plugin, "tup");
    public static final NamespacedKey flagTupIron = new NamespacedKey(plugin, "tup_iron");
    public static final NamespacedKey flagTupSteel = new NamespacedKey(plugin, "tup_steel");
    public static final NamespacedKey flagHelveHead = new NamespacedKey(plugin, "helve_head");
    public static final NamespacedKey flagHelveBase = new NamespacedKey(plugin, "helve_base");
    public static final NamespacedKey flagHelvePartner = new NamespacedKey(plugin, "helve_partner");
    public static final NamespacedKey flagHelvePower = new NamespacedKey(plugin, "helve_power");
    public static final NamespacedKey flagHelveProgress = new NamespacedKey(plugin, "helve_progress");
    public static final NamespacedKey flagHelveRecipe = new NamespacedKey(plugin, "helve_recipe");
    public static final NamespacedKey flagHelveTup = new NamespacedKey(plugin, "helve_tup");
    public static final NamespacedKey flagHelveInput = new NamespacedKey(plugin, "helve_input");
    public static final NamespacedKey flagHelveOutput = new NamespacedKey(plugin, "helve_output");
    public static final NamespacedKey flagLogPile = new NamespacedKey(plugin, "log_pile");
    public static final NamespacedKey flagCharcoalBlock = new NamespacedKey(plugin, "charcoal_block");
    public static final NamespacedKey flagQuern = new NamespacedKey(plugin, "quern");
    public static final NamespacedKey flagIronQuern = new NamespacedKey(plugin, "iron_quern");
    public static final NamespacedKey flagQuernPowered = new NamespacedKey(plugin, "quern_powered");

    public static final NamespacedKey flagFurnace = new NamespacedKey(plugin, "furnace");
    public static final NamespacedKey flagFurnaceTier1 = new NamespacedKey(plugin, "furnace_tier_1");
    public static final NamespacedKey flagFurnaceTier2 = new NamespacedKey(plugin, "furnace_tier_2");
    public static final NamespacedKey flagFurnaceTier3 = new NamespacedKey(plugin, "furnace_tier_3");
    public static final NamespacedKey flagFurnaceTier3Alt = new NamespacedKey(plugin, "furnace_tier_3_alt");
    public static final NamespacedKey flagFurnaceTier4 = new NamespacedKey(plugin, "furnace_tier_4");

    public static final NamespacedKey flagHammer = new NamespacedKey(plugin, "hammer");
    public static final NamespacedKey flagHammerTier1 = new NamespacedKey(plugin, "hammer_tier_1");
    public static final NamespacedKey flagHammerTier2 = new NamespacedKey(plugin, "hammer_tier_2");
    public static final NamespacedKey flagHammerTier3 = new NamespacedKey(plugin, "hammer_tier_3");
    public static final NamespacedKey flagHammerTier4 = new NamespacedKey(plugin, "hammer_tier_4");

    public static final NamespacedKey flagRequiresFurnaceTier2 = new NamespacedKey(plugin, "needs_furnace_2");
    public static final NamespacedKey flagRequiresFurnaceTier4 = new NamespacedKey(plugin, "needs_furnace_4");

    public static final NamespacedKey flagProspect = new NamespacedKey(plugin, "prospect");
    public static final NamespacedKey flagProspectTier = new NamespacedKey(plugin, "prospect_tier");

    public static final NamespacedKey flagIFUUID = new NamespacedKey(plugin, "if-uuid");
    public static final NamespacedKey flagModelDisplayUUID = new NamespacedKey(plugin, "display-uuid");
    public static final NamespacedKey flagItemId = new NamespacedKey(plugin, "item_id");
    public static final NamespacedKey flagFurnaceModel = new NamespacedKey(plugin, "furnace_model");
    public static final NamespacedKey flagQuernModel = new NamespacedKey(plugin, "quern_model");
    public static final NamespacedKey flagQuernHitbox = new NamespacedKey(plugin, "quern_hitbox");

    public static void setItemId(ItemStack item, String id) {
        item.editPersistentDataContainer(pdc -> pdc.set(flagItemId, PersistentDataType.STRING, id));
    }

    public static String getItemId(ItemStack item) {
        return item.getPersistentDataContainer().get(flagItemId, PersistentDataType.STRING);
    }

    public static boolean hasFlag(ItemStack item, NamespacedKey key) {
        return item.getPersistentDataContainer().has(key);
    }

    public static void setFlag(ItemStack item, NamespacedKey key, Boolean value) {
        item.editPersistentDataContainer(pdc -> pdc.set(key, PersistentDataType.BOOLEAN, value));
    }

    public static boolean hasIntValue(ItemStack item, NamespacedKey key) {
        return item.getPersistentDataContainer().has(key) || item.getPersistentDataContainer().get(key, PersistentDataType.INTEGER) != null;
    }

    public static int getIntValue(ItemStack item, NamespacedKey key) {
        return item.getPersistentDataContainer().getOrDefault(key, PersistentDataType.INTEGER, 0);
    }

    public static void setIntValue(ItemStack item, NamespacedKey key, int value) {
        item.editPersistentDataContainer(pdc -> pdc.set(key, PersistentDataType.INTEGER, value));
    }

    public static boolean hasFlag(CustomBlockData data, NamespacedKey key) {
        return data.has(key);
    }

    public static void setFlag(CustomBlockData bd, NamespacedKey key, Boolean value) {
        bd.set(key, PersistentDataType.BOOLEAN, value);
    }

    public static void removeFlag(CustomBlockData bd, NamespacedKey key) {
        bd.remove(key);
    }

    public static void removeFlag(ItemStack item, NamespacedKey key) {
        item.editPersistentDataContainer(pdc -> pdc.remove(key));
    }

    public static boolean hasByteValue(CustomBlockData bd, NamespacedKey key) {
        return bd.has(key)
                || bd.get(key, PersistentDataType.BYTE) != null;
    }

    public static byte getByteValue(CustomBlockData bd, NamespacedKey key) {
        return bd.getOrDefault(key, PersistentDataType.BYTE, (byte) 0);
    }

    public static void setByteValue(CustomBlockData bd, NamespacedKey key, int value) {
        bd.set(key, PersistentDataType.BYTE, (byte) value);
    }

    public static boolean hasIntValue(CustomBlockData bd, NamespacedKey key) {
        return bd.has(key) || bd.get(key, PersistentDataType.INTEGER) != null;
    }

    public static int getIntValue(CustomBlockData bd, NamespacedKey key) {
        return bd.getOrDefault(key, PersistentDataType.INTEGER, 0);
    }

    public static void setIntValue(CustomBlockData bd, NamespacedKey key, int value) {
        bd.set(key, PersistentDataType.INTEGER, value);
    }

    public static boolean hasUUIDValue(CustomBlockData bd, NamespacedKey key) {
        return bd.has(key) || bd.get(key, PersistentDataType.STRING) != null;
    }

    public static UUID getUUIDValue(CustomBlockData bd, NamespacedKey key) {
        return UUID.fromString(bd.getOrDefault(key, PersistentDataType.STRING, "00000000-0000-0000-0000-000000000000"));
    }

    public static void setUUIDValue(CustomBlockData bd, NamespacedKey key, UUID value) {
        bd.set(key, PersistentDataType.STRING, value.toString());
    }

}
