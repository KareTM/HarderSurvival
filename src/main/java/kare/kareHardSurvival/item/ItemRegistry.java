package kare.kareHardSurvival.item;

import io.papermc.paper.datacomponent.DataComponentTypes;
import kare.kareHardSurvival.KareHardSurvival;
import kare.kareHardSurvival.util.FlagHelper;
import net.kyori.adventure.text.Component;
import org.bukkit.inventory.ItemStack;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Supplier;

public final class ItemRegistry {
    private static final Map<String, Supplier<ItemStack>> BY_ID = new TreeMap<>();
    private static final Map<Component, List<String>> IDS_BY_NAME = new HashMap<>();

    private ItemRegistry() {
    }

    public static void initialize() {
        BY_ID.clear();
        IDS_BY_NAME.clear();

        for (Method method : ItemManager.class.getDeclaredMethods()) {
            if (!Modifier.isStatic(method.getModifiers())) continue;
            if (!method.getName().startsWith("create")) continue;
            if (!ItemStack.class.equals(method.getReturnType())) continue;

            for (Object[] args : argumentSets(method)) {
                Supplier<ItemStack> factory = () -> build(method, args);
                ItemStack sample;
                try {
                    sample = factory.get();
                } catch (RuntimeException e) {
                    KareHardSurvival.get().getLogger().warning("Could not register " + method.getName() + ": " + e.getMessage());
                    continue;
                }

                String id = FlagHelper.getItemId(sample);
                if (id == null) {
                    KareHardSurvival.get().getLogger().warning(method.getName() + " has no item id");
                    continue;
                }

                BY_ID.put(id, factory);
                if (sample.hasData(DataComponentTypes.ITEM_NAME)) {
                    Component name = sample.getData(DataComponentTypes.ITEM_NAME);
                    IDS_BY_NAME.computeIfAbsent(name, n -> new ArrayList<>()).add(id);
                }
            }
        }
    }

    public static Set<String> ids() {
        return Collections.unmodifiableSet(BY_ID.keySet());
    }

    public static ItemStack create(String id) {
        Supplier<ItemStack> factory = BY_ID.get(id);
        return factory == null ? null : factory.get();
    }

    public static ItemStack tryUpgrade(ItemStack item) {
        if (item == null) return null;

        Supplier<ItemStack> factory = factoryFor(item);
        if (factory == null) return item;

        ItemStack upgraded = factory.get();

        if (item.hasData(DataComponentTypes.DAMAGE) && item.hasData(DataComponentTypes.MAX_DAMAGE))
            upgraded.setData(DataComponentTypes.DAMAGE, item.getDataOrDefault(DataComponentTypes.DAMAGE, 0));

        if (item.hasData(DataComponentTypes.TRIM)) {
            upgraded.setData(DataComponentTypes.TRIM, item.getData(DataComponentTypes.TRIM));
        }

        if (item.hasData(DataComponentTypes.CUSTOM_NAME)) {
            upgraded.setData(DataComponentTypes.CUSTOM_NAME, item.getData(DataComponentTypes.CUSTOM_NAME));
        }

        if (item.getAmount() > 1)
            upgraded.setAmount(item.getAmount());

        upgraded.addEnchantments(item.getEnchantments());

        return upgraded;
    }

    private static Supplier<ItemStack> factoryFor(ItemStack item) {
        String id = FlagHelper.getItemId(item);
        if (id != null) return BY_ID.get(id);

        if (!item.hasData(DataComponentTypes.ITEM_NAME)) return null;
        List<String> candidates = IDS_BY_NAME.get(item.getData(DataComponentTypes.ITEM_NAME));
        return candidates != null && candidates.size() == 1 ? BY_ID.get(candidates.get(0)) : null;
    }

    private static List<Object[]> argumentSets(Method method) {
        List<Object[]> sets = new ArrayList<>();
        if (method.getParameterCount() == 0) {
            sets.add(new Object[0]);
        } else if (method.getParameterCount() == 1 && method.getParameterTypes()[0] == boolean.class) {
            sets.add(new Object[]{true});
            sets.add(new Object[]{false});
        }
        return sets;
    }

    private static ItemStack build(Method method, Object[] args) {
        try {
            return (ItemStack) method.invoke(null, args);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }
}
