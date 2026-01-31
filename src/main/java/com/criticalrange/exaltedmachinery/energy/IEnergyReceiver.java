package com.criticalrange.exaltedmachinery.energy;

/**
 * Interface for objects that can receive/consume energy from other components.
 * Implemented by machines and energy storage devices.
 */
public interface IEnergyReceiver extends IEnergyStorage {
    
    /**
     * Receives energy into this receiver.
     * 
     * @param maxReceive Maximum amount of energy to receive in EM
     * @param simulate If true, the receive will only be simulated (no actual change)
     * @return Amount of energy that was (or would be) received in EM
     */
    int receiveEnergy(int maxReceive, boolean simulate);
}
