package kare.kareHardSurvival.Helpers.Quern;

import com.jeff_media.customblockdata.CustomBlockData;
import kare.kareHardSurvival.GUI.QuernGUI;
import kare.kareHardSurvival.Helpers.ItemStorage;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.plugin.Plugin;

public class QuernStorage {
    private static final Plugin plugin = Bukkit.getServer().getPluginManager().getPlugin("KareHardSurvival");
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
