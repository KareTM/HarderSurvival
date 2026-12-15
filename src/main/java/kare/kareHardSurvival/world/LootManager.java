package kare.kareHardSurvival.world;

import kare.kareHardSurvival.KareHardSurvival;
import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.bukkit.entity.Villager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockDispenseLootEvent;
import org.bukkit.event.entity.ItemSpawnEvent;
import org.bukkit.event.world.LootGenerateEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffectType;

import java.util.List;

public class LootManager implements Listener {
    static final Plugin plugin = KareHardSurvival.get();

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

    // mob drops, brushing, dispensers and the rest have no loot event; hero gifts neither
    @EventHandler
    public void onGift(ItemSpawnEvent e) {
        Item item = e.getEntity();
        if (item.getThrower() != null) return;
        if (item.getItemStack().getType() == Material.IRON_INGOT) {
            ItemStack ingots = ItemRemapper.remap(item.getItemStack(), null, ItemRemapper.ItemSource.LOOT);
            if (ingots != null) item.setItemStack(ingots);
            return;
        }
        if (item.getNearbyEntities(3, 3, 3).stream().noneMatch(entity -> entity instanceof Villager)) return;
        if (item.getWorld().getNearbyPlayers(item.getLocation(), 8).stream().noneMatch(p -> p.hasPotionEffect(PotionEffectType.HERO_OF_THE_VILLAGE))) return;

        ItemStack replacement = ItemRemapper.remap(item.getItemStack(), null, ItemRemapper.ItemSource.LOOT);
        if (replacement != null) item.setItemStack(replacement);
    }
}
