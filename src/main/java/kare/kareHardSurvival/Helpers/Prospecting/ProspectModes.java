package kare.kareHardSurvival.Helpers.Prospecting;

import kare.kareHardSurvival.Helpers.FlagHelper;
import kare.kareHardSurvival.Helpers.InventoryHelpers;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

public final class ProspectModes {
    private ProspectModes() {}

    public static void handle(PlayerInteractEvent event, Player p, ItemStack tool, Block clicked) {
        if (!FlagHelper.hasFlag(tool, FlagHelper.flagProspect)) return;
        event.setCancelled(true);
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (!event.getAction().isRightClick() || p.getCooldown(tool) > 0) return;

        if (ProspectLore.refresh(tool)) p.getInventory().setItemInMainHand(tool);
        ProspectSettings settings = ProspectSettings.of(tool);
        Block origin = clicked != null ? clicked : p.getLocation().getBlock();

        InventoryHelpers.damageToolConsiderUnbreaking(p, tool);
        var results = ProspectScan.scan(p, origin, settings);
        ProspectActionBar.showTopResultsOnce(p, results, settings.resultLimit(), settings.lineTicks());
        p.setCooldown(FlagHelper.flagProspect, settings.cooldownTicks());
        p.swingMainHand();
    }
}
