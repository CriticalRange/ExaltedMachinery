package com.criticalrange.exaltedmachinery.energy;

/**
 * Interface for objects that can store energy internally.
 * This is the base interface for all energy-related components.
 */
public interface IEnergyStorage {
    
    /**
     * Gets the current amount of energy stored.
     * @return Current energy in EM (Exalted Machinery Units)
     */
    int getEnergyStored();
    
    /**
     * Gets the maximum amount of energy that can be stored.
     * @return Maximum energy capacity in EM
     */
    int getMaxEnergyStored();
    
    /**
     * Checks if this storage can receive energy.
     * @return true if energy can be added
     */
    boolean canReceive();
    
    /**
     * Checks if this storage can provide energy.
     * @return true if energy can be extracted
     */
    boolean canExtract();
}
