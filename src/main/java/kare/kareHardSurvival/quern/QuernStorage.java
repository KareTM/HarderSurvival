package kare.kareHardSurvival.quern;

import com.jeff_media.customblockdata.CustomBlockData;
import kare.kareHardSurvival.KareHardSurvival;
import kare.kareHardSurvival.item.ItemStorage;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.plugin.Plugin;

public class QuernStorage {
    private static final Plugin plugin = KareHardSurvival.get();
    public static final NamespacedKey slot = new NamespacedKey(plugin, "slot");

    public static QuernGUI.QuernData load(Block block, Plugin plugin) {
        QuernGUI.QuernData data = new QuernGUI.QuernData();
        data.slot = ItemStorage.read(new CustomBlockData(block, plugin), slot);
        return data;
    }

    public static void save(Block block, QuernGUI.QuernData data, Plugin plugin) {
        ItemStorage.write(new CustomBlockData(block, plugin), slot, data.slot);
    }
}
