package kare.kareHardSurvival.Listeners;

import com.jeff_media.customblockdata.CustomBlockData;
import kare.kareHardSurvival.Helpers.CustomBlocks;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.plugin.Plugin;

import java.util.List;

public class ExplosionManager implements Listener {
    private final Plugin plugin;

    public ExplosionManager(Plugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockExplode(BlockExplodeEvent event) {
        dismantleIn(event.blockList());
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onEntityExplode(EntityExplodeEvent event) {
        dismantleIn(event.blockList());
    }

    private void dismantleIn(List<Block> blocks) {
        for (Block block : List.copyOf(blocks)) {
            if (!CustomBlocks.BASES.contains(block.getType())) continue;

            var bd = new CustomBlockData(block, plugin);
            if (!CustomBlocks.isCustom(bd)) continue;

            blocks.remove(block);
            CustomBlocks.spillContents(block);
            CustomBlocks.dismantle(block, bd);
            block.setType(Material.AIR);
        }
    }
}
