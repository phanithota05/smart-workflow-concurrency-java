package com.scwe.model;

/**
 * Represents the various states a Task can be in during its lifecycle.
 */
public enum TaskStatus {
    PENDING,    // Task is created but not yet queued
    READY,      // Task conditions are met, ready to be picked up
    RUNNING,    // Task is currently executing
    COMPLETED,  // Task finished successfully
    FAILED,     // Task execution failed
    RETRYING    // Task failed but is waiting for a retry
}
