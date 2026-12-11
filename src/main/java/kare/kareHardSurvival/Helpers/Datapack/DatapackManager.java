package kare.kareHardSurvival.Helpers.Datapack;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.util.List;
import java.util.jar.JarFile;

public final class DatapackManager {

    private static final String DATAPACK_NAME =
            "karehardsurvival-oregen";

    private static final String RESOURCE_PREFIX =
            "oregen/";

    private static final String ENCHANTMENT_TAGS = "data/minecraft/tags/enchantment";
    private static final List<String> OUR_ENCHANTMENTS = List.of("economic", "far_sight");

    private static boolean activeAtStartup;

    private DatapackManager() {
    }

    // world gen is fixed at startup, so this says if this session has the ore clusters
    public static boolean activeAtStartup() {
        return activeAtStartup;
    }

    public static void install(JavaPlugin plugin) throws IOException {
        var existing = plugin.getServer().getDatapackManager().getPack("file/" + DATAPACK_NAME);
        activeAtStartup = existing != null && existing.isEnabled();
        plugin.getLogger().info("Oregen datapack active at startup: " + activeAtStartup);

        Path destination = plugin.getServer().getLevelDirectory().resolve("datapacks").resolve(DATAPACK_NAME);

        Files.createDirectories(destination);

        // 26.3 renamed configured_feature to feature
        deleteTree(destination.resolve("data/karehardsurvival/worldgen/configured_feature"));

        // tags only once the enchantments were loaded at startup
        boolean enchantmentsLoaded = activeAtStartup && enchantmentFilesPresent(destination);
        if (!enchantmentsLoaded) deleteTree(destination.resolve(ENCHANTMENT_TAGS));

        copyFromJar(plugin, destination, enchantmentsLoaded);

        plugin.getLogger().info("Installed oregen datapack.");
    }

    private static void deleteTree(Path root) throws IOException {
        if (!Files.isDirectory(root)) {
            return;
        }
        try (var paths = Files.walk(root)) {
            for (Path path : (Iterable<Path>) paths.sorted(java.util.Comparator.reverseOrder())::iterator) {
                Files.delete(path);
            }
        }
    }

    private static boolean enchantmentFilesPresent(Path pack) {
        for (String name : OUR_ENCHANTMENTS) {
            if (!Files.exists(pack.resolve("data/karehardsurvival/enchantment/" + name + ".json"))) return false;
        }
        return true;
    }

    private static void copyFromJar(JavaPlugin plugin, Path destination, boolean includeEnchantmentTags) throws IOException {
        Path jarPath;
        try {
            jarPath = Paths.get(plugin.getClass().getProtectionDomain().getCodeSource().getLocation().toURI());
        } catch (Exception e) {
            throw new IOException("Could not locate plugin JAR", e);
        }

        try (JarFile jar = new JarFile(jarPath.toFile())) {
            var entries = jar.entries();
            while (entries.hasMoreElements()) {
                var entry = entries.nextElement();
                if (entry.isDirectory() || !entry.getName().startsWith(RESOURCE_PREFIX)) continue;
                if (!includeEnchantmentTags && entry.getName().startsWith(RESOURCE_PREFIX + ENCHANTMENT_TAGS)) continue;

                Path output = destination.resolve(entry.getName().substring(RESOURCE_PREFIX.length()));
                Files.createDirectories(output.getParent());
                try (InputStream input = jar.getInputStream(entry)) {
                    Files.copy(input, output, StandardCopyOption.REPLACE_EXISTING);
                }
            }
        }
    }
}
