package kare.kareHardSurvival.Helpers.Forge;

import com.jeff_media.customblockdata.CustomBlockData;
import kare.kareHardSurvival.GUI.ForgeGUI;
import kare.kareHardSurvival.Helpers.ItemStorage;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

import java.util.Objects;

public class ForgeStorage {
    private static final Plugin plugin = Bukkit.getServer().getPluginManager().getPlugin("KareHardSurvival");
    public static final NamespacedKey hammer = new NamespacedKey(plugin, "hammer");
    public static final NamespacedKey matFirst = new NamespacedKey(plugin, "mat_1");
    public static final NamespacedKey matSecond = new NamespacedKey(plugin, "mat_2");
    public static final NamespacedKey recipe = new NamespacedKey(plugin, "selected_recipe");


    public static ForgeGUI.ForgeData load(Block block, Plugin plugin) {
        CustomBlockData cbd = new CustomBlockData(block, plugin);

        ForgeGUI.ForgeData data = new ForgeGUI.ForgeData();

        data.hammer = ItemStorage.read(cbd, hammer);
        data.material1 = ItemStorage.read(cbd, matFirst);
        data.material2 = ItemStorage.read(cbd, matSecond);
        if (cbd.has(recipe))
            data.selectedRecipe = new NamespacedKey(plugin, Objects.requireNonNull(cbd.get(recipe, PersistentDataType.STRING)));

        return data;
    }

    public static void save(Block block, ForgeGUI.ForgeData data, Plugin plugin) {
        CustomBlockData cbd = new CustomBlockData(block, plugin);

        ItemStorage.write(cbd, hammer, data.hammer);
        ItemStorage.write(cbd, matFirst, data.material1);
        ItemStorage.write(cbd, matSecond, data.material2);
        if (data.selectedRecipe != null)
            cbd.set(recipe, PersistentDataType.STRING, data.selectedRecipe.getKey());
        else
            cbd.remove(recipe);
    }
}

