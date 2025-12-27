package com.scwe.rules;

import com.scwe.model.Task;
import com.scwe.model.TaskStatus;
import java.util.List;
import java.util.Map;

/**
 * A rule that prevents a task from running until all its dependencies are
 * COMPLETED.
 */
public class DependencyRule implements Rule {
    private final List<String> requiredTaskIds;

    public DependencyRule(List<String> requiredTaskIds) {
        this.requiredTaskIds = requiredTaskIds;
    }

    @Override
    public boolean evaluate(Task task, Map<String, Task> allTasks) {
        for (String dependencyId : requiredTaskIds) {
            Task dependency = allTasks.get(dependencyId);
            // If dependency doesn't exist or isn't finished, rule fails
            if (dependency == null || dependency.getStatus() != TaskStatus.COMPLETED) {
                return false;
            }
        }
        return true; // All dependencies are COMPLETED
    }
}
