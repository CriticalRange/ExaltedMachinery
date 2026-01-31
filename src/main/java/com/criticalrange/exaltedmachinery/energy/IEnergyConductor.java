package com.criticalrange.exaltedmachinery.energy;

/**
 * Interface for objects that can transfer energy between components (cables).
 * Conductors act as both providers and receivers, passing energy through.
 */
public interface IEnergyConductor extends IEnergyProvider, IEnergyReceiver {
    
    /**
     * Gets the maximum energy transfer rate per tick.
     * @return Transfer rate in EM/tick
     */
    int getTransferRate();
    
    /**
     * Gets the energy loss per block distance (if configured).
     * @return Energy loss in EM per block, or 0 if lossless
     */
    default double getLossPerBlock() {
        return 0.0;
    }
    
    /**
     * Checks if this conductor can connect to another position.
     * Used for visual connection rendering and network pathfinding.
     * 
     * @param x Block X coordinate
     * @param y Block Y coordinate
     * @param z Block Z coordinate
     * @return true if can connect to the block at this position
     */
    boolean canConnectTo(int x, int y, int z);
}
