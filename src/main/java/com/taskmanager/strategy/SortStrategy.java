package com.taskmanager.strategy;

import com.taskmanager.domain.Task;

import java.util.Comparator;

/** Strategy interface: how tasks are ordered when listed. */
public interface SortStrategy {
    Comparator<Task> comparator();
    String getName();
}
