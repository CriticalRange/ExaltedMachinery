package com.criticalrange.exaltedmachinery.blockstate;

import com.criticalrange.exaltedmachinery.blockstate.impl.CoalGeneratorBlockState;
import com.criticalrange.exaltedmachinery.blockstate.impl.ElectricFurnaceBlockState;
import com.hypixel.hytale.server.core.universe.world.meta.BlockStateModule;
import com.hypixel.hytale.server.core.universe.world.meta.BlockStateRegistration;

/**
 * Registry for all Exalted Machinery custom BlockState types.
 *
 * Call registerAll() during plugin setup().
 */
public class MachineBlockStateRegistry {

    public static final String STATE_ID_COAL_GENERATOR = "coal_generator";
    public static final String STATE_ID_ELECTRIC_FURNACE = "electric_furnace";

    /**
     * Registers all custom BlockStates.
     */
    public static void registerAll() {
        try {
            BlockStateModule module = BlockStateModule.get();

            // Register Coal Generator
            module.registerBlockState(
                CoalGeneratorBlockState.class,
                STATE_ID_COAL_GENERATOR,
                CoalGeneratorBlockState.CODEC
            );

            // Register Electric Furnace
            module.registerBlockState(
                ElectricFurnaceBlockState.class,
                STATE_ID_ELECTRIC_FURNACE,
                ElectricFurnaceBlockState.CODEC
            );

            System.out.println("[ExaltedMachinery] Registered custom BlockState types");
        } catch (Exception e) {
            System.err.println("[ExaltedMachinery] Failed to register BlockState types: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Checks if a State ID is registered by this mod.
     */
    public static boolean isExaltedMachineryState(String stateId) {
        return STATE_ID_COAL_GENERATOR.equals(stateId) ||
               STATE_ID_ELECTRIC_FURNACE.equals(stateId);
    }
}
