package com.criticalrange.exaltedmachinery.events;

import com.criticalrange.exaltedmachinery.core.MachineManager;
import com.criticalrange.exaltedmachinery.machines.generator.CoalGenerator;
import com.criticalrange.exaltedmachinery.machines.processing.ElectricFurnace;
import com.criticalrange.exaltedmachinery.network.cables.CopperCable;
import com.criticalrange.exaltedmachinery.blocks.MachineBlockEntity;
import com.criticalrange.exaltedmachinery.storage.MachineData;
import com.hypixel.hytale.server.core.event.events.ecs.PlaceBlockEvent;
import com.hypixel.hytale.server.core.event.events.ecs.BreakBlockEvent;
import com.hypixel.hytale.math.vector.Vector3i;
import com.hypixel.hytale.server.core.inventory.ItemStack;

import javax.annotation.Nullable;

/**
 * Handles block placement and breaking events for Exalted Machinery.
 *
 * When players place our custom blocks, we create block entities and register
 * corresponding machine logic. When they break blocks, we save state and remove machines.
 */
public class BlockEventHandler {

    /**
     * Called when a block is placed.
     *
     * @param event The block placement event
     */
    public static void onBlockPlace(PlaceBlockEvent event) {
        @Nullable ItemStack itemInHand = event.getItemInHand();
        if (itemInHand == null) {
            return;
        }

        // Get block ID from item
        String itemId = itemInHand.getItemId();
        if (itemId == null) {
            return;
        }

        // Get placement position
        Vector3i pos = event.getTargetBlock();
        int x = pos.x;
        int y = pos.y;
        int z = pos.z;

        System.out.println("[BlockEventHandler] Block placed: " + itemId + " at (" + x + ", " + y + ", " + z + ")");

        // Create and register appropriate machine with block entity
        if (itemId.equals("Coal_Generator")) {
            CoalGenerator generator = new CoalGenerator();
            MachineBlockEntity blockEntity = new MachineBlockEntity(generator, pos);
            MachineManager.getInstance().registerMachine(x, y, z, blockEntity);
            System.out.println("[BlockEventHandler] Registered Coal Generator with block entity");

        } else if (itemId.equals("Copper_Cable")) {
            CopperCable cable = new CopperCable(x, y, z);
            MachineManager.getInstance().registerCable(x, y, z, cable);
            System.out.println("[BlockEventHandler] Registered Copper Cable");

        } else if (itemId.equals("Electric_Furnace")) {
            ElectricFurnace furnace = new ElectricFurnace();
            MachineBlockEntity blockEntity = new MachineBlockEntity(furnace, pos);
            MachineManager.getInstance().registerMachine(x, y, z, blockEntity);
            System.out.println("[BlockEventHandler] Registered Electric Furnace with block entity");
        }
    }

    /**
     * Called when a block is broken.
     *
     * @param event The block break event
     */
    public static void onBlockBreak(BreakBlockEvent event) {
        // Get block position
        Vector3i pos = event.getTargetBlock();
        int x = pos.x;
        int y = pos.y;
        int z = pos.z;

        // Check if there's a machine or cable at this position
        MachineBlockEntity machineEntity = MachineManager.getInstance().getMachineBlockEntity(x, y, z);
        if (machineEntity != null) {
            System.out.println("[BlockEventHandler] Removing machine at (" + x + ", " + y + ", " + z + ")");

            // Save machine data before removal
            MachineData data = machineEntity.toData();
            MachineManager.getInstance().getStorage().save(pos, data);

            MachineManager.getInstance().removeMachine(x, y, z);
        } else {
            CopperCable cable = MachineManager.getInstance().getCable(x, y, z);
            if (cable != null) {
                System.out.println("[BlockEventHandler] Removing cable at (" + x + ", " + y + ", " + z + ")");
                MachineManager.getInstance().removeCable(x, y, z);
            }
        }
    }
}
