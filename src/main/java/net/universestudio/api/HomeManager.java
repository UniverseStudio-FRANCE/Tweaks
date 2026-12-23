package net.universestudio.api;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.universestudio.Tweaks;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public final class HomeManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    public final ConcurrentHashMap<UUID, List<Home>> homesCache = new ConcurrentHashMap<>();
    public final String folderPath;

    public HomeManager() {
        this.folderPath = "plugins/%s/homes".formatted(Tweaks.getInstance().getName());
    }

    public HomeManager init() {
        try {
            Files.createDirectories(Path.of(this.folderPath));
        }
        catch (IOException _) { /* ignored */ }

        return this;
    }

    public void load(UUID playerId) {
        Path file = Path.of(this.folderPath, "%s.json".formatted(playerId));
        List<Home> homes = new ArrayList<>();

        if (Files.exists(file)) {
            try (Reader reader = Files.newBufferedReader(file)) {
                Home[] raw = GSON.fromJson(reader, Home[].class);
                if (raw != null) {
                    homes.addAll(Arrays.stream(raw).toList());
                }
            }
            catch (IOException _) { /* ignored */ }
        }

        this.homesCache.put(playerId, homes);
    }

    public void unload(UUID playerId) {
        save(playerId);
        this.homesCache.remove(playerId);
    }

    public void saveAll() {
        for(Map.Entry<UUID, List<Home>> entry : this.homesCache.entrySet()) {
            try {
                Files.createDirectories(Path.of(this.folderPath));
                Path file = Path.of(this.folderPath, "%s.json".formatted(entry.getKey()));

                String json = GSON.toJson(entry.getValue());
                Files.writeString(file, json);
            }
            catch (IOException _) { /* ignored */ }
        }
    }

    public void save(UUID playerId) {
        Path file = Path.of(this.folderPath, "%s.json".formatted(playerId));

        // Snapshot because the player scanned chunks could change while we save it
        ArrayList<Home> snapshot = new ArrayList<>(this.homesCache.get(playerId));

        Tweaks plugin = Tweaks.getInstance();
        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> {
            try {
                Files.createDirectories(Path.of(this.folderPath));
                String json = GSON.toJson(snapshot);
                Files.writeString(file, json);
            }
            catch (IOException _) { /* ignored */ }
        });
    }

    public void addHome(UUID playerId, Home chunkData) {
        if (homesCache.containsKey(playerId)) {
            List<Home> stored = new ArrayList<>(this.homesCache.get(playerId));
            stored.add(chunkData);

            this.homesCache.replace(playerId, stored);
        }
        else {
            this.homesCache.put(playerId, List.of(chunkData));
        }

        this.save(playerId);
    }

    public void removeHome(UUID playerId, String home) {
        if (homesCache.containsKey(playerId)) {
            List<Home> stored = new ArrayList<>(this.homesCache.get(playerId))
                .stream()
                .filter(item -> !Objects.equals(item.name(), home))
                .toList();

            this.homesCache.replace(playerId, stored);
            this.save(playerId);
        }
    }
}
