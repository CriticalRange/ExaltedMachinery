package com.criticalrange.exaltedmachinery.blockstate;

import com.criticalrange.exaltedmachinery.energy.EnergyStorageImpl;
import com.criticalrange.exaltedmachinery.energy.IEnergyProvider;
import com.criticalrange.exaltedmachinery.energy.IEnergyReceiver;
import com.hypixel.hytale.codec.ExtraInfo;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockType;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.inventory.container.SimpleItemContainer;
import com.hypixel.hytale.server.core.universe.world.chunk.WorldChunk;
import com.hypixel.hytale.server.core.universe.world.meta.BlockState;
import org.bson.BsonDocument;
import org.bson.BsonInt32;
import org.bson.BsonValue;

/**
 * Base BlockState for all Exalted Machinery machines.
 * Provides energy storage, inventory management, and processing state.
 */
public abstract class MachineBlockState extends BlockState implements IEnergyProvider, IEnergyReceiver {

    // Machine type identifiers
    public static final String MACHINE_TYPE_COAL_GENERATOR = "coal_generator";
    public static final String MACHINE_TYPE_ELECTRIC_FURNACE = "electric_furnace";
    public static final String MACHINE_TYPE_MACERATOR = "macerator";
    public static final String MACHINE_TYPE_COMPRESSOR = "compressor";

    // Processing states
    public static final String STATE_IDLE = "idle";
    public static final String STATE_PROCESSING = "processing";
    public static final String STATE_NO_ENERGY = "no_energy";
    public static final String STATE_NO_FUEL = "no_fuel";

    // Core machine data
    protected EnergyStorageImpl energyStorage;
    protected SimpleItemContainer inventory;
    protected String processingState = STATE_IDLE;
    protected int processTime;
    protected int maxProcessTime;
    protected boolean isActive = true;

    // Configuration (loaded from JSON or defaults)
    protected int energyCapacity = 10000;
    protected int maxEnergyReceive = 500;
    protected int maxEnergyExtract = 1000;
    protected int inventorySize = 0;

    // Slot configuration
    protected int fuelSlot = -1;
    protected int inputSlotStart = -1;
    protected int inputSlotCount = 0;
    protected int outputSlotStart = -1;
    protected int outputSlotCount = 0;

    // ========================================================================
    // Abstract Methods - Must be implemented by subclasses
    // ========================================================================

    public abstract String getMachineType();

    public abstract void tickMachine();

    // ========================================================================
    // BlockState Implementation
    // ========================================================================

    @Override
    public boolean initialize(BlockType blockType) {
        if (!super.initialize(blockType)) {
            return false;
        }

        // Initialize energy storage
        energyStorage = new EnergyStorageImpl(energyCapacity, maxEnergyReceive, maxEnergyExtract);

        // Initialize inventory if configured
        if (inventorySize > 0) {
            inventory = new SimpleItemContainer((short) inventorySize);
        }

        return true;
    }

    // ========================================================================
    // Ticking System
    // ========================================================================

    public void tick() {
        if (!isActive) {
            return;
        }

        // Delegate to machine-specific logic
        tickMachine();
    }

    // ========================================================================
    // Energy Storage Implementation
    // ========================================================================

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
        return maxEnergyReceive > 0;
    }

    @Override
    public boolean canExtract() {
        return maxEnergyExtract > 0;
    }

    @Override
    public int receiveEnergy(int maxReceive, boolean simulate) {
        int received = energyStorage.receiveEnergy(maxReceive, simulate);
        if (received > 0 && !simulate) {
            markNeedsSave();
        }
        return received;
    }

    @Override
    public int extractEnergy(int maxExtract, boolean simulate) {
        int extracted = energyStorage.extractEnergy(maxExtract, simulate);
        if (extracted > 0 && !simulate) {
            markNeedsSave();
        }
        return extracted;
    }

    // ========================================================================
    // Inventory Helpers
    // ========================================================================

    public SimpleItemContainer getInventory() {
        return inventory;
    }

    public boolean hasFuelSlot() {
        return fuelSlot >= 0 && inventory != null;
    }

    public boolean hasInputSlots() {
        return inputSlotStart >= 0 && inputSlotCount > 0 && inventory != null;
    }

    public boolean hasOutputSlots() {
        return outputSlotStart >= 0 && outputSlotCount > 0 && inventory != null;
    }

    /**
     * Gets the ItemStack in a specific slot.
     * @param slotIndex The slot index
     * @return The ItemStack, or null if empty/invalid
     */
    public ItemStack getSlot(int slotIndex) {
        if (inventory == null || slotIndex < 0 || slotIndex >= inventorySize) {
            return null;
        }
        return inventory.getItemStack((short) slotIndex);
    }

    /**
     * Sets the ItemStack in a specific slot.
     * Uses a transaction to properly modify the inventory.
     * @param slotIndex The slot index
     * @param stack The ItemStack to set
     */
    public void setSlot(int slotIndex, ItemStack stack) {
        if (inventory == null || slotIndex < 0 || slotIndex >= inventorySize) {
            return;
        }
        // Use the transaction API to set the item
        var transaction = inventory.setItemStackForSlot((short) slotIndex, stack);
        if (transaction != null && transaction.succeeded()) {
            markNeedsSave();
        }
    }

    /**
     * Consumes one item from a slot.
     * @param slotIndex The slot index
     * @return true if an item was consumed
     */
    public boolean consumeItem(int slotIndex) {
        ItemStack stack = getSlot(slotIndex);
        if (stack == null || stack.isEmpty()) {
            return false;
        }

        int newQuantity = stack.getQuantity() - 1;
        if (newQuantity <= 0) {
            // Remove item from slot
            // Note: Proper implementation would use transactions
            setSlot(slotIndex, ItemStack.EMPTY);
        } else {
            // Reduce quantity
            setSlot(slotIndex, stack.withQuantity(newQuantity));
        }
        markNeedsSave();
        return true;
    }

    /**
     * Adds an item to an output slot.
     * @param itemId The item ID to add
     * @param quantity The quantity to add
     * @return true if the item was added
     */
    public boolean addToOutput(String itemId, int quantity) {
        if (!hasOutputSlots()) {
            return false;
        }

        // Try each output slot
        for (int i = 0; i < outputSlotCount; i++) {
            int slotIndex = outputSlotStart + i;
            ItemStack existing = getSlot(slotIndex);

            if (existing == null || existing.isEmpty()) {
                // Empty slot - add new item
                setSlot(slotIndex, new ItemStack(itemId, quantity));
                markNeedsSave();
                return true;
            }

            // Try to stack (simplified - proper implementation would check item types)
            if (existing.getItemId().equals(itemId)) {
                int newQuantity = existing.getQuantity() + quantity;
                int maxStack = 64; // Default max stack
                if (newQuantity <= maxStack) {
                    setSlot(slotIndex, existing.withQuantity(newQuantity));
                    markNeedsSave();
                    return true;
                }
            }
        }

        return false;
    }

    // ========================================================================
    // Getters
    // ========================================================================

    public String getProcessingState() {
        return processingState;
    }

    public void setProcessingState(String state) {
        this.processingState = state;
        markNeedsSave();
    }

    public float getProcessProgress() {
        return maxProcessTime > 0 ? (float) (maxProcessTime - processTime) / maxProcessTime : 0;
    }

    public boolean isProcessing() {
        return STATE_PROCESSING.equals(processingState);
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        this.isActive = active;
        markNeedsSave();
    }

    public EnergyStorageImpl getEnergyStorage() {
        return energyStorage;
    }

    // ========================================================================
    // Serialization
    // ========================================================================

    @Override
    public BsonDocument saveToDocument() {
        BsonDocument doc = super.saveToDocument();

        // Save energy
        doc.append("energy", new BsonInt32(energyStorage.getEnergyStored()));
        doc.append("maxEnergy", new BsonInt32(energyStorage.getMaxEnergyStored()));

        // Save processing state
        doc.append("processState", new org.bson.BsonString(processingState));
        doc.append("processTime", new BsonInt32(processTime));
        doc.append("maxProcessTime", new BsonInt32(maxProcessTime));
        doc.append("isActive", new org.bson.BsonBoolean(isActive));

        return doc;
    }

    // ========================================================================
    // Codec for serialization
    // ========================================================================

    public static final BuilderCodec<MachineBlockState> CODEC = BuilderCodec.abstractBuilder(
        MachineBlockState.class
    ).build();
}
