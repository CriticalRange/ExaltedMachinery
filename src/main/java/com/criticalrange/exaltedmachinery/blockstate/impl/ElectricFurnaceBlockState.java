package com.criticalrange.exaltedmachinery.blockstate.impl;

import com.criticalrange.exaltedmachinery.blockstate.MachineBlockState;
import com.hypixel.hytale.codec.ExtraInfo;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockType;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import org.bson.BsonValue;

import java.util.HashMap;
import java.util.Map;

/**
 * ElectricFurnaceBlockState - Consumes EM energy to smelt items.
 *
 * Features:
 * - Smelts ores and other cookable items using EM energy
 * - Faster and more efficient than vanilla furnaces
 * - Automatic output to output slots
 */
public class ElectricFurnaceBlockState extends MachineBlockState {

    protected int energyPerOperation = 500;
    protected int defaultProcessTime = 100; // 5 seconds at 20 TPS (vanilla is 200 ticks)

    // Current recipe being processed
    protected String currentInputItem;
    protected String currentOutputItem;
    protected int currentOutputQuantity = 1;

    // Smelting recipes: input item ID -> output item ID
    private static final Map<String, SmeltingRecipe> SMELTING_RECIPES = new HashMap<>();

    static {
        // Ores -> Ingots
        addRecipe("resource_ore_copper", "resource_ingot_copper");
        addRecipe("resource_ore_iron", "resource_ingot_iron");
        addRecipe("resource_ore_gold", "resource_ingot_gold");
        addRecipe("resource_ore_tin", "resource_ingot_tin");
        addRecipe("resource_ore_lead", "resource_ingot_lead");
        addRecipe("resource_ore_silver", "resource_ingot_silver");
        addRecipe("resource_ore_nickel", "resource_ingot_nickel");

        // Raw materials -> Smelted
        addRecipe("resource_raw_copper", "resource_ingot_copper");
        addRecipe("resource_raw_iron", "resource_ingot_iron");
        addRecipe("resource_raw_gold", "resource_ingot_gold");

        // Sand -> Glass
        addRecipe("resource_sand", "resource_glass");

        // Clay -> Brick
        addRecipe("resource_clay", "resource_brick");

        // Cobblestone -> Stone
        addRecipe("block_cobblestone", "block_stone");

        // Logs -> Charcoal (alternative fuel source)
        addRecipe("block_log_oak", "ingredient_charcoal");
        addRecipe("block_log_birch", "ingredient_charcoal");
        addRecipe("block_log_pine", "ingredient_charcoal");

        // Food items
        addRecipe("resource_meat_raw", "resource_meat_cooked");
        addRecipe("resource_fish_raw", "resource_fish_cooked");
        addRecipe("resource_chicken_raw", "resource_chicken_cooked");

        // Cactus -> Green Dye
        addRecipe("resource_cactus", "ingredient_dye_green");

        // Kelp -> Dried Kelp
        addRecipe("resource_kelp", "resource_kelp_dried");
    }

    private static void addRecipe(String input, String output) {
        SMELTING_RECIPES.put(input, new SmeltingRecipe(input, output, 1));
    }

    private static void addRecipe(String input, String output, int outputCount) {
        SMELTING_RECIPES.put(input, new SmeltingRecipe(input, output, outputCount));
    }

    @Override
    public String getMachineType() {
        return MACHINE_TYPE_ELECTRIC_FURNACE;
    }

    @Override
    public boolean initialize(BlockType blockType) {
        if (!super.initialize(blockType)) {
            return false;
        }

        maxProcessTime = defaultProcessTime;

        return true;
    }

    @Override
    public void tickMachine() {
        // If not processing, try to start a new recipe
        if (processTime <= 0) {
            if (tryStartSmelting()) {
                processingState = STATE_PROCESSING;
            } else {
                // Check why we can't process
                if (energyStorage.getEnergyStored() < energyPerOperation) {
                    processingState = STATE_NO_ENERGY;
                } else {
                    processingState = STATE_IDLE;
                }
            }
            return;
        }

        // Currently processing - consume energy and progress
        int energyToConsume = Math.max(1, energyPerOperation / defaultProcessTime);

        if (energyStorage.getEnergyStored() >= energyToConsume) {
            energyStorage.extractEnergy(energyToConsume, false);
            processTime--;

            if (processTime <= 0) {
                // Processing complete - move result to output
                completeSmelting();
                processingState = STATE_IDLE;
            } else {
                processingState = STATE_PROCESSING;
            }
        } else {
            processingState = STATE_NO_ENERGY;
        }
    }

    /**
     * Attempts to start smelting an item from the input slot.
     * @return true if smelting started
     */
    protected boolean tryStartSmelting() {
        if (!hasInputSlots()) {
            return false;
        }

        // Check energy availability
        if (energyStorage.getEnergyStored() < energyPerOperation) {
            return false;
        }

        // Check each input slot for a smeltable item
        for (int i = 0; i < inputSlotCount; i++) {
            int slotIndex = inputSlotStart + i;
            ItemStack inputStack = getSlot(slotIndex);

            if (inputStack == null || inputStack.isEmpty()) {
                continue;
            }

            String inputId = inputStack.getItemId();
            SmeltingRecipe recipe = SMELTING_RECIPES.get(inputId);

            if (recipe != null) {
                // Verify there's space in output
                if (canOutputFit(recipe.outputItem, recipe.outputCount)) {
                    // Start processing
                    currentInputItem = inputId;
                    currentOutputItem = recipe.outputItem;
                    currentOutputQuantity = recipe.outputCount;
                    processTime = defaultProcessTime;
                    maxProcessTime = defaultProcessTime;
                    markNeedsSave();
                    return true;
                }
            }
        }

        return false;
    }

    /**
     * Checks if the output slots can accommodate the result.
     */
    protected boolean canOutputFit(String itemId, int quantity) {
        if (!hasOutputSlots()) {
            return false;
        }

        for (int i = 0; i < outputSlotCount; i++) {
            int slotIndex = outputSlotStart + i;
            ItemStack existing = getSlot(slotIndex);

            if (existing == null || existing.isEmpty()) {
                return true; // Empty slot can fit
            }

            // Check if we can stack with existing
            if (existing.getItemId().equals(itemId)) {
                int newQuantity = existing.getQuantity() + quantity;
                if (newQuantity <= 64) { // Default max stack size
                    return true;
                }
            }
        }

        return false;
    }

    /**
     * Completes the current smelting operation.
     * Consumes input item and adds output to output slots.
     */
    protected void completeSmelting() {
        if (currentInputItem == null || currentOutputItem == null) {
            return;
        }

        // Consume one item from input slots
        for (int i = 0; i < inputSlotCount; i++) {
            int slotIndex = inputSlotStart + i;
            ItemStack inputStack = getSlot(slotIndex);

            if (inputStack != null && !inputStack.isEmpty()
                    && inputStack.getItemId().equals(currentInputItem)) {
                if (consumeItem(slotIndex)) {
                    break;
                }
            }
        }

        // Add output to output slots
        if (addToOutput(currentOutputItem, currentOutputQuantity)) {
            markNeedsSave();
        }

        // Clear current recipe
        currentInputItem = null;
        currentOutputItem = null;
        currentOutputQuantity = 1;
    }

    /**
     * Check if an item ID is smeltable.
     */
    public boolean isSmeltable(String itemId) {
        return SMELTING_RECIPES.containsKey(itemId);
    }

    /**
     * Get the smelting result for an item.
     */
    public SmeltingRecipe getRecipe(String itemId) {
        return SMELTING_RECIPES.get(itemId);
    }

    // ========================================================================
    // Getters for UI
    // ========================================================================

    public int getProcessTime() {
        return processTime;
    }

    public int getMaxProcessTime() {
        return maxProcessTime;
    }

    public float getProcessProgress() {
        return maxProcessTime > 0 ? (float) (maxProcessTime - processTime) / maxProcessTime : 0;
    }

    public boolean isProcessing() {
        return processTime > 0;
    }

    public String getCurrentInputItem() {
        return currentInputItem;
    }

    public String getCurrentOutputItem() {
        return currentOutputItem;
    }

    // ========================================================================
    // Codec
    // ========================================================================

    public static final BuilderCodec<ElectricFurnaceBlockState> CODEC = BuilderCodec.builder(
        ElectricFurnaceBlockState.class,
        ElectricFurnaceBlockState::new
    ).build();

    // ========================================================================
    // SmeltingRecipe Record
    // ========================================================================

    public record SmeltingRecipe(String inputItem, String outputItem, int outputCount) {}
}
