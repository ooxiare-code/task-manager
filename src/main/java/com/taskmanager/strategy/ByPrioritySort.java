package com.taskmanager.strategy;

import com.taskmanager.domain.Task;

import java.util.Comparator;

/** HIGH priority first. */
public class ByPrioritySort implements SortStrategy {
    @Override
    public Comparator<Task> comparator() {
        return Comparator.comparing(Task::getPriority, Comparator.reverseOrder())
                .thenComparing(Task::getTitle, String.CASE_INSENSITIVE_ORDER);
    }
    @Override public String getName() { return "Priority"; }
}
