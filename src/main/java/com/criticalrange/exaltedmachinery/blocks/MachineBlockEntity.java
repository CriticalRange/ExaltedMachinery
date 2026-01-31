package com.criticalrange.exaltedmachinery.blocks;

import com.criticalrange.exaltedmachinery.machines.base.MachineBase;
import com.criticalrange.exaltedmachinery.machines.base.CustomDataContainer;
import com.criticalrange.exaltedmachinery.storage.MachineData;
import com.hypixel.hytale.math.vector.Vector3i;

public class MachineBlockEntity {
    private final MachineBase machine;
    private final Vector3i position;
    private String currentBlockState;

    public MachineBlockEntity(MachineBase machine, Vector3i position) {
        this.machine = machine;
        this.position = position;
        this.currentBlockState = "Off";
    }

    public MachineBase getMachine() {
        return machine;
    }

    public Vector3i getPosition() {
        return position;
    }

    public int getBlockX() {
        return position.x;
    }

    public int getBlockY() {
        return position.y;
    }

    public int getBlockZ() {
        return position.z;
    }

    public String getCurrentBlockState() {
        return currentBlockState;
    }

    public void setCurrentBlockState(String state) {
        if (!currentBlockState.equals(state)) {
            currentBlockState = state;
        }
    }

    public MachineData toData() {
        MachineData data = new MachineData();
        data.setMachineType(machine.getClass().getSimpleName());
        data.setEnergy(machine.getEnergyStored());
        data.setMaxEnergy(machine.getMaxEnergyStored());
        data.setActive(machine.isActive());
        data.setBlockState(currentBlockState);

        if (machine instanceof CustomDataContainer) {
            CustomDataContainer container = (CustomDataContainer) machine;
            data.setCustomData(container.serializeCustomData());
        }

        return data;
    }

    public void fromData(MachineData data) {
        machine.setActive(data.isActive());
        setCurrentBlockState(data.getBlockState());
    }
}
