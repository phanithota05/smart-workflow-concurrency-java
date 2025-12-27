package com.scwe.engine;

import com.scwe.model.Task;
import com.scwe.model.TaskContext;
import com.scwe.model.TaskStatus;

/**
 * A Runnable wrapper that handles the actual execution logic of a Task.
 * It manages the state transitions (RUNNING -> COMPLETED/FAILED) and exception
 * handling.
 */
public class TaskExecutor implements Runnable {
    private final Task task;
    private final TaskContext context;

    public TaskExecutor(Task task, TaskContext context) {
        this.task = task;
        this.context = context;
    }

    @Override
    public void run() {
        try {
            task.setStatus(TaskStatus.RUNNING);
            System.out.println("[Executor] Starting task: " + task.getName());

            // Execute the user-defined logic
            task.execute(context);

            task.setStatus(TaskStatus.COMPLETED);
            System.out.println("[Executor] Completed task: " + task.getName());
        } catch (Exception e) {
            System.err.println("[Executor] Error in task: " + task.getName() + " -> " + e.getMessage());

            if (task.canRetry()) {
                task.incrementRetryCount();
                System.out.println("[Executor] Retrying task: " + task.getName() + " (Attempt " + task.getRetryCount()
                        + "/" + task.getMaxRetries() + ")");
                task.setStatus(TaskStatus.RETRYING);

                // Simple backoff simulation
                try {
                    Thread.sleep(500);
                } catch (InterruptedException ignored) {
                }

                // Reset status to READY/PENDING so the engine picks it up again?
                // Wait, if we set it to READY, the engine poll loop needs to handle checks.
                // Actually, if we just set it to PENDING, the engine loop (which checks
                // pending) will pick it up again.
                // But we must be careful not to create an infinite loop if we were inside the
                // engine's submit block.
                // The engine submits tasks that are PENDING + Ready.
                // To keep it simple for this managed runnable: we will rely on the Engine's
                // polling.
                // But the Engine polls, finds PENDING, submits.
                // So if we set it to PENDING here, the engine will eventually pick it up.

                task.setStatus(TaskStatus.PENDING);

            } else {
                task.setStatus(TaskStatus.FAILED);
                System.err.println("[Executor] Task failed permanently: " + task.getName());
            }
        }
    }
}
