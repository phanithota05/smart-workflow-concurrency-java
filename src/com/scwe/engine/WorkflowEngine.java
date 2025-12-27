package com.scwe.engine;

import com.scwe.model.Task;
import com.scwe.model.TaskContext;
import com.scwe.model.TaskStatus;
import com.scwe.rules.Rule;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * The core engine that orchestrates task execution.
 * It maintains the interaction between the Task Queue, Rules, and the Thread
 * Pool.
 */
public class WorkflowEngine {
    private final Map<String, Task> taskRegistry = new ConcurrentHashMap<>();
    private final ExecutorService threadPool;
    private final TaskContext sharedContext;
    private volatile boolean running = true;

    public WorkflowEngine(int poolSize) {
        this.threadPool = Executors.newFixedThreadPool(poolSize);
        this.sharedContext = new TaskContext();
    }

    public void registerTask(Task task) {
        taskRegistry.put(task.getId(), task);
    }

    public void start() {
        // In a real-world scenario, this might be a scheduled poller or event-driven.
        // For this simulation, we'll use a simple poller thread.
        new Thread(this::pollTasks).start();
    }

    private void pollTasks() {
        while (running) {
            for (Task task : taskRegistry.values()) {
                if (task.getStatus() == TaskStatus.PENDING) {
                    if (canExecute(task)) {
                        task.setStatus(TaskStatus.READY);
                        threadPool.submit(new TaskExecutor(task, sharedContext));
                    }
                }
            }
            try {
                Thread.sleep(100); // Prevent tight loop
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private boolean canExecute(Task task) {
        for (Rule rule : task.getRules()) {
            if (!rule.evaluate(task, taskRegistry)) {
                return false;
            }
        }
        return true;
    }

    public void shutdown() {
        running = false;
        threadPool.shutdown();
        try {
            if (!threadPool.awaitTermination(5, TimeUnit.SECONDS)) {
                threadPool.shutdownNow();
            }
        } catch (InterruptedException e) {
            threadPool.shutdownNow();
        }
    }

    public Map<String, Task> getTaskRegistry() {
        return taskRegistry;
    }
}
