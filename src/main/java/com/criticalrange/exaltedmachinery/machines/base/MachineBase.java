package com.criticalrange.exaltedmachinery.machines.base;

import com.criticalrange.exaltedmachinery.energy.EnergyStorageImpl;
import com.criticalrange.exaltedmachinery.energy.IEnergyProvider;
import com.criticalrange.exaltedmachinery.energy.IEnergyReceiver;

/**
 * Base class for all machines in Exalted Machinery.
 * Provides common functionality for energy storage and management.
 */
public abstract class MachineBase implements IEnergyProvider, IEnergyReceiver {
    
    protected final EnergyStorageImpl energyStorage;
    protected boolean isActive;
    
    /**
     * Creates a new machine with the specified energy capacity and transfer rates.
     * 
     * @param capacity Maximum energy storage in EM
     * @param maxReceive Maximum energy receive rate in EM/tick
     * @param maxExtract Maximum energy extract rate in EM/tick
     */
    public MachineBase(int capacity, int maxReceive, int maxExtract) {
        this.energyStorage = new EnergyStorageImpl(capacity, maxReceive, maxExtract);
        this.isActive = false;
    }
    
    /**
     * Called every tick to update the machine state.
     * Override this to implement machine-specific logic.
     */
    public abstract void tick();
    
    /**
     * Checks if the machine is currently active/running.
     * @return true if the machine is actively processing
     */
    public boolean isActive() {
        return isActive;
    }
    
    /**
     * Sets active state of machine.
     * @param active New active state
     */
    public void setActive(boolean active) {
        this.isActive = active;
    }

    /**
     * Gets the machine's current block state ("On" or "Off").
     * @return Current block state
     */
    public String getBlockState() {
        return isActive() ? "On" : "Off";
    }

    // IEnergyStorage implementation
    
    @Override
    public int getEnergyStored() {
        return energyStorage.getEnergyStored();
    }
    
    @Override
    public int getMaxEnergyStored() {
        return energyStorage.getMaxEnergyStored();
    }
    
    @Override
    public boolean canReceive() {
        return energyStorage.canReceive();
    }
    
    @Override
    public boolean canExtract() {
        return energyStorage.canExtract();
    }
    
    // IEnergyReceiver implementation
    
    @Override
    public int receiveEnergy(int maxReceive, boolean simulate) {
        return energyStorage.receiveEnergy(maxReceive, simulate);
    }
    
    // IEnergyProvider implementation
    
    @Override
    public int extractEnergy(int maxExtract, boolean simulate) {
        return energyStorage.extractEnergy(maxExtract, simulate);
    }
}
