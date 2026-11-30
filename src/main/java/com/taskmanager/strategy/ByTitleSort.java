package com.taskmanager.strategy;

import com.taskmanager.domain.Task;

import java.util.Comparator;

/** Alphabetical by title. */
public class ByTitleSort implements SortStrategy {
    @Override
    public Comparator<Task> comparator() {
        return (a, b) -> a.getTitle().compareToIgnoreCase(b.getTitle());
    }
    @Override public String getName() { return "Title"; }
}
