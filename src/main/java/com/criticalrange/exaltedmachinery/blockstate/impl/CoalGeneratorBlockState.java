package com.criticalrange.exaltedmachinery.blockstate.impl;

import com.criticalrange.exaltedmachinery.blockstate.MachineBlockState;
import com.hypixel.hytale.codec.ExtraInfo;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockType;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import org.bson.BsonValue;

/**
 * CoalGeneratorBlockState - Generates EM energy from solid fuel.
 *
 * Features:
 * - Burns coal, charcoal, and other solid fuels
 * - Produces EM energy stored in internal buffer
 * - Can extract energy via cables or adjacent machines
 */
public class CoalGeneratorBlockState extends MachineBlockState {

    protected int burnTime;
    protected int maxBurnTime = 200;        // Ticks per fuel item
    protected int energyProducedPerTick = 5; // EM per tick while burning

    // Known fuel item IDs
    private static final String[] FUELS = {
        "Ingredient_Charcoal",
        "Ingredient_Coal",
        "Ingredient_Tree_Sap",
        "coal",
        "charcoal"
    };

    @Override
    public String getMachineType() {
        return MACHINE_TYPE_COAL_GENERATOR;
    }

    @Override
    public boolean initialize(BlockType blockType) {
        if (!super.initialize(blockType)) {
            return false;
        }

        return true;
    }

    @Override
    public void tickMachine() {
        // If not burning and has energy storage space, try to consume fuel
        if (burnTime <= 0 && energyStorage.getEnergyStored() < energyStorage.getMaxEnergyStored()) {
            if (tryConsumeFuel()) {
                processingState = STATE_PROCESSING;
            } else {
                processingState = STATE_NO_FUEL;
            }
        }

        // Generate energy while burning
        if (burnTime > 0) {
            int produced = energyStorage.receiveEnergy(energyProducedPerTick, false);
            if (produced > 0) {
                markNeedsSave();
            }
            burnTime--;

            if (burnTime == 0) {
                processingState = STATE_IDLE;
            }
        }

        // Update processing state if energy is full
        if (burnTime <= 0 && energyStorage.getEnergyStored() >= energyStorage.getMaxEnergyStored()) {
            processingState = STATE_IDLE;
        }
    }

    /**
     * Attempts to consume a fuel item from the fuel slot.
     * @return true if fuel was consumed
     */
    protected boolean tryConsumeFuel() {
        if (!hasFuelSlot()) {
            return false;
        }

        ItemStack fuelStack = getSlot(fuelSlot);
        if (fuelStack == null || fuelStack.isEmpty()) {
            return false;
        }

        // Check if item is a fuel
        if (isFuel(fuelStack.getItemId())) {
            // Consume the fuel
            if (consumeItem(fuelSlot)) {
                burnTime = maxBurnTime;
                maxBurnTime = maxBurnTime;
                processingState = STATE_PROCESSING;
                markNeedsSave();
                return true;
            }
        }

        return false;
    }

    /**
     * Check if an item ID is a valid fuel.
     */
    protected boolean isFuel(String itemId) {
        if (itemId == null) {
            return false;
        }

        for (String fuel : FUELS) {
            if (itemId.contains(fuel) || fuel.contains(itemId)) {
                return true;
            }
        }
        return false;
    }

    // ========================================================================
    // Getters for UI
    // ========================================================================

    public int getBurnTime() {
        return burnTime;
    }

    public int getMaxBurnTime() {
        return maxBurnTime;
    }

    public float getBurnProgress() {
        return maxBurnTime > 0 ? (float) burnTime / maxBurnTime : 0;
    }

    public boolean isBurning() {
        return burnTime > 0;
    }

    // ========================================================================
    // Codec
    // ========================================================================

    public static final BuilderCodec<CoalGeneratorBlockState> CODEC = BuilderCodec.builder(
        CoalGeneratorBlockState.class,
        CoalGeneratorBlockState::new
    ).build();
}
