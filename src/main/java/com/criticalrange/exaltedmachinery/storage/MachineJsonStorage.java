package com.criticalrange.exaltedmachinery.storage;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.hypixel.hytale.math.vector.Vector3i;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class MachineJsonStorage implements MachineStorage {
    private final File dataFolder;
    private final Gson gson;
    private final Map<String, MachineData> cache;

    public MachineJsonStorage(File dataFolder) {
        this.dataFolder = new File(dataFolder, "machines");
        this.dataFolder.mkdirs();
        this.gson = new GsonBuilder().setPrettyPrinting().create();
        this.cache = new HashMap<>();
        loadAll();
    }

    @Override
    public MachineData load(Vector3i position) {
        String key = positionKey(position);
        return cache.getOrDefault(key, null);
    }

    @Override
    public void save(Vector3i position, MachineData data) {
        String key = positionKey(position);
        cache.put(key, data);

        File file = new File(dataFolder, key + ".json");
        try (FileWriter writer = new FileWriter(file)) {
            gson.toJson(data, writer);
        } catch (IOException e) {
            System.err.println("[MachineJsonStorage] Failed to save machine at " + key + ": " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void remove(Vector3i position) {
        String key = positionKey(position);
        cache.remove(key);

        File file = new File(dataFolder, key + ".json");
        if (file.exists()) {
            file.delete();
        }
    }

    private void loadAll() {
        File[] files = dataFolder.listFiles((dir, name) -> name.endsWith(".json"));
        if (files == null) return;

        for (File file : files) {
            try (FileReader reader = new FileReader(file)) {
                MachineData data = gson.fromJson(reader, MachineData.class);
                String key = file.getName().replace(".json", "");
                cache.put(key, data);
            } catch (IOException e) {
                System.err.println("[MachineJsonStorage] Failed to load machine file " + file.getName() + ": " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    private String positionKey(Vector3i position) {
        return position.x + "_" + position.y + "_" + position.z;
    }

    public void saveAll() {
        for (Map.Entry<String, MachineData> entry : cache.entrySet()) {
            File file = new File(dataFolder, entry.getKey() + ".json");
            try (FileWriter writer = new FileWriter(file)) {
                gson.toJson(entry.getValue(), writer);
            } catch (IOException e) {
                System.err.println("[MachineJsonStorage] Failed to save machine " + entry.getKey() + ": " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
}
