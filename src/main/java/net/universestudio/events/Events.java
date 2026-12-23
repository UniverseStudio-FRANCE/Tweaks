package net.universestudio.events;

import net.universestudio.Tweaks;

public final class Events {
    public static void setup(Tweaks plugin) {
        plugin.getServer().getPluginManager().registerEvents(new LockListener(), plugin);
        plugin.getServer().getPluginManager().registerEvents(new PlayerListener(), plugin);
    }
}
