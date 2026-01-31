package com.criticalrange.exaltedmachinery.network.cables;

import com.criticalrange.exaltedmachinery.config.EMConfig;
import com.criticalrange.exaltedmachinery.energy.EnergyStorageImpl;
import com.criticalrange.exaltedmachinery.energy.IEnergyConductor;

/**
 * Copper Cable - transfers energy between machines and generators.
 * 
 * Features:
 * - Configurable transfer rate (default: 32 EM/tick)
 * - Optional energy loss over distance
 * - Connects to adjacent cables and machines
 * - No internal energy storage (passes through)
 */
public class CopperCable implements IEnergyConductor {
    
    // Position of this cable in the world
    private final int x, y, z;
    
    // Temporary buffer for passing energy through the cable
    // Cables don't store energy, they just transfer it
    private final EnergyStorageImpl buffer;
    
    /**
     * Creates a new Copper Cable at the specified position.
     * 
     * @param x Block X coordinate
     * @param y Block Y coordinate
     * @param z Block Z coordinate
     */
    public CopperCable(int x, int y, int z) {
        this.x = x;
        this.y = y;
        this.z = z;
        
        // Small buffer just for transfer mechanics
        this.buffer = new EnergyStorageImpl(
            EMConfig.COPPER_CABLE_TRANSFER_RATE,  // Max buffer = transfer rate
            EMConfig.COPPER_CABLE_TRANSFER_RATE,  // Max receive
            EMConfig.COPPER_CABLE_TRANSFER_RATE   // Max extract
        );
    }
    
    @Override
    public int getTransferRate() {
        return EMConfig.COPPER_CABLE_TRANSFER_RATE;
    }
    
    @Override
    public double getLossPerBlock() {
        return EMConfig.CABLE_LOSS_ENABLED ? EMConfig.COPPER_CABLE_LOSS_PER_BLOCK : 0.0;
    }
    
    @Override
    public boolean canConnectTo(int x, int y, int z) {
        // Calculate distance
        int dx = Math.abs(this.x - x);
        int dy = Math.abs(this.y - y);
        int dz = Math.abs(this.z - z);
        
        // Can only connect to adjacent blocks (manhattan distance = 1)
        int distance = dx + dy + dz;
        
        if (distance != 1) {
            return false;
        }
        
        // TODO: Check if the block at (x, y, z) is a machine, generator, or another cable
        // For now, we'll return true for adjacent blocks
        return true;
    }
    
    /**
     * Transfers energy through this cable.
     * Applies energy loss if configured.
     * 
     * @param energy Amount of energy to transfer in EM
     * @param distance Distance traveled in blocks
     * @return Actual amount of energy transferred after loss
     */
    public int transferEnergy(int energy, int distance) {
        if (energy <= 0) {
            return 0;
        }
        
        // Apply energy loss based on distance
        double loss = getLossPerBlock() * distance;
        int energyAfterLoss = Math.max(0, (int) (energy - loss));
        
        // Limit to transfer rate
        int transferred = Math.min(energyAfterLoss, getTransferRate());
        
        if (EMConfig.ENABLE_DEBUG_LOGGING && loss > 0) {
            System.out.println("[CopperCable] Transfer: " + energy + " EM over " + distance + 
                " blocks. Loss: " + loss + " EM. Final: " + transferred + " EM");
        }
        
        return transferred;
    }
    
    // IEnergyStorage implementation
    
    @Override
    public int getEnergyStored() {
        return buffer.getEnergyStored();
    }
    
    @Override
    public int getMaxEnergyStored() {
        return buffer.getMaxEnergyStored();
    }
    
    @Override
    public boolean canReceive() {
        return true;
    }
    
    @Override
    public boolean canExtract() {
        return true;
    }
    
    // IEnergyReceiver implementation
    
    @Override
    public int receiveEnergy(int maxReceive, boolean simulate) {
        return buffer.receiveEnergy(maxReceive, simulate);
    }
    
    // IEnergyProvider implementation
    
    @Override
    public int extractEnergy(int maxExtract, boolean simulate) {
        return buffer.extractEnergy(maxExtract, simulate);
    }
    
    /**
     * Gets the X coordinate of this cable.
     * @return X coordinate
     */
    public int getX() {
        return x;
    }
    
    /**
     * Gets the Y coordinate of this cable.
     * @return Y coordinate
     */
    public int getY() {
        return y;
    }
    
    /**
     * Gets the Z coordinate of this cable.
     * @return Z coordinate
     */
    public int getZ() {
        return z;
    }
    
    /**
     * Checks if this cable is at the specified position.
     * 
     * @param x X coordinate to check
     * @param y Y coordinate to check
     * @param z Z coordinate to check
     * @return true if this cable is at the given position
     */
    public boolean isAt(int x, int y, int z) {
        return this.x == x && this.y == y && this.z == z;
    }
}
