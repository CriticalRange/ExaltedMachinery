package com.criticalrange.exaltedmachinery.storage;

import com.hypixel.hytale.math.vector.Vector3i;

public interface MachineStorage {
    MachineData load(Vector3i position);

    void save(Vector3i position, MachineData data);

    void remove(Vector3i position);
}
