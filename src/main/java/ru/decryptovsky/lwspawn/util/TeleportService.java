package ru.decryptovsky.lwspawn.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;
import ru.decryptovsky.lwspawn.LwSpawnPlugin;
import ru.decryptovsky.lwspawn.SpawnPoint;

import java.time.Duration;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class TeleportService {

    private final LwSpawnPlugin plugin;

    private final Map<UUID, Long> cooldowns = new ConcurrentHashMap<>();
    private final Map<UUID, Long> voidCooldowns = new ConcurrentHashMap<>();
    private final Map<UUID, Warmup> warmups = new ConcurrentHashMap<>();

    public TeleportService(LwSpawnPlugin plugin) {
        this.plugin = plugin;
    }

    private static final class Warmup {
        private final Location start;
        private final Location target;
        private final String spawnName;
        private final long deadline;
        private BukkitTask task;
        private boolean damaged;

        private Warmup(Location start, Location target, String spawnName, long deadline) {
            this.start = start;
            this.target = target;
            this.spawnName = spawnName;
            this.deadline = deadline;
        }
    }

    public void teleport(Player player, SpawnPoint spawn) {
        if (spawn == null) {
            plugin.messages().send(player, "no-spawn");
            return;
        }

        Location target = spawn.toLocation();
        if (target == null) {
            plugin.messages().send(player, "unknown-spawn", "spawn", spawn.name());
            return;
        }

        Settings settings = plugin.settings();

        long cooldownLeft = cooldownLeft(player);
        if (cooldownLeft > 0 && !player.hasPermission("lwspawn.bypass.cooldown")) {
            plugin.messages().send(player, "cooldown", "time", String.valueOf(cooldownLeft));
            return;
        }

        cancelWarmup(player);

        if (settings.warmupSeconds <= 0 || player.hasPermission("lwspawn.bypass.warmup")) {
            perform(player, target, spawn.name());
            return;
        }

        Warmup warmup = new Warmup(
                player.getLocation().clone(),
                target,
                spawn.name(),
                System.currentTimeMillis() + settings.warmupSeconds * 1000L
        );

        warmup.task = Bukkit.getScheduler().runTaskTimer(plugin, () -> tick(player, warmup), 1L, 5L);
        warmups.put(player.getUniqueId(), warmup);

        plugin.messages().send(player, "warmup", "time", String.valueOf(settings.warmupSeconds));
    }

    public void teleportInstant(Player player, SpawnPoint spawn) {
        if (spawn == null) {
            return;
        }
        Location target = spawn.toLocation();
        if (target == null) {
            return;
        }
        perform(player, target, spawn.name());
    }

    private void tick(Player player, Warmup warmup) {
        Settings settings = plugin.settings();

        if (!player.isOnline()) {
            cancelWarmup(player);
            return;
        }

        if (warmup.damaged && settings.cancelOnDamage) {
            cancelWarmup(player);
            plugin.messages().send(player, "warmup-damage");
            return;
        }

        Location current = player.getLocation();
        double threshold = settings.moveThreshold * settings.moveThreshold;
        if (settings.cancelOnMove && (!current.getWorld().equals(warmup.start.getWorld())
                || current.distanceSquared(warmup.start) > threshold)) {
            cancelWarmup(player);
            plugin.messages().send(player, "warmup-move");
            return;
        }

        long millisLeft = warmup.deadline - System.currentTimeMillis();
        if (millisLeft <= 0) {
            cancelWarmup(player);
            perform(player, warmup.target, warmup.spawnName);
            return;
        }

        player.sendActionBar(plugin.messages().plain(
                "warmup-actionbar",
                "time", format(Math.ceil(millisLeft / 100.0) / 10.0)
        ));
    }

    private void perform(Player player, Location target, String spawnName) {
        Location destination = plugin.settings().safeLocationSearch ? SafeLocation.find(target) : target;

        cooldowns.put(player.getUniqueId(), System.currentTimeMillis());

        player.teleportAsync(destination).thenAccept(success -> Bukkit.getScheduler().runTask(plugin, () -> {
            if (!success || !player.isOnline()) {
                return;
            }
            applyEffects(player, spawnName);
            plugin.messages().send(player, "teleported", "spawn", spawnName);
        }));
    }

    private void applyEffects(Player player, String spawnName) {
        Settings settings = plugin.settings();

        if (settings.soundEnabled && settings.soundName != null && !settings.soundName.isBlank()) {
            player.playSound(
                    player.getLocation(),
                    settings.soundName,
                    (float) settings.soundVolume,
                    (float) settings.soundPitch
            );
        }

        if (settings.particlesEnabled && settings.particleCount > 0) {
            spawnParticles(player.getWorld(), player.getLocation());
        }

        if (settings.titleEnabled) {
            Component title = plugin.messages().plain("title");
            Component subtitle = plugin.messages().plain("subtitle", "spawn", spawnName);
            player.showTitle(Title.title(
                    title,
                    subtitle,
                    Title.Times.times(
                            Duration.ofMillis(settings.titleFadeIn * 50L),
                            Duration.ofMillis(settings.titleStay * 50L),
                            Duration.ofMillis(settings.titleFadeOut * 50L)
                    )
            ));
        }
    }

    private void spawnParticles(World world, Location location) {
        Particle particle;
        try {
            particle = Particle.valueOf(plugin.settings().particleType.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            particle = Particle.PORTAL;
        }
        world.spawnParticle(
                particle,
                location.clone().add(0, 1, 0),
                plugin.settings().particleCount,
                0.4, 0.7, 0.4, 0.02
        );
    }

    public void markDamaged(Player player) {
        Warmup warmup = warmups.get(player.getUniqueId());
        if (warmup != null) {
            warmup.damaged = true;
        }
    }

    public void handleVoid(Player player) {
        if (!player.isOnline()) {
            return;
        }

        long now = System.currentTimeMillis();
        long cooldown = plugin.settings().voidCooldownSeconds * 1000L;
        Long last = voidCooldowns.get(player.getUniqueId());
        if (last != null && now - last < cooldown) {
            return;
        }

        SpawnPoint spawn = plugin.spawns().getDefault();
        if (spawn == null) {
            return;
        }

        Location target = spawn.toLocation();
        if (target == null) {
            return;
        }

        voidCooldowns.put(player.getUniqueId(), now);
        cooldowns.remove(player.getUniqueId());
        cancelWarmup(player);

        player.teleportAsync(plugin.settings().safeLocationSearch ? SafeLocation.find(target) : target);
        plugin.messages().send(player, "void-teleport");
    }

    public long cooldownLeft(Player player) {
        Long last = cooldowns.get(player.getUniqueId());
        if (last == null) {
            return 0;
        }
        long elapsed = (System.currentTimeMillis() - last) / 1000L;
        return Math.max(0, plugin.settings().cooldownSeconds - elapsed);
    }

    public void handleQuit(Player player) {
        cancelWarmup(player);
        cooldowns.remove(player.getUniqueId());
        voidCooldowns.remove(player.getUniqueId());
    }

    public void cancelAll() {
        for (UUID uuid : warmups.keySet().toArray(new UUID[0])) {
            Player player = Bukkit.getPlayer(uuid);
            Warmup warmup = warmups.remove(uuid);
            if (warmup != null && warmup.task != null) {
                warmup.task.cancel();
            }
        }
        cooldowns.clear();
        voidCooldowns.clear();
    }

    private void cancelWarmup(Player player) {
        Warmup warmup = warmups.remove(player.getUniqueId());
        if (warmup != null && warmup.task != null) {
            warmup.task.cancel();
        }
    }

    private static String format(double seconds) {
        if (seconds <= 0) {
            return "0.0";
        }
        return String.format(Locale.US, "%.1f", seconds);
    }
}
