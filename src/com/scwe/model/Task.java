package com.scwe.model;

import java.util.UUID;

/**
 * The fundamental unit of work in the workflow engine.
 * Abstract base class that holds identity, state, and priority.
 */
public abstract class Task {
    private final String id;
    private final String name;
    private final TaskPriority priority;
    private volatile TaskStatus status;
    private final java.util.List<com.scwe.rules.Rule> rules = new java.util.concurrent.CopyOnWriteArrayList<>();

    // Retry Logic fields
    private int maxRetries = 0;
    private int retryCount = 0;

    public Task(String name, TaskPriority priority) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.priority = priority;
        this.status = TaskStatus.PENDING;
    }

    public void setMaxRetries(int maxRetries) {
        this.maxRetries = maxRetries;
    }

    public int getMaxRetries() {
        return maxRetries;
    }

    public int getRetryCount() {
        return retryCount;
    }

    public void incrementRetryCount() {
        this.retryCount++;
    }

    public boolean canRetry() {
        return retryCount < maxRetries;
    }

    public void addRule(com.scwe.rules.Rule rule) {
        this.rules.add(rule);
    }

    public java.util.List<com.scwe.rules.Rule> getRules() {
        return rules;
    }

    // Functional core: The actual work to be performed
    public abstract void execute(TaskContext context) throws Exception;

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public TaskPriority getPriority() {
        return priority;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return String.format("Task[id=%s, name='%s', status=%s, priority=%s]",
                id, name, status, priority);
    }
}
