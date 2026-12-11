package kare.kareHardSurvival.Helpers.Prospecting;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class ProspectActionBar {
    private static final Plugin plugin = Bukkit.getServer().getPluginManager().getPlugin("KareHardSurvival");
    private static final Map<UUID, List<BukkitTask>> pending = new HashMap<>();

    public static void showTopResultsOnce(Player player, List<Prospector.ProspectResult> results, int limit, int lineTicks) {
        if (results.isEmpty()) {
            showLines(player, List.of(Component.text("No notable ore traces nearby.", NamedTextColor.GRAY)));
            return;
        }

        List<Prospector.ProspectResult> topResults = results.size() > limit ? results.subList(0, limit) : results;

        List<Component> lines = new ArrayList<>();
        for (Prospector.ProspectResult result : topResults) {
            lines.add(getMessage(result));
        }
        showLines(player, lines, lineTicks);
    }

    // a new call cancels queued lines
    public static void showLines(Player player, List<Component> lines) {
        showLines(player, lines, 50);
    }

    public static void showLines(Player player, List<Component> lines, int lineTicks) {
        List<BukkitTask> old = pending.remove(player.getUniqueId());
        if (old != null) old.forEach(BukkitTask::cancel);
        if (lines.isEmpty()) return;

        List<BukkitTask> tasks = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            Component message = lines.get(i);
            tasks.add(Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if (player.isOnline()) {
                    player.sendActionBar(message);
                }
            }, (long) i * lineTicks));
        }
        pending.put(player.getUniqueId(), tasks);
    }

    private static @NonNull Component getMessage(Prospector.ProspectResult result) {
        NamedTextColor color = switch (result.strength()) {
            case STRONG -> NamedTextColor.RED;
            case MODERATE -> NamedTextColor.GOLD;
            case FAINT -> NamedTextColor.GRAY;
            default -> NamedTextColor.WHITE;
        };

        String strengthText = switch (result.strength()) {
            case STRONG -> "Strong ";
            case MODERATE -> "Moderate ";
            case FAINT -> "Faint ";
            default -> "";
        };

        String relativeHintText = switch (result.hint()) {
            case UP -> "above you";
            case DOWN -> "below you";
            case FORWARD -> "in front of you";
            case BACKWARD -> "behind you";
            case LEFT -> "to the left of you";
            case RIGHT -> "to the right of you";
            case AROUND -> "around you";
        };

        String distanceText = result.distance() > 0 ? ", about " + result.distance() + " blocks away" : "";

        if (result.oreGroup() == Prospector.OreGroup.GEODE) {
            return Component.text("Amethyst geode " + relativeHintText + distanceText + ".", NamedTextColor.LIGHT_PURPLE);
        }

        String fullMessage = strengthText + result.oreGroup().name().toLowerCase() + " ore traces " + relativeHintText + distanceText + ".";
        return Component.text(fullMessage, color);
    }
}
