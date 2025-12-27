package com.scwe.model;

/**
 * Defines priority levels for tasks to influence scheduling order.
 */
public enum TaskPriority {
    LOW(1),
    MEDIUM(5),
    HIGH(10),
    CRITICAL(20);

    private final int value;

    TaskPriority(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }
}
