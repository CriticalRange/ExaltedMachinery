package com.criticalrange.exaltedmachinery.energy;

/**
 * Default implementation of energy storage.
 * This class handles storing, receiving, and extracting energy with configurable capacity.
 */
public class EnergyStorageImpl implements IEnergyProvider, IEnergyReceiver {
    
    protected int energy;
    protected int capacity;
    protected int maxReceive;
    protected int maxExtract;
    
    /**
     * Creates a new energy storage with specified capacity and transfer rates.
     * 
     * @param capacity Maximum energy capacity in EM
     * @param maxTransfer Maximum energy transfer rate (both receive and extract) in EM/tick
     */
    public EnergyStorageImpl(int capacity, int maxTransfer) {
        this(capacity, maxTransfer, maxTransfer);
    }
    
    /**
     * Creates a new energy storage with specified capacity and separate transfer rates.
     * 
     * @param capacity Maximum energy capacity in EM
     * @param maxReceive Maximum energy receive rate in EM/tick
     * @param maxExtract Maximum energy extract rate in EM/tick
     */
    public EnergyStorageImpl(int capacity, int maxReceive, int maxExtract) {
        this.capacity = capacity;
        this.maxReceive = maxReceive;
        this.maxExtract = maxExtract;
        this.energy = 0;
    }
    
    @Override
    public int receiveEnergy(int maxReceive, boolean simulate) {
        if (!canReceive()) {
            return 0;
        }
        
        int energyReceived = Math.min(capacity - energy, Math.min(this.maxReceive, maxReceive));
        
        if (!simulate) {
            energy += energyReceived;
        }
        
        return energyReceived;
    }
    
    @Override
    public int extractEnergy(int maxExtract, boolean simulate) {
        if (!canExtract()) {
            return 0;
        }
        
        int energyExtracted = Math.min(energy, Math.min(this.maxExtract, maxExtract));
        
        if (!simulate) {
            energy -= energyExtracted;
        }
        
        return energyExtracted;
    }
    
    @Override
    public int getEnergyStored() {
        return energy;
    }
    
    @Override
    public int getMaxEnergyStored() {
        return capacity;
    }
    
    @Override
    public boolean canReceive() {
        return maxReceive > 0;
    }
    
    @Override
    public boolean canExtract() {
        return maxExtract > 0;
    }
    
    /**
     * Sets the current energy stored.
     * Used for loading from saved data.
     * 
     * @param energy Energy amount in EM
     */
    public void setEnergyStored(int energy) {
        this.energy = Math.max(0, Math.min(capacity, energy));
    }
    
    /**
     * Modifies the energy stored by a delta amount.
     * Useful for generators adding energy or machines consuming energy.
     * 
     * @param delta Amount to add (positive) or remove (negative)
     * @return The actual amount of energy changed
     */
    public int modifyEnergyStored(int delta) {
        int oldEnergy = energy;
        energy = Math.max(0, Math.min(capacity, energy + delta));
        return energy - oldEnergy;
    }
    
    /**
     * Gets the percentage of energy stored.
     * @return Value between 0.0 and 1.0
     */
    public double getEnergyPercentage() {
        return capacity > 0 ? (double) energy / capacity : 0.0;
    }
}
