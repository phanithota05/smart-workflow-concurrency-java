package com.scwe.rules;

import com.scwe.model.Task;
import java.util.Map;
import java.util.function.Predicate;

/**
 * A flexible rule that creates a gate based on any generic condition (Lambda).
 * Useful for business logic (e.g., "Run only if it's past 5 PM").
 */
public class ConditionRule implements Rule {
    private final Predicate<Task> condition;

    public ConditionRule(Predicate<Task> condition) {
        this.condition = condition;
    }

    @Override
    public boolean evaluate(Task task, Map<String, Task> allTasks) {
        return condition.test(task);
    }
}
