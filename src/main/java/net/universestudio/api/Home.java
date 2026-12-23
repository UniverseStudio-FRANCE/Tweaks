package net.universestudio.api;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;

import java.util.UUID;

public record Home(String name, String world, UUID worldUid, double x, double y, double z, float yaw, float pitch) {
    public Location toLocation() {
        World world = Bukkit.getWorld(worldUid);
        return new Location(world, x, y, z, yaw, pitch);
    }
}
