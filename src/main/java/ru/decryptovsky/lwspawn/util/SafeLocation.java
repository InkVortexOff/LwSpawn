package ru.decryptovsky.lwspawn.util;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;

public final class SafeLocation {

    private SafeLocation() {
    }

    public static Location find(Location base) {
        if (base == null) {
            return null;
        }

        World world = base.getWorld();
        if (world == null) {
            return base;
        }

        for (int offset = 0; offset <= 6; offset++) {
            int[] directions = offset == 0 ? new int[]{0} : new int[]{1, -1};
            for (int direction : directions) {
                Location candidate = base.clone().add(0, offset * direction, 0);
                if (isSafe(candidate)) {
                    return candidate;
                }
            }
        }

        return base;
    }

    private static boolean isSafe(Location location) {
        Block feet = location.getBlock();
        Block head = feet.getRelative(BlockFace.UP);
        Block below = feet.getRelative(BlockFace.DOWN);

        if (!passable(feet) || !passable(head)) {
            return false;
        }

        Material floor = below.getType();
        return floor.isSolid() && !below.isLiquid();
    }

    private static boolean passable(Block block) {
        return !block.isLiquid() && !block.getType().isSolid();
    }
}
