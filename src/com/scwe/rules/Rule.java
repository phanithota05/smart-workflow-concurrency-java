package com.scwe.rules;

import com.scwe.model.Task;
import java.util.Map;

/**
 * Functional interface for defining rules that determine if a task can execute.
 * Examples: Dependency checks, Time constraints, Resource availability.
 */
@FunctionalInterface
public interface Rule {
    /**
     * Evaluates whether the rule is satisfied for the given task.
     *
     * @param task     The task being evaluated.
     * @param allTasks A read-only view of all tasks in the workflow (to check
     *                 dependencies).
     * @return true if the rule is satisfied, false otherwise.
     */
    boolean evaluate(Task task, Map<String, Task> allTasks);
}
