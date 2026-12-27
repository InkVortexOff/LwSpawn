package ru.decryptovsky.lwspawn.command;

import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import ru.decryptovsky.lwspawn.LwSpawnPlugin;
import ru.decryptovsky.lwspawn.util.Messages;

import java.util.List;

public final class SetSpawnCommand implements TabExecutor {

    private static final String NAME_PATTERN = "[A-Za-z0-9_-]{1,32}";

    private final LwSpawnPlugin plugin;

    public SetSpawnCommand(LwSpawnPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        Messages messages = plugin.messages();

        if (!plugin.hasPermission(sender, "lwspawn.setspawn", false)) {
            messages.send(sender, "no-permission");
            return true;
        }

        if (!(sender instanceof Player player)) {
            messages.send(sender, "players-only");
            return true;
        }

        boolean worldSpawn = false;
        String name = null;

        for (String arg : args) {
            if (arg.equalsIgnoreCase("-w") || arg.equalsIgnoreCase("--world")) {
                worldSpawn = true;
            } else if (!arg.startsWith("-")) {
                name = arg;
            }
        }

        if (name == null) {
            name = plugin.settings().defaultSpawn;
        }

        if (!name.matches(NAME_PATTERN)) {
            messages.send(sender, "invalid-name");
            return true;
        }

        Location location = player.getLocation();
        plugin.spawns().set(name, location);

        if (worldSpawn) {
            player.getWorld().setSpawnLocation(location);
        }

        messages.send(sender, "set-spawn",
                "spawn", name,
                "world", location.getWorld().getName(),
                "x", "%.1f".formatted(location.getX()),
                "y", "%.1f".formatted(location.getY()),
                "z", "%.1f".formatted(location.getZ())
        );

        if (worldSpawn) {
            messages.send(sender, "set-world-spawn", "world", location.getWorld().getName());
        }

        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return List.of("-w");
        }
        return List.of();
    }
}
