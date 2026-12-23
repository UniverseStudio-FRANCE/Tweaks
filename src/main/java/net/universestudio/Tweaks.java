package net.universestudio;

import net.universestudio.api.HomeManager;
import net.universestudio.commands.*;
import net.universestudio.events.Events;
import org.bukkit.NamespacedKey;
import org.bukkit.plugin.java.JavaPlugin;

public final class Tweaks extends JavaPlugin {

    private static Tweaks instance;
    private static HomeManager homeManager;
    public static NamespacedKey lockedKey;

    @Override
    public void onEnable() {
        instance = this;
        lockedKey = key("locked");
        homeManager = new HomeManager().init();

        new FlyCommand().register(this);
        new LockCommand().register(this);
        new RenameCommand().register(this);
        new CraftCommand().register(this);
        new HomeCommand().register(this);

        Events.setup(this);
    }

    @Override
    public void onDisable() {
        homeManager.saveAll();
    }

    public static Tweaks getInstance() {
        return instance;
    }

    public static HomeManager getHomeManager() {
        return homeManager;
    }

    public static NamespacedKey key(String key) {
        return new NamespacedKey(instance, key);
    }
}
