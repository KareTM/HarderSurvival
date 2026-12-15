package kare.kareHardSurvival.pack;

import com.jeff_media.customblockdata.CustomBlockData;
import kare.kareHardSurvival.util.FlagHelper;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Display;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Transformation;
import org.bukkit.util.Vector;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class ModelHelper {
    public static final String namespace = PackConfig.namespace();
    public static final NamespacedKey uncarvedTable = new NamespacedKey(namespace, "uncarved_table");
    public static final NamespacedKey forge = new NamespacedKey(namespace, "forge");
    public static final NamespacedKey ironForge = new NamespacedKey(namespace, "iron_forge");
    public static final NamespacedKey helveHead = new NamespacedKey(namespace, "helve_head");
    public static final NamespacedKey helveBase = new NamespacedKey(namespace, "helve_base");
    public static final NamespacedKey logPile = new NamespacedKey(namespace, "log_pile");
    public static final NamespacedKey terracottaFurnace = new NamespacedKey(namespace, "terracotta_furnace");
    public static final NamespacedKey terracottaFurnaceOn = new NamespacedKey(namespace, "terracotta_furnace_on");
    public static final NamespacedKey copperFurnace = new NamespacedKey(namespace, "copper_furnace");
    public static final NamespacedKey copperFurnaceOn = new NamespacedKey(namespace, "copper_furnace_on");
    public static final NamespacedKey copperOven = new NamespacedKey(namespace, "copper_oven");
    public static final NamespacedKey copperOvenOn = new NamespacedKey(namespace, "copper_oven_on");
    public static final NamespacedKey ironFurnace = new NamespacedKey(namespace, "iron_furnace");
    public static final NamespacedKey ironFurnaceOn = new NamespacedKey(namespace, "iron_furnace_on");
    public static final NamespacedKey blastOven = new NamespacedKey(namespace, "blast_oven");
    public static final NamespacedKey blastOvenOn = new NamespacedKey(namespace, "blast_oven_on");
    public static final NamespacedKey quern = new NamespacedKey(namespace, "quern");
    public static final NamespacedKey quernQuarter = new NamespacedKey(namespace, "quern_quarter_rotation");
    public static final NamespacedKey quernHalf = new NamespacedKey(namespace, "quern_half_rotation");
    public static final NamespacedKey quernThreeQuarter = new NamespacedKey(namespace, "quern_three_quarter_rotation");
    public static final NamespacedKey ironQuern = new NamespacedKey(namespace, "iron_quern");
    public static final NamespacedKey ironQuernQuarter = new NamespacedKey(namespace, "iron_quern_quarter_rotation");
    public static final NamespacedKey ironQuernHalf = new NamespacedKey(namespace, "iron_quern_half_rotation");
    public static final NamespacedKey ironQuernThreeQuarter = new NamespacedKey(namespace, "iron_quern_three_quarter_rotation");

    // opposite to where the player looks
    public static BlockFace towardsPlayer(Player player) {
        BlockFace[] looking = {BlockFace.SOUTH, BlockFace.WEST, BlockFace.NORTH, BlockFace.EAST};
        return looking[Math.floorMod(Math.round(player.getLocation().getYaw() / 90f), 4)].getOppositeFace();
    }

    public static Quaternionf rotationFrom(BlockFace face) {
        return new Vector3f(0, 0, 1).rotationTo(
                new Vector3f(face.getModX(), face.getModY(), face.getModZ()),
                new Quaternionf()
        );
    }

    public static ItemDisplay createDisplay(Block block, NamespacedKey model, Quaternionf leftRotation) {
        return createDisplay(block, model, leftRotation, new Vector(0, -0.25, 0), new Vector3f(0.5001f));
    }

    public static ItemDisplay createDisplay(Block block, NamespacedKey model, Quaternionf leftRotation, Vector pos, Vector3f scale) {
        var spawned = (ItemDisplay) block.getWorld().spawnEntity(block.getLocation().toCenterLocation().add(pos), EntityType.ITEM_DISPLAY);
        setModel(spawned, model);
        spawned.setTransformation(new Transformation(new Vector3f(), leftRotation, scale, new Quaternionf()));
        spawned.setBrightness(getBlockBrightness(block));
        return spawned;
    }

    // no pack = empty display, the quern still needs it for the hitbox
    public static void setModel(ItemDisplay display, NamespacedKey model) {
        if (!PackConfig.enabled()) {
            display.setItemStack(ItemStack.empty());
            return;
        }

        var item = ItemStack.of(Material.BARRIER);
        item.editMeta(meta -> meta.setItemModel(model));
        display.setItemStack(item);
    }

    public static void refreshLight(Block block, CustomBlockData cbd) {
        if (!FlagHelper.hasUUIDValue(cbd, FlagHelper.flagModelDisplayUUID)) return;

        if (Bukkit.getEntity(FlagHelper.getUUIDValue(cbd, FlagHelper.flagModelDisplayUUID)) instanceof ItemDisplay display) {
            display.setBrightness(getBlockBrightness(block));
        }
    }

    public static Display.Brightness getBlockBrightness(Block block) {
        return getBlockBrightness(block.getLocation(), true);
    }

    public static Display.Brightness getBlockBrightness(Location location) {
        return getBlockBrightness(location, true);
    }

    // light blocks lag a tick behind, skip their own light
    public static Display.Brightness getBlockBrightness(Location location, boolean includeSelf) {
        int maxBlock = 0;
        int maxSky = 0;

        if (includeSelf) {
            maxBlock = Math.max(maxBlock, location.getBlock().getLightFromBlocks());
            maxSky = Math.max(maxSky, location.getBlock().getLightFromSky());
        }

        int[][] dirs = {{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};
        for (int[] d : dirs) {
            var adjacent = location.clone().add(d[0], d[1], d[2]).getBlock();
            maxBlock = Math.max(maxBlock, adjacent.getLightFromBlocks());
            maxSky = Math.max(maxSky, adjacent.getLightFromSky());
        }

        return new Display.Brightness(maxBlock, maxSky);
    }
}
