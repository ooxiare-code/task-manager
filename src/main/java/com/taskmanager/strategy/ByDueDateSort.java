package com.taskmanager.strategy;

import com.taskmanager.domain.Task;

import java.time.LocalDate;
import java.util.Comparator;

/** Earliest due date first; tasks without a date go last. */
public class ByDueDateSort implements SortStrategy {
    @Override
    public Comparator<Task> comparator() {
        return Comparator.comparing((Task t) -> t.getDueDate().orElse(LocalDate.MAX))
                .thenComparing(Task::getTitle, String.CASE_INSENSITIVE_ORDER);
    }
    @Override public String getName() { return "Due date"; }
}
