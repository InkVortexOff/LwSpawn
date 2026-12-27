package ru.decryptovsky.lwspawn;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;

public record SpawnPoint(String name, String world, double x, double y, double z, float yaw, float pitch) {

    public Location toLocation() {
        World bukkitWorld = Bukkit.getWorld(world);
        if (bukkitWorld == null) {
            return null;
        }
        return new Location(bukkitWorld, x, y, z, yaw, pitch);
    }

    public String prettyCoords() {
        return "%.1f %.1f %.1f".formatted(x, y, z);
    }
}
