package ru.decryptovsky.lwspawn.command;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import ru.decryptovsky.lwspawn.LwSpawnPlugin;

public final class SpawnReloadCommand implements CommandExecutor {

    private final LwSpawnPlugin plugin;

    public SpawnReloadCommand(LwSpawnPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!plugin.hasPermission(sender, "lwspawn.reload", false)) {
            plugin.messages().send(sender, "no-permission");
            return true;
        }

        plugin.reloadPlugin();
        plugin.messages().send(sender, "reload", "count", String.valueOf(plugin.spawns().size()));
        return true;
    }
}
