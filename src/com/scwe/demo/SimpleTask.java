package com.scwe.demo;

import com.scwe.model.Task;
import com.scwe.model.TaskContext;
import com.scwe.model.TaskPriority;

/**
 * A concrete task implementation that simulates work by sleeping.
 */
public class SimpleTask extends Task {
    private final int durationMs;
    private final boolean shouldFailOnce;

    public SimpleTask(String name, int durationMs, TaskPriority priority, boolean shouldFailOnce) {
        super(name, priority);
        this.durationMs = durationMs;
        this.shouldFailOnce = shouldFailOnce;
    }

    public SimpleTask(String name, int durationMs, TaskPriority priority) {
        this(name, durationMs, priority, false);
    }

    @Override
    public void execute(TaskContext context) throws Exception {
        System.out.println("   -> " + getName() + " is working...");
        Thread.sleep(durationMs);

        // Simulate failure for demo
        if (shouldFailOnce && getRetryCount() == 0) {
            throw new RuntimeException("Simulated Failure for " + getName());
        }

        // Simulate producing some output
        context.put(getName() + "_OUTPUT", "Result from " + getName());
    }
}
