package com.criticalrange.exaltedmachinery.machines.processing;

import com.criticalrange.exaltedmachinery.config.EMConfig;
import com.criticalrange.exaltedmachinery.machines.base.MachineBase;

/**
 * Electric Furnace - smelts items using EM energy instead of fuel.
 * 
 * Features:
 * - Processes all vanilla furnace recipes
 * - Faster than vanilla furnace (configurable speed multiplier)
 * - Consumes energy per tick while smelting
 * - Internal energy buffer
 */
public class ElectricFurnace extends MachineBase {
    
    private int processTime;      // Current processing time in ticks
    private int maxProcessTime;   // Total time needed for current recipe
    
    // Vanilla furnace takes 200 ticks (10 seconds) to smelt
    private static final int VANILLA_SMELT_TIME = 200;
    
    /**
     * Creates a new Electric Furnace with configured capacity and rates.
     */
    public ElectricFurnace() {
        super(
            EMConfig.ELECTRIC_FURNACE_BUFFER,      // Energy capacity
            32,                                     // Energy input rate (can accept from cables)
            0                                       // Cannot output energy (it's a consumer)
        );
        this.processTime = 0;
        this.maxProcessTime = 0;
    }
    
    @Override
    public void tick() {
        boolean wasActive = isActive;
        
        // Check if we're currently processing
        if (isProcessing()) {
            // Check if we have enough energy to continue
            if (hasEnoughEnergy()) {
                // Consume energy
                int energyConsumed = energyStorage.modifyEnergyStored(-EMConfig.ELECTRIC_FURNACE_CONSUMPTION);
                
                // Increase process time
                processTime++;
                isActive = true;
                
                if (EMConfig.ENABLE_DEBUG_LOGGING) {
                    System.out.println("[ElectricFurnace] Processing - Consumed " + Math.abs(energyConsumed) + 
                        " EM. Progress: " + processTime + "/" + maxProcessTime + 
                        " (" + String.format("%.1f%%", getProcessProgress() * 100) + ")");
                }
                
                // Check if processing is complete
                if (processTime >= maxProcessTime) {
                    completeProcessing();
                }
            } else {
                // Not enough energy, pause processing
                isActive = false;
                
                if (EMConfig.ENABLE_DEBUG_LOGGING) {
                    System.out.println("[ElectricFurnace] Paused - Not enough energy. Buffer: " + 
                        getEnergyStored() + "/" + getMaxEnergyStored() + " EM");
                }
            }
        } else {
            isActive = false;
            
            // Try to start processing if we have an item
            // TODO: Check inventory for smeltable items in Phase 2 completion
        }
        
        // If active state changed, update visuals
        if (wasActive != isActive) {
            onActiveStateChanged();
        }
    }
    
    /**
     * Checks if the furnace is currently processing an item.
     * @return true if actively smelting
     */
    public boolean isProcessing() {
        return maxProcessTime > 0 && processTime < maxProcessTime;
    }
    
    /**
     * Checks if the furnace has enough energy to continue processing.
     * @return true if energy >= consumption rate
     */
    public boolean hasEnoughEnergy() {
        return getEnergyStored() >= EMConfig.ELECTRIC_FURNACE_CONSUMPTION;
    }
    
    /**
     * Starts processing a new recipe.
     * 
     * @param baseProcessTime Base processing time (usually VANILLA_SMELT_TIME)
     */
    public void startProcessing(int baseProcessTime) {
        // Apply speed multiplier (faster than vanilla)
        this.maxProcessTime = (int) (baseProcessTime / EMConfig.ELECTRIC_FURNACE_SPEED_MULTIPLIER);
        this.processTime = 0;
        
        if (EMConfig.ENABLE_DEBUG_LOGGING) {
            System.out.println("[ElectricFurnace] Started processing. Time needed: " + maxProcessTime + " ticks");
        }
    }
    
    /**
     * Starts processing with vanilla smelt time.
     */
    public void startProcessing() {
        startProcessing(VANILLA_SMELT_TIME);
    }
    
    /**
     * Completes the current processing operation.
     * Moves the output to the output slot.
     */
    private void completeProcessing() {
        // TODO: Move smelted item to output slot
        processTime = 0;
        maxProcessTime = 0;
        isActive = false;
        
        if (EMConfig.ENABLE_DEBUG_LOGGING) {
            System.out.println("[ElectricFurnace] Processing complete!");
        }
    }
    
    /**
     * Gets the current processing time.
     * @return Process time in ticks
     */
    public int getProcessTime() {
        return processTime;
    }
    
    /**
     * Gets the maximum processing time for the current recipe.
     * @return Max process time in ticks
     */
    public int getMaxProcessTime() {
        return maxProcessTime;
    }
    
    /**
     * Gets the processing progress as a percentage.
     * @return Value between 0.0 and 1.0
     */
    public double getProcessProgress() {
        if (maxProcessTime == 0) {
            return 0.0;
        }
        return (double) processTime / maxProcessTime;
    }
    
    /**
     * Cancels the current processing operation.
     * Used when the input item is removed.
     */
    public void cancelProcessing() {
        processTime = 0;
        maxProcessTime = 0;
        isActive = false;
    }
    
    /**
     * Called when the active state changes.
     * Used for updating block visuals, particles, sounds, etc.
     */
    protected void onActiveStateChanged() {
        // TODO: Update block state, spawn particles, play sounds
        if (EMConfig.ENABLE_DEBUG_LOGGING) {
            System.out.println("[ElectricFurnace] Active state changed: " + isActive);
        }
    }
    
    /**
     * Checks if the furnace can start processing an item.
     * @return true if has enough energy and not currently processing
     */
    public boolean canStartProcessing() {
        return !isProcessing() && hasEnoughEnergy();
    }
    
    @Override
    public boolean canExtract() {
        // Furnaces cannot provide energy
        return false;
    }
}
