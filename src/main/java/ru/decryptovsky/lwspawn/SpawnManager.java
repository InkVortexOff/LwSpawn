package ru.decryptovsky.lwspawn;

import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class SpawnManager {

    private final LwSpawnPlugin plugin;
    private final Map<String, SpawnPoint> spawns = new LinkedHashMap<>();

    public SpawnManager(LwSpawnPlugin plugin) {
        this.plugin = plugin;
    }

    public void load() {
        spawns.clear();

        ConfigurationSection section = plugin.getConfig().getConfigurationSection("spawns");
        if (section == null) {
            return;
        }

        for (String key : section.getKeys(false)) {
            ConfigurationSection entry = section.getConfigurationSection(key);
            if (entry == null) {
                continue;
            }

            String world = entry.getString("world");
            if (world == null || world.isBlank()) {
                continue;
            }

            spawns.put(key.toLowerCase(Locale.ROOT), new SpawnPoint(
                    key,
                    world,
                    entry.getDouble("x"),
                    entry.getDouble("y"),
                    entry.getDouble("z"),
                    (float) entry.getDouble("yaw"),
                    (float) entry.getDouble("pitch")
            ));
        }
    }

    public void save() {
        FileConfiguration config = plugin.getConfig();
        config.set("spawns", null);

        for (Map.Entry<String, SpawnPoint> entry : spawns.entrySet()) {
            String path = "spawns." + entry.getKey();
            SpawnPoint spawn = entry.getValue();
            config.set(path + ".world", spawn.world());
            config.set(path + ".x", round(spawn.x()));
            config.set(path + ".y", round(spawn.y()));
            config.set(path + ".z", round(spawn.z()));
            config.set(path + ".yaw", round(spawn.yaw()));
            config.set(path + ".pitch", round(spawn.pitch()));
        }

        plugin.saveConfig();
    }

    public SpawnPoint get(String name) {
        return spawns.get(name.toLowerCase(Locale.ROOT));
    }

    public boolean exists(String name) {
        return spawns.containsKey(name.toLowerCase(Locale.ROOT));
    }

    public SpawnPoint getDefault() {
        SpawnPoint spawn = get(plugin.settings().defaultSpawn);
        if (spawn != null) {
            return spawn;
        }
        return spawns.isEmpty() ? null : spawns.values().iterator().next();
    }

    public void set(String name, Location location) {
        spawns.put(name.toLowerCase(Locale.ROOT), new SpawnPoint(
                name,
                location.getWorld().getName(),
                location.getX(),
                location.getY(),
                location.getZ(),
                location.getYaw(),
                location.getPitch()
        ));
        save();
    }

    public boolean remove(String name) {
        boolean removed = spawns.remove(name.toLowerCase(Locale.ROOT)) != null;
        if (removed) {
            save();
        }
        return removed;
    }

    public Collection<SpawnPoint> all() {
        return Collections.unmodifiableCollection(spawns.values());
    }

    public List<String> names() {
        return spawns.values().stream()
                .map(spawn -> spawn.name().toLowerCase(Locale.ROOT))
                .sorted()
                .toList();
    }

    public int size() {
        return spawns.size();
    }

    private static double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
