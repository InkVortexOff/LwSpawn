package ru.decryptovsky.lwspawn.util;

import org.bukkit.configuration.file.FileConfiguration;
import ru.decryptovsky.lwspawn.LwSpawnPlugin;

public final class Settings {

    private final LwSpawnPlugin plugin;

    public String defaultSpawn = "main";
    public boolean perSpawnPermissions = false;
    public boolean requirePermission = true;
    public boolean permissionFallback = true;
    public boolean opBypass = true;

    public int warmupSeconds = 3;
    public int cooldownSeconds = 15;
    public boolean cancelOnMove = true;
    public double moveThreshold = 0.75;
    public boolean cancelOnDamage = true;

    public boolean joinUseSpawnLocation = true;
    public boolean joinOnlyFirstJoin = false;
    public boolean joinTeleportAfterJoin = false;
    public int joinDelayTicks = 10;
    public boolean respawnTeleportToSpawn = true;

    public boolean safeLocationSearch = true;
    public boolean voidProtection = true;
    public int voidOffset = 8;
    public int voidCooldownSeconds = 5;

    public boolean soundEnabled = true;
    public String soundName = "entity.enderman.teleport";
    public double soundVolume = 0.7;
    public double soundPitch = 1.4;

    public boolean particlesEnabled = true;
    public String particleType = "PORTAL";
    public int particleCount = 48;

    public boolean titleEnabled = true;
    public int titleFadeIn = 10;
    public int titleStay = 50;
    public int titleFadeOut = 15;

    public Settings(LwSpawnPlugin plugin) {
        this.plugin = plugin;
    }

    public void reload() {
        FileConfiguration config = plugin.getConfig();

        defaultSpawn = config.getString("settings.default-spawn", "main");
        if (defaultSpawn == null || defaultSpawn.isBlank()) {
            defaultSpawn = "main";
        }
        perSpawnPermissions = config.getBoolean("settings.per-spawn-permissions", false);
        requirePermission = config.getBoolean("settings.require-permission", true);
        permissionFallback = config.getBoolean("settings.permission-fallback", true);
        opBypass = config.getBoolean("settings.op-bypass", true);

        warmupSeconds = Math.max(0, config.getInt("settings.teleport.warmup-seconds", 3));
        cooldownSeconds = Math.max(0, config.getInt("settings.teleport.cooldown-seconds", 15));
        cancelOnMove = config.getBoolean("settings.teleport.cancel-on-move", true);
        moveThreshold = Math.max(0.1, config.getDouble("settings.teleport.move-threshold", 0.75));
        cancelOnDamage = config.getBoolean("settings.teleport.cancel-on-damage", true);

        joinUseSpawnLocation = config.getBoolean("settings.join.use-spawn-location", true);
        joinOnlyFirstJoin = config.getBoolean("settings.join.only-first-join", true);
        respawnTeleportToSpawn = config.getBoolean("settings.respawn.teleport-to-spawn", true);
        joinTeleportAfterJoin = config.getBoolean("settings.join.teleport-after-join", false);
        joinDelayTicks = Math.max(1, config.getInt("settings.join.join-delay-ticks", 10));

        safeLocationSearch = config.getBoolean("settings.safety.safe-location-search", true);
        voidProtection = config.getBoolean("settings.safety.void-protection", true);
        voidOffset = Math.max(1, config.getInt("settings.safety.void-offset", 8));
        voidCooldownSeconds = Math.max(1, config.getInt("settings.safety.void-cooldown-seconds", 5));

        soundEnabled = config.getBoolean("settings.effects.sound.enabled", true);
        soundName = config.getString("settings.effects.sound.name", "entity.enderman.teleport");
        soundVolume = config.getDouble("settings.effects.sound.volume", 0.7);
        soundPitch = config.getDouble("settings.effects.sound.pitch", 1.4);

        particlesEnabled = config.getBoolean("settings.effects.particles.enabled", true);
        particleType = config.getString("settings.effects.particles.type", "PORTAL");
        particleCount = Math.max(0, config.getInt("settings.effects.particles.count", 48));

        titleEnabled = config.getBoolean("settings.effects.title.enabled", true);
        titleFadeIn = Math.max(0, config.getInt("settings.effects.title.fade-in", 10));
        titleStay = Math.max(0, config.getInt("settings.effects.title.stay", 50));
        titleFadeOut = Math.max(0, config.getInt("settings.effects.title.fade-out", 15));
    }
}
