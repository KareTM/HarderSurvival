package kare.kareHardSurvival.Helpers.Commands;

import kare.kareHardSurvival.Helpers.FlagHelper;
import kare.kareHardSurvival.Items.ItemRegistry;
import net.kyori.adventure.text.Component;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

public final class CommandManager implements CommandExecutor, TabCompleter {
    private static final List<String> COMMANDS = List.of("migrateitem", "progressionhint");

    private final JavaPlugin plugin;

    public CommandManager(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void register() {
        for (String name : COMMANDS) {
            PluginCommand command = Objects.requireNonNull(plugin.getCommand(name), name + " is missing from plugin.yml");
            command.setExecutor(this);
            command.setTabCompleter(this);
        }
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label,
                             String[] args) {
        switch (command.getName().toLowerCase(Locale.ROOT)) {
            case "migrateitem" -> migrateItem(sender, args);
            case "progressionhint" -> progressionHint(sender, args);
            default -> {
                return false;
            }
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias,
                                      String[] args) {
        return switch (command.getName().toLowerCase(Locale.ROOT)) {
            case "migrateitem" -> args.length == 1 ? List.of("all") : List.of();
            case "progressionhint" -> args.length == 1 ? List.of("off") : List.of();
            default -> List.of();
        };
    }

    private void migrateItem(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            send(sender, "Players only.");
            return;
        }

        PlayerInventory inventory = player.getInventory();
        if (args.length > 0 && args[0].equalsIgnoreCase("all")) {
            int migrated = 0;
            ItemStack[] contents = inventory.getContents();
            for (int slot = 0; slot < contents.length; slot++) {
                ItemStack stack = contents[slot];
                if (stack == null || stack.isEmpty()) continue;

                ItemStack upgraded = ItemRegistry.tryUpgrade(stack);
                if (!upgraded.equals(stack)) {
                    inventory.setItem(slot, upgraded);
                    migrated++;
                }
            }
            send(sender, "Migrated " + migrated + " stacks.");
            return;
        }

        ItemStack hand = inventory.getItemInMainHand();
        if (hand.isEmpty()) {
            send(sender, "You are not holding an item.");
            return;
        }

        ItemStack upgraded = ItemRegistry.tryUpgrade(hand);
        if (upgraded.equals(hand)) {
            send(sender, "That item is already up to date or cannot be migrated.");
            return;
        }

        inventory.setItemInMainHand(upgraded);
        send(sender, "Item migrated successfully.");
    }

    private void progressionHint(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player) || args.length < 1 || !args[0].equalsIgnoreCase("off")) {
            send(sender, "Usage: /progressionhint off");
            return;
        }

        player.getPersistentDataContainer().set(FlagHelper.flagJoinTipOff, PersistentDataType.BYTE, (byte) 1);
        send(sender, "You will no longer see the progression tree notification.");
    }

    private static void send(CommandSender sender, String message) {
        sender.sendMessage(Component.text(message));
    }
}
