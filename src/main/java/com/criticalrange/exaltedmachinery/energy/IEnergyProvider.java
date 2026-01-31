package com.criticalrange.exaltedmachinery.energy;

/**
 * Interface for objects that can provide/output energy to other components.
 * Implemented by generators and energy storage devices.
 */
public interface IEnergyProvider extends IEnergyStorage {
    
    /**
     * Extracts energy from this provider.
     * 
     * @param maxExtract Maximum amount of energy to extract in EM
     * @param simulate If true, the extraction will only be simulated (no actual change)
     * @return Amount of energy that was (or would be) extracted in EM
     */
    int extractEnergy(int maxExtract, boolean simulate);
}
