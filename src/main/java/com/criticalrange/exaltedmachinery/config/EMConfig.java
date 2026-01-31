package com.criticalrange.exaltedmachinery.config;

/**
 * Configuration values for Exalted Machinery.
 * These values control energy generation, consumption, and transfer rates.
 */
public class EMConfig {
    
    // ===== CABLE CONFIGURATION =====
    
    /** Energy transfer rate for copper cables in EM/tick */
    public static int COPPER_CABLE_TRANSFER_RATE = 32;
    
    /** Energy loss per block for copper cables (0.0 = lossless) */
    public static double COPPER_CABLE_LOSS_PER_BLOCK = 0.0;
    
    /** Whether cable energy loss is enabled */
    public static boolean CABLE_LOSS_ENABLED = false;
    
    // ===== COAL GENERATOR CONFIGURATION =====
    
    /** Internal energy buffer capacity for coal generator in EM */
    public static int COAL_GENERATOR_BUFFER = 10000;
    
    /** Energy output rate for coal generator in EM/tick */
    public static int COAL_GENERATOR_OUTPUT = 20;
    
    /** Energy generation rate while burning fuel in EM/tick */
    public static int COAL_GENERATOR_GENERATION = 10;
    
    /** Fuel efficiency multiplier (1.0 = vanilla burn times) */
    public static double COAL_GENERATOR_FUEL_EFFICIENCY = 1.0;
    
    // ===== ELECTRIC FURNACE CONFIGURATION =====
    
    /** Internal energy buffer capacity for electric furnace in EM */
    public static int ELECTRIC_FURNACE_BUFFER = 5000;
    
    /** Energy consumption rate while smelting in EM/tick */
    public static int ELECTRIC_FURNACE_CONSUMPTION = 2;
    
    /** Speed multiplier for smelting (1.5 = 50% faster than vanilla) */
    public static double ELECTRIC_FURNACE_SPEED_MULTIPLIER = 1.5;
    
    // ===== GENERAL CONFIGURATION =====
    
    /** Enable debug logging for energy system */
    public static boolean ENABLE_DEBUG_LOGGING = false;
    
    /** Maximum cable network size before optimization kicks in */
    public static int MAX_CABLE_NETWORK_SIZE = 5000;
    
    /** Energy network update rate in ticks (1 = every tick) */
    public static int ENERGY_NETWORK_UPDATE_RATE = 1;
    
    /**
     * Loads configuration from file.
     * Currently uses hardcoded defaults.
     * TODO: Implement JSON/YAML config file loading
     */
    public static void load() {
        // For now, we'll use the default values above
        // In the future, this will load from config/exalted-machinery.json
    }
    
    /**
     * Reloads configuration from file.
     */
    public static void reload() {
        load();
    }
}
