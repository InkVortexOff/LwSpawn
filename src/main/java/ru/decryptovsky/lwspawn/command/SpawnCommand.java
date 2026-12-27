package ru.decryptovsky.lwspawn.command;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import ru.decryptovsky.lwspawn.LwSpawnPlugin;
import ru.decryptovsky.lwspawn.SpawnPoint;
import ru.decryptovsky.lwspawn.util.Messages;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;

public final class SpawnCommand implements TabExecutor {

    private final LwSpawnPlugin plugin;

    public SpawnCommand(LwSpawnPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        Messages messages = plugin.messages();

        if (args.length > 0 && args[0].equalsIgnoreCase("list")) {
            if (!sender.hasPermission("lwspawn.admin")) {
                messages.send(sender, "no-permission");
                return true;
            }
            sendList(sender);
            return true;
        }

        String name;
        SpawnPoint spawn;

        if (args.length == 0) {
            spawn = plugin.spawns().getDefault();
            if (spawn == null) {
                messages.send(sender, "no-spawn");
                return true;
            }
            name = spawn.name();
        } else {
            name = args[0];
            spawn = plugin.spawns().get(name);

            if (spawn == null) {
                Player target = Bukkit.getPlayerExact(name);
                if (target != null) {
                    handleOther(sender, target);
                    return true;
                }
                messages.send(sender, "unknown-spawn", "spawn", name);
                return true;
            }
        }

        if (!(sender instanceof Player player)) {
            messages.send(sender, "players-only");
            return true;
        }

        if (plugin.settings().requirePermission
                && !plugin.hasPermission(player, "lwspawn.use", true)) {
            messages.send(sender, "no-permission");
            return true;
        }

        if (plugin.settings().perSpawnPermissions
                && !plugin.hasPermission(player, "lwspawn.spawn." + name.toLowerCase(Locale.ROOT), false)) {
            messages.send(sender, "no-spawn-permission", "spawn", name);
            return true;
        }

        plugin.teleports().teleport(player, spawn);
        return true;
    }

    private void handleOther(CommandSender sender, Player target) {
        Messages messages = plugin.messages();

        if (sender instanceof Player self && self.getUniqueId().equals(target.getUniqueId())) {
            SpawnPoint own = plugin.spawns().getDefault();
            if (own == null) {
                messages.send(sender, "no-spawn");
                return;
            }
            if (plugin.settings().requirePermission
                    && !plugin.hasPermission(self, "lwspawn.use", true)) {
                messages.send(sender, "no-permission");
                return;
            }
            plugin.teleports().teleport(self, own);
            return;
        }

        if (!plugin.hasPermission(sender, "lwspawn.others", false)) {
            messages.send(sender, "no-permission");
            return;
        }

        SpawnPoint spawn = plugin.spawns().getDefault();
        if (spawn == null) {
            messages.send(sender, "no-spawn");
            return;
        }

        plugin.teleports().teleport(target, spawn);
        messages.send(sender, "others-teleported", "player", target.getName(), "spawn", spawn.name());
    }

    private void sendList(CommandSender sender) {
        Collection<SpawnPoint> spawns = plugin.spawns().all();

        if (spawns.isEmpty()) {
            plugin.messages().send(sender, "list-empty");
            return;
        }

        sender.sendMessage(plugin.messages().plain("list-header", "count", String.valueOf(spawns.size())));

        for (SpawnPoint spawn : spawns) {
            sender.sendMessage(plugin.messages().plain(
                    "list-entry",
                    "spawn", spawn.name(),
                    "world", spawn.world(),
                    "x", "%.1f".formatted(spawn.x()),
                    "y", "%.1f".formatted(spawn.y()),
                    "z", "%.1f".formatted(spawn.z())
            ));
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length != 1) {
            return List.of();
        }

        List<String> options = new ArrayList<>(plugin.spawns().names());

        if (sender.hasPermission("lwspawn.admin")) {
            options.add("list");
        }

        if (sender.hasPermission("lwspawn.others")) {
            for (Player player : Bukkit.getOnlinePlayers()) {
                options.add(player.getName());
            }
        }

        String prefix = args[0].toLowerCase(Locale.ROOT);
        return options.stream()
                .filter(option -> option.toLowerCase(Locale.ROOT).startsWith(prefix))
                .sorted()
                .toList();
    }
}
