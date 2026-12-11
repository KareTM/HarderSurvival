package kare.kareHardSurvival.Listeners;

import com.jeff_media.customblockdata.CustomBlockData;
import kare.kareHardSurvival.Advancements.AdvancementManager;
import kare.kareHardSurvival.GUI.ForgeGUI;
import kare.kareHardSurvival.GUI.HelveGUI;
import kare.kareHardSurvival.Helpers.FlagHelper;
import kare.kareHardSurvival.Helpers.InventoryHelpers;
import kare.kareHardSurvival.Helpers.FuelHelper;
import kare.kareHardSurvival.Helpers.ModelHelper;
import kare.kareHardSurvival.Helpers.PackConfig;
import kare.kareHardSurvival.Helpers.Prospecting.ProspectModes;
import kare.kareHardSurvival.Helpers.Prospecting.ProspectPreview;
import kare.kareHardSurvival.Helpers.Prospecting.Prospector;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.BlastFurnace;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Furnace;
import org.bukkit.block.data.Directional;
import org.bukkit.block.data.type.Campfire;
import org.bukkit.entity.Display;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;
import org.bukkit.util.Transformation;
import org.bukkit.util.Vector;
import org.joml.AxisAngle4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.List;
import java.util.UUID;

public class BlockInteractManager implements Listener {
    static Plugin plugin;

    public BlockInteractManager(Plugin plugin) {
        BlockInteractManager.plugin = plugin;
    }

    @EventHandler
    public void onBlockInteract(PlayerInteractEvent event) {
        var block = event.getClickedBlock();
        var p = event.getPlayer();
        if (block == null) {
            ProspectModes.handle(event, p, InventoryHelpers.getMainhand(p), null);
            return;
        }

        if (block.getType() == Material.COMPOSTER) {
            var tool = InventoryHelpers.getMainhand(p);
            if (FlagHelper.hasFlag(tool, FlagHelper.flagNoCompost)) {
                event.setCancelled(true);
            }
        }

        var cbd = new CustomBlockData(block, plugin);

        if (FlagHelper.hasFlag(cbd, FlagHelper.flagRequiresCarving)) {
            ModelHelper.refreshLight(block, cbd);

            if (event.getAction().isRightClick())
                event.setCancelled(true);
        }

        if (block.getType() == Material.CAMPFIRE) {
            if (event.getAction().isRightClick()) {
                if (AdvancementManager.Terracotta.getProgression(p) == 0)
                    AdvancementManager.Terracotta.incrementProgression(p);
            }
        }

        // sneaking with an item places blocks, like vanilla
        boolean placing = p.isSneaking() && (!InventoryHelpers.getMainhand(p).isEmpty() || !InventoryHelpers.getOffhand(p).isEmpty());

        if (FlagHelper.hasFlag(cbd, FlagHelper.flagForge)) ModelHelper.refreshLight(block, cbd);

        if (FlagHelper.hasFlag(cbd, FlagHelper.flagForge) && event.getAction().isRightClick() && !placing) {
            event.setCancelled(true);
            ForgeGUI.getGUI(block).open(p);
        } else if (FlagHelper.hasFlag(cbd, FlagHelper.flagQuern) && event.getAction().isRightClick()) {
            QuernModelManager.use(p, block, cbd, event, event.getHand());
        } else if (event.getAction().isRightClick()) {
            Block helveHead = placing ? null : HelveManager.headOf(block, cbd);
            if (helveHead != null) {
                event.setCancelled(true);
                if (event.getHand() == EquipmentSlot.HAND) HelveGUI.getGUI(helveHead).open(p);
            }
        }

        ProspectModes.handle(event, p, InventoryHelpers.getMainhand(p), block);
    }

    @EventHandler
    public void onSwapHands(PlayerSwapHandItemsEvent event) {
        var p = event.getPlayer();
        if (!FlagHelper.hasFlag(InventoryHelpers.getMainhand(p), FlagHelper.flagProspect)) return;

        event.setCancelled(true);
        ProspectPreview.show(p);
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        Player p = event.getPlayer();
        var tool = InventoryHelpers.getMainhand(p);
        if (tool.getType().asBlockType() == null || tool.isEmpty()) {
            tool = InventoryHelpers.getOffhand(p);
        }
        var block = event.getBlockPlaced();

        if (!tool.isEmpty()) {
            if (FlagHelper.hasFlag(tool, FlagHelper.flagNoPlace)) {
                event.setCancelled(true);
                return;
            }

            if (FlagHelper.hasFlag(tool, FlagHelper.flagHelve)) {
                HelveManager.place(event);
                return;
            }

            var cbd = new CustomBlockData(block, plugin);
            if (FlagHelper.hasFlag(tool, FlagHelper.flagRequiresCarving)) {
                FlagHelper.setByteValue(cbd, FlagHelper.flagRequiresCarving, 2);
                if (PackConfig.enabled()) {
                    FlagHelper.setUUIDValue(cbd, FlagHelper.flagModelDisplayUUID,
                            ModelHelper.createDisplay(block, ModelHelper.uncarvedTable, new Quaternionf()).getUniqueId());
                }
            }

            if (FlagHelper.hasFlag(tool, FlagHelper.flagFurnace)) {
                FlagHelper.setFlag(cbd, FlagHelper.flagFurnace, true);
            }

            if (FlagHelper.hasFlag(tool, FlagHelper.flagFurnaceTier1)) {
                FlagHelper.setFlag(cbd, FlagHelper.flagFurnaceTier1, true);
                var furnace = (Furnace) block.getState();
                furnace.setCookSpeedMultiplier((double) 1 / FuelHelper.TIER1_SPEED_DIVISOR);

                furnace.update();
            } else if (FlagHelper.hasFlag(tool, FlagHelper.flagFurnaceTier2)) {
                FlagHelper.setFlag(cbd, FlagHelper.flagFurnaceTier2, true);
                var furnace = (Furnace) block.getState();
                furnace.setCookSpeedMultiplier((double) 1 / FuelHelper.TIER2_SPEED_DIVISOR);

                furnace.update();
            } else if (FlagHelper.hasFlag(tool, FlagHelper.flagFurnaceTier3)) {
                FlagHelper.setFlag(cbd, FlagHelper.flagFurnaceTier3, true);
                var furnace = (BlastFurnace) block.getState();
                furnace.setCookSpeedMultiplier((double) 1 / FuelHelper.TIER3_SPEED_DIVISOR);

                furnace.update();
            } else if (FlagHelper.hasFlag(tool, FlagHelper.flagFurnaceTier3Alt)) {
                FlagHelper.setFlag(cbd, FlagHelper.flagFurnaceTier3Alt, true);
                var furnace = (Furnace) block.getState();
                furnace.setCookSpeedMultiplier(FuelHelper.TIER3_ALT_SPEED_MULT);

                furnace.update();
            } else if (FlagHelper.hasFlag(tool, FlagHelper.flagFurnaceTier4)) {
                FlagHelper.setFlag(cbd, FlagHelper.flagFurnaceTier4, true);
                var furnace = (BlastFurnace) block.getState();
                furnace.setCookSpeedMultiplier((double) 1 / FuelHelper.TIER4_SPEED_DIVISOR);

                furnace.update();
            }

            FurnaceModelManager.attach(block, tool, cbd);

            if (tool.getType().equals(Material.CAMPFIRE)) {
                Campfire campfire = (Campfire) block.getBlockData();
                campfire.setLit(false);
                block.setBlockData(campfire);
            } else if (FlagHelper.hasFlag(tool, FlagHelper.flagForge)) {
                FlagHelper.setFlag(cbd, FlagHelper.flagForge, true);
                boolean iron = FlagHelper.hasFlag(tool, FlagHelper.flagIronForge);
                if (iron) FlagHelper.setFlag(cbd, FlagHelper.flagIronForge, true);
                if (PackConfig.enabled()) {
                    FlagHelper.setUUIDValue(cbd, FlagHelper.flagModelDisplayUUID,
                            ModelHelper.createDisplay(block, iron ? ModelHelper.ironForge : ModelHelper.forge,
                                    ModelHelper.rotationFrom(ModelHelper.towardsPlayer(p))).getUniqueId());
                }
            } else if (FlagHelper.hasFlag(tool, FlagHelper.flagQuern)) {
                FlagHelper.setFlag(cbd, FlagHelper.flagQuern, true);
                if (FlagHelper.hasFlag(tool, FlagHelper.flagIronQuern)) FlagHelper.setFlag(cbd, FlagHelper.flagIronQuern, true);
                QuernModelManager.attach(block, cbd);
            }
        }
    }

    @EventHandler
    public void onBlockChangeEvent(EntityChangeBlockEvent event) {
        if (isStrippedLog(event.getTo())) {
            var et = event.getEntityType();
            if (et == EntityType.PLAYER) {
                var p = (Player) event.getEntity();
                var tool = InventoryHelpers.getMainhand(p);
                if (!tool.getType().name().contains("AXE")) {
                    tool = InventoryHelpers.getOffhand(p);
                }

                if (FlagHelper.hasFlag(tool, FlagHelper.flagAxe)) {
                    event.setCancelled(true);
                }
            }
        }
    }

    private boolean isLog(Material type) {
        return type.name().endsWith("_LOG");
    }

    private boolean isStrippedLog(Material type) {
        return type.name().startsWith("STRIPPED_") && type.name().endsWith("_LOG");
    }
}
