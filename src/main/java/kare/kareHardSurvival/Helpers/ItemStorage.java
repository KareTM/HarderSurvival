package kare.kareHardSurvival.Helpers;

import com.jeff_media.customblockdata.CustomBlockData;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

import java.util.Objects;

public final class ItemStorage {
    private ItemStorage() {}

    public static ItemStack read(CustomBlockData data, NamespacedKey key) {
        if (!data.has(key)) return null;
        return ItemStack.deserializeBytes(Objects.requireNonNull(data.get(key, PersistentDataType.BYTE_ARRAY)));
    }

    public static void write(CustomBlockData data, NamespacedKey key, ItemStack item) {
        if (item != null && !item.isEmpty()) data.set(key, PersistentDataType.BYTE_ARRAY, item.serializeAsBytes());
        else data.remove(key);
    }
}
