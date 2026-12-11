package kare.kareHardSurvival.Listeners;

import com.destroystokyo.paper.loottable.LootableInventoryReplenishEvent;
import kare.kareHardSurvival.Items.ItemRemapper;
import org.bukkit.entity.Item;
import org.bukkit.entity.Villager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockDispenseLootEvent;
import org.bukkit.event.entity.ItemSpawnEvent;
import org.bukkit.event.world.LootGenerateEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.plugin.Plugin;

import java.util.ArrayList;
import java.util.List;

public class LootManager implements Listener {
    static Plugin plugin;
    public LootManager(Plugin plugin) {
        LootManager.plugin = plugin;
    }

    @EventHandler
    public void onLootGenerate(LootGenerateEvent e) {
        List<ItemStack> loot = e.getLoot();

         for (int i = 0; i < loot.size(); i++) {
            ItemStack original = loot.get(i);

            ItemStack replacement = ItemRemapper.remap(
                    original,
                    null,
                    ItemRemapper.ItemSource.LOOT
            );

            if (replacement != null) {
                e.getLoot().set(i, replacement);
            }
        }
    }

    @EventHandler
    public void onLootTrial(BlockDispenseLootEvent e) {
        List<ItemStack> loot = e.getDispensedLoot();

        for (int i = 0; i < loot.size(); i++) {
            ItemStack original = loot.get(i);

            ItemStack replacement = ItemRemapper.remap(
                    original,
                    null,
                    ItemRemapper.ItemSource.LOOT
            );

            if (replacement != null) {
                e.getDispensedLoot().set(i, replacement);
            }
        }
    }

    // hero gifts have no loot event
    @EventHandler
    public void onGift(ItemSpawnEvent e) {
        Item item = e.getEntity();
        if (item.getThrower() != null) return;
        if (item.getNearbyEntities(3, 3, 3).stream().noneMatch(entity -> entity instanceof Villager)) return;
        if (item.getWorld().getNearbyPlayers(item.getLocation(), 8).stream().noneMatch(p -> p.hasPotionEffect(PotionEffectType.HERO_OF_THE_VILLAGE))) return;

        ItemStack replacement = ItemRemapper.remap(item.getItemStack(), null, ItemRemapper.ItemSource.LOOT);
        if (replacement != null) item.setItemStack(replacement);
    }
}
