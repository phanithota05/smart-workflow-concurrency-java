package com.scwe.model;

import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

/**
 * Holds data and state explicitly passed between tasks or available throughout
 * the workflow.
 * Uses ConcurrentHashMap to ensure thread safety during concurrent access.
 */
public class TaskContext {
    private final Map<String, Object> data = new ConcurrentHashMap<>();

    public void put(String key, Object value) {
        data.put(key, value);
    }

    public Object get(String key) {
        return data.get(key);
    }

    public boolean containsKey(String key) {
        return data.containsKey(key);
    }

    @Override
    public String toString() {
        return "TaskContext{" + "data=" + data + '}';
    }
}
