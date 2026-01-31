package com.criticalrange.exaltedmachinery.storage;

import java.util.HashMap;
import java.util.Map;

public class MachineData {
    private String machineType;
    private String blockState;
    private int energy;
    private int maxEnergy;
    private boolean active;
    private Map<String, Object> customData;

    public MachineData() {
        this.customData = new HashMap<>();
    }

    public MachineData(String machineType, String blockState, int energy, int maxEnergy, boolean active) {
        this.machineType = machineType;
        this.blockState = blockState;
        this.energy = energy;
        this.maxEnergy = maxEnergy;
        this.active = active;
        this.customData = new HashMap<>();
    }

    public String getMachineType() {
        return machineType;
    }

    public void setMachineType(String machineType) {
        this.machineType = machineType;
    }

    public String getBlockState() {
        return blockState;
    }

    public void setBlockState(String blockState) {
        this.blockState = blockState;
    }

    public int getEnergy() {
        return energy;
    }

    public void setEnergy(int energy) {
        this.energy = energy;
    }

    public int getMaxEnergy() {
        return maxEnergy;
    }

    public void setMaxEnergy(int maxEnergy) {
        this.maxEnergy = maxEnergy;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public Map<String, Object> getCustomData() {
        return customData;
    }

    public void setCustomData(Map<String, Object> customData) {
        this.customData = customData;
    }

    public void setCustomDataValue(String key, Object value) {
        customData.put(key, value);
    }

    public Object getCustomDataValue(String key) {
        return customData.get(key);
    }

    public int getInt(String key, int defaultValue) {
        Object value = customData.get(key);
        if (value instanceof Integer) {
            return (Integer) value;
        }
        return defaultValue;
    }

    public void setInt(String key, int value) {
        customData.put(key, value);
    }
}
