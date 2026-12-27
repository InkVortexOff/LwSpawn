package ru.decryptovsky.lwspawn.listener;

import org.spigotmc.event.player.PlayerSpawnLocationEvent;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import ru.decryptovsky.lwspawn.LwSpawnPlugin;
import ru.decryptovsky.lwspawn.SpawnPoint;

public final class SpawnListener implements Listener {

    private final LwSpawnPlugin plugin;

    public SpawnListener(LwSpawnPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onSpawnLocation(PlayerSpawnLocationEvent event) {
        if (!plugin.settings().joinUseSpawnLocation) {
            return;
        }

        if (plugin.settings().joinOnlyFirstJoin && event.getPlayer().hasPlayedBefore()) {
            return;
        }

        SpawnPoint spawn = plugin.spawns().getDefault();
        if (spawn == null) {
            return;
        }

        Location location = spawn.toLocation();
        if (location != null) {
            event.setSpawnLocation(location);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onRespawn(PlayerRespawnEvent event) {
        if (!plugin.settings().respawnTeleportToSpawn) {
            return;
        }

        SpawnPoint spawn = plugin.spawns().getDefault();
        if (spawn == null) {
            return;
        }

        Location location = spawn.toLocation();
        if (location != null) {
            event.setRespawnLocation(location);
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        if (!plugin.settings().joinTeleportAfterJoin) {
            return;
        }

        SpawnPoint spawn = plugin.spawns().getDefault();
        if (spawn == null) {
            return;
        }

        Player player = event.getPlayer();
        long delay = plugin.settings().joinDelayTicks;

        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            if (player.isOnline()) {
                plugin.teleports().teleportInstant(player, spawn);
            }
        }, delay);
    }

    @EventHandler(ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        if (!plugin.settings().voidProtection) {
            return;
        }

        Location to = event.getTo();
        if (to == null) {
            return;
        }

        if (to.getY() > to.getWorld().getMinHeight() - plugin.settings().voidOffset) {
            return;
        }

        plugin.teleports().handleVoid(event.getPlayer());
    }

    @EventHandler(ignoreCancelled = true)
    public void onDamage(EntityDamageEvent event) {
        if (!plugin.settings().cancelOnDamage) {
            return;
        }

        if (event.getEntity() instanceof Player player) {
            plugin.teleports().markDamaged(player);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        plugin.teleports().handleQuit(event.getPlayer());
    }
}
