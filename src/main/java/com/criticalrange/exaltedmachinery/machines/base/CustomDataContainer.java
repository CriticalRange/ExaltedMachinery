package com.criticalrange.exaltedmachinery.machines.base;

import java.util.Map;

public interface CustomDataContainer {
    Map<String, Object> serializeCustomData();

    void deserializeCustomData(Map<String, Object> data);
}
