package kare.kareHardSurvival.Helpers;

import kare.kareHardSurvival.KareHardSurvival;
import org.bukkit.NamespacedKey;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

public final class PackConfig {
    private static final String DEFAULT_NAMESPACE = "kare_hard_survival";
    private static final JavaPlugin plugin = JavaPlugin.getPlugin(KareHardSurvival.class);
    private static final boolean enabled = plugin.getConfig().getBoolean("enable-pack", false);
    private static final String namespace = readNamespace();

    private static final List<String> ENABLE_COMMENT = List.of(
            "Turns on content that only looks right with the resource pack: block models (furnaces, quern, carving table),",
            "custom GUI backgrounds and custom armor textures. Leave it false for players without the pack, who would",
            "otherwise see invisible armor and untitled screens.");
    private static final List<String> NAMESPACE_COMMENT = List.of("Namespace the pack uses for its models and armor assets.");

    private PackConfig() {}

    // the advancement api shares this file
    public static void writeMissingKeys() {
        var config = plugin.getConfig();
        boolean missing = false;

        if (!config.isSet("enable-pack")) {
            config.set("enable-pack", false);
            config.setComments("enable-pack", ENABLE_COMMENT);
            missing = true;
        }
        if (!config.isSet("pack-namespace")) {
            config.set("pack-namespace", DEFAULT_NAMESPACE);
            config.setComments("pack-namespace", NAMESPACE_COMMENT);
            missing = true;
        }
        if (missing) plugin.saveConfig();
    }

    public static boolean enabled() {
        return enabled;
    }

    public static String namespace() {
        return namespace;
    }

    public static NamespacedKey key(String path) {
        return new NamespacedKey(namespace, path);
    }

    // bad namespace falls back
    private static String readNamespace() {
        String value = plugin.getConfig().getString("pack-namespace", DEFAULT_NAMESPACE);
        if (value != null && value.matches("[a-z0-9_.-]+")) return value;

        plugin.getLogger().warning("pack-namespace '" + value + "' is not a valid namespace, using " + DEFAULT_NAMESPACE);
        return DEFAULT_NAMESPACE;
    }
}
