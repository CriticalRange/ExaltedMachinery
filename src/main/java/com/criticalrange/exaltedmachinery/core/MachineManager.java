package com.criticalrange.exaltedmachinery.core;

import com.criticalrange.exaltedmachinery.machines.base.MachineBase;
import com.criticalrange.exaltedmachinery.machines.generator.CoalGenerator;
import com.criticalrange.exaltedmachinery.machines.processing.ElectricFurnace;
import com.criticalrange.exaltedmachinery.network.cables.CopperCable;
import com.criticalrange.exaltedmachinery.blocks.MachineBlockEntity;
import com.criticalrange.exaltedmachinery.storage.MachineStorage;
import com.criticalrange.exaltedmachinery.storage.MachineJsonStorage;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.hypixel.hytale.math.vector.Vector3i;

import java.io.File;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Manages all machines, cables, and energy networks in the world.
 * Handles ticking, energy distribution, and data persistence.
 */
public class MachineManager {

    private static MachineManager instance;
    private final MachineStorage storage;

    // Track all machines by position (now using MachineBlockEntity)
    private final Map<String, MachineBlockEntity> machines = new ConcurrentHashMap<>();
    private final Map<String, CopperCable> cables = new ConcurrentHashMap<>();

    // Track generators and consumers separately for efficiency
    private final Set<String> generators = ConcurrentHashMap.newKeySet();
    private final Set<String> consumers = ConcurrentHashMap.newKeySet();

    private long tickCount = 0;

    private MachineManager(JavaPluginInit pluginInit) {
        // Initialize storage in plugin's data folder
        // Note: Using current working directory as fallback if plugin directory not available
        File dataFolder = new File("data");
        this.storage = new MachineJsonStorage(dataFolder);
    }

    public static MachineManager getInstance() {
        return instance;
    }

    public static void initialize(JavaPluginInit pluginInit) {
        if (instance == null) {
            instance = new MachineManager(pluginInit);
        }
    }

    public MachineStorage getStorage() {
        return storage;
    }

    /**
     * Registers a machine at a specific position.
     *
     * @param x X coordinate
     * @param y Y coordinate
     * @param z Z coordinate
     * @param blockEntity Machine block entity to register
     */
    public void registerMachine(int x, int y, int z, MachineBlockEntity blockEntity) {
        String key = posKey(x, y, z);
        machines.put(key, blockEntity);

        // Track as generator or consumer
        MachineBase machine = blockEntity.getMachine();
        if (machine instanceof CoalGenerator) {
            generators.add(key);
        } else if (machine instanceof ElectricFurnace) {
            consumers.add(key);
        }

        // Load saved data if exists
        int[] coords = {x, y, z};
        Vector3i pos = new Vector3i(coords[0], coords[1], coords[2]);
        com.criticalrange.exaltedmachinery.storage.MachineData savedData = storage.load(pos);
        if (savedData != null) {
            blockEntity.fromData(savedData);
            System.out.println("[MachineManager] Loaded saved data for " + machine.getClass().getSimpleName() + " at " + key);
        }

        System.out.println("[MachineManager] Registered " + machine.getClass().getSimpleName() + " at " + key);
    }
    
    /**
     * Registers a cable at a specific position.
     *
     * @param x X coordinate
     * @param y Y coordinate
     * @param z Z coordinate
     * @param cable Cable to register
     */
    public void registerCable(int x, int y, int z, CopperCable cable) {
        String key = posKey(x, y, z);
        cables.put(key, cable);
        System.out.println("[MachineManager] Registered Cable at " + key);
    }
    
    /**
     * Removes a machine at a specific position.
     */
    public void removeMachine(int x, int y, int z) {
        String key = posKey(x, y, z);
        machines.remove(key);
        generators.remove(key);
        consumers.remove(key);
        System.out.println("[MachineManager] Removed machine at " + key);
    }
    
    /**
     * Removes a cable at a specific position.
     */
    public void removeCable(int x, int y, int z) {
        String key = posKey(x, y, z);
        cables.remove(key);
        System.out.println("[MachineManager] Removed cable at " + key);
    }
    
    /**
     * Gets a machine block entity at a specific position.
     */
    public MachineBlockEntity getMachineBlockEntity(int x, int y, int z) {
        return machines.get(posKey(x, y, z));
    }

    /**
     * Gets a machine at a specific position (legacy compatibility).
     */
    public MachineBase getMachine(int x, int y, int z) {
        MachineBlockEntity entity = machines.get(posKey(x, y, z));
        return entity != null ? entity.getMachine() : null;
    }
    
    /**
     * Gets a cable at a specific position.
     */
    public CopperCable getCable(int x, int y, int z) {
        return cables.get(posKey(x, y, z));
    }
    
    /**
     * Ticks all machines and handles energy distribution.
     * Should be called every game tick (20 times per second).
     */
    public void tick() {
        tickCount++;

        // Tick all machines
        for (MachineBlockEntity entity : machines.values()) {
            MachineBase machine = entity.getMachine();
            machine.tick();

            // Update block state based on machine activity
            if (machine.isActive()) {
                entity.setCurrentBlockState("On");
            } else {
                entity.setCurrentBlockState("Off");
            }
        }

        // Handle energy distribution
        distributeEnergy();

        // Print status every 20 ticks (once per second)
        if (tickCount % 20 == 0) {
            printStatus();
        }

        // Save data every 100 ticks (5 seconds)
        if (tickCount % 100 == 0) {
            saveAllMachines();
        }
    }

    /**
     * Saves all machine data to storage.
     */
    public void saveAllMachines() {
        for (Map.Entry<String, MachineBlockEntity> entry : machines.entrySet()) {
            String key = entry.getKey();
            MachineBlockEntity entity = entry.getValue();
            com.criticalrange.exaltedmachinery.storage.MachineData data = entity.toData();
            int[] coords = parseKey(key);
            Vector3i pos = new Vector3i(coords[0], coords[1], coords[2]);
            storage.save(pos, data);
        }
    }
    
    /**
     * Distributes energy from generators to consumers through cables.
     */
    private void distributeEnergy() {
        // For each generator, try to output energy
        for (String genKey : generators) {
            MachineBlockEntity entity = machines.get(genKey);
            if (entity == null) {
                continue;
            }
            MachineBase generator = entity.getMachine();
            if (!generator.canExtract()) {
                continue;
            }

            // Extract energy from generator
            int available = generator.extractEnergy(32, false);
            if (available <= 0) {
                continue;
            }

            // Find adjacent cables and pass energy through them
            int[] pos = parseKey(genKey);
            distributeToAdjacent(pos[0], pos[1], pos[2], available);
        }
    }
    
    /**
     * Distributes energy to adjacent blocks (cables or machines).
     */
    private void distributeToAdjacent(int x, int y, int z, int energy) {
        if (energy <= 0) return;
        
        // Check all 6 adjacent positions
        int[][] offsets = {{1,0,0}, {-1,0,0}, {0,1,0}, {0,-1,0}, {0,0,1}, {0,0,-1}};
        
        for (int[] offset : offsets) {
            int nx = x + offset[0];
            int ny = y + offset[1];
            int nz = z + offset[2];
            
            // Check if there's a cable
            CopperCable cable = getCable(nx, ny, nz);
            if (cable != null && cable.canReceive()) {
                int transferred = cable.receiveEnergy(energy, false);
                if (transferred > 0) {
                    energy -= transferred;
                    // Continue distributing from the cable
                    distributeFromCable(cable, transferred);
                }
            }
            
            // Check if there's a machine that can receive
            MachineBase machine = getMachine(nx, ny, nz);
            if (machine != null && machine.canReceive()) {
                int transferred = machine.receiveEnergy(energy, false);
                if (transferred > 0) {
                    energy -= transferred;
                }
            }
            
            if (energy <= 0) break;
        }
    }
    
    /**
     * Distributes energy from a cable to adjacent consumers.
     */
    private void distributeFromCable(CopperCable cable, int energy) {
        if (energy <= 0) return;
        
        int x = cable.getX();
        int y = cable.getY();
        int z = cable.getZ();
        
        // Check all 6 adjacent positions
        int[][] offsets = {{1,0,0}, {-1,0,0}, {0,1,0}, {0,-1,0}, {0,0,1}, {0,0,-1}};
        
        for (int[] offset : offsets) {
            int nx = x + offset[0];
            int ny = y + offset[1];
            int nz = z + offset[2];
            
            // Check if there's a machine that can receive
            MachineBase machine = getMachine(nx, ny, nz);
            if (machine != null && machine.canReceive()) {
                int available = cable.extractEnergy(energy, false);
                if (available > 0) {
                    int transferred = machine.receiveEnergy(available, false);
                    energy -= transferred;
                }
            }
            
            if (energy <= 0) break;
        }
    }
    
    /**
     * Prints status of all machines.
     */
    private void printStatus() {
        if (machines.isEmpty() && cables.isEmpty()) {
            return;
        }

        System.out.println("\n[MachineManager] Tick " + tickCount + " Status:");
        System.out.println("  Machines: " + machines.size() + ", Cables: " + cables.size());

        for (Map.Entry<String, MachineBlockEntity> entry : machines.entrySet()) {
            MachineBlockEntity entity = entry.getValue();
            MachineBase machine = entity.getMachine();
            System.out.println("    " + entry.getKey() + " [" + machine.getClass().getSimpleName() + "] " +
                "Energy: " + machine.getEnergyStored() + "/" + machine.getMaxEnergyStored() + " EM, " +
                "Active: " + machine.isActive() + ", State: " + entity.getCurrentBlockState());
        }
    }
    
    /**
     * Gets total number of machines.
     */
    public int getMachineCount() {
        return machines.size();
    }
    
    /**
     * Gets total number of cables.
     */
    public int getCableCount() {
        return cables.size();
    }
    
    /**
     * Clears all machines and cables.
     */
    public void clear() {
        machines.clear();
        cables.clear();
        generators.clear();
        consumers.clear();
        System.out.println("[MachineManager] Cleared all machines and cables");
    }
    
    /**
     * Creates a position key from coordinates.
     */
    private String posKey(int x, int y, int z) {
        return x + "," + y + "," + z;
    }
    
    /**
     * Parses a position key into coordinates.
     */
    private int[] parseKey(String key) {
        String[] parts = key.split(",");
        return new int[]{
            Integer.parseInt(parts[0]),
            Integer.parseInt(parts[1]),
            Integer.parseInt(parts[2])
        };
    }
}
