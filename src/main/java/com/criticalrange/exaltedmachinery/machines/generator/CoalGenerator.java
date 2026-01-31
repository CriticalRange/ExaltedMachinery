package com.criticalrange.exaltedmachinery.machines.generator;

import com.criticalrange.exaltedmachinery.config.EMConfig;
import com.criticalrange.exaltedmachinery.machines.base.MachineBase;

/**
 * Coal Generator - burns coal and charcoal to generate EM energy.
 * 
 * Features:
 * - Burns coal/charcoal from internal inventory
 * - Generates energy while burning
 * - Outputs energy to adjacent blocks
 * - Internal energy buffer
 */
public class CoalGenerator extends MachineBase {
    
    private int burnTime;           // Remaining burn time in ticks
    private int currentItemBurnTime; // Total burn time of current item
    
    /**
     * Creates a new Coal Generator with configured capacity and rates.
     */
    public CoalGenerator() {
        super(
            EMConfig.COAL_GENERATOR_BUFFER,     // Energy capacity
            0,                                   // Cannot receive energy (it's a generator)
            EMConfig.COAL_GENERATOR_OUTPUT       // Energy output rate
        );
        this.burnTime = 0;
        this.currentItemBurnTime = 0;
    }
    
    @Override
    public void tick() {
        boolean wasActive = isActive;
        
        // Check if we're currently burning
        if (isBurning()) {
            // Decrease burn time
            burnTime--;
            
            // Generate energy while burning
            int energyGenerated = energyStorage.modifyEnergyStored(EMConfig.COAL_GENERATOR_GENERATION);
            
            // Mark as active if we generated energy
            isActive = energyGenerated > 0;
            
            if (EMConfig.ENABLE_DEBUG_LOGGING) {
                System.out.println("[CoalGenerator] Burning - Generated " + energyGenerated + " EM. Buffer: " + 
                    getEnergyStored() + "/" + getMaxEnergyStored() + " EM. Burn time left: " + burnTime);
            }
        } else {
            isActive = false;
            
            // Try to start burning if we have fuel
            // TODO: Check inventory for fuel items in Phase 2 completion
            // For now, this is just the logic structure
        }
        
        // If active state changed, we may need to update visuals
        if (wasActive != isActive) {
            onActiveStateChanged();
        }
    }
    
    /**
     * Checks if the generator is currently burning fuel.
     * @return true if burn time > 0
     */
    public boolean isBurning() {
        return burnTime > 0;
    }
    
    /**
     * Starts burning a fuel item.
     * 
     * @param burnDuration Burn time in ticks (vanilla coal = 1600 ticks)
     */
    public void startBurning(int burnDuration) {
        this.burnTime = (int) (burnDuration * EMConfig.COAL_GENERATOR_FUEL_EFFICIENCY);
        this.currentItemBurnTime = this.burnTime;
    }
    
    /**
     * Gets the remaining burn time.
     * @return Burn time in ticks
     */
    public int getBurnTime() {
        return burnTime;
    }
    
    /**
     * Gets the total burn time of the current fuel item.
     * @return Total burn time in ticks
     */
    public int getCurrentItemBurnTime() {
        return currentItemBurnTime;
    }
    
    /**
     * Gets the burn progress as a percentage.
     * @return Value between 0.0 and 1.0
     */
    public double getBurnProgress() {
        if (currentItemBurnTime == 0) {
            return 0.0;
        }
        return 1.0 - ((double) burnTime / currentItemBurnTime);
    }
    
    /**
     * Called when the active state changes.
     * Used for updating block visuals, particles, sounds, etc.
     */
    protected void onActiveStateChanged() {
        // TODO: Update block state, spawn particles, play sounds
        if (EMConfig.ENABLE_DEBUG_LOGGING) {
            System.out.println("[CoalGenerator] Active state changed: " + isActive);
        }
    }
    
    /**
     * Checks if the generator can accept a fuel item.
     * @param fuelBurnTime The burn time of the fuel item
     * @return true if the item can be burned
     */
    public boolean canAcceptFuel(int fuelBurnTime) {
        // Can only accept fuel if not currently burning
        // and if we have space in the energy buffer
        return !isBurning() && getEnergyStored() < getMaxEnergyStored() && fuelBurnTime > 0;
    }
    
    @Override
    public boolean canReceive() {
        // Generators cannot receive energy
        return false;
    }
}
