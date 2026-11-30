package com.taskmanager.domain;

import com.taskmanager.strategy.SortStrategy;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** A project owns its tasks (composition: tasks only exist inside a project). */
public class Project {
    private final String id;
    private final String name;
    private final List<Task> tasks = new ArrayList<>();

    public Project(String id, String name) {
        if (id == null || id.isBlank() || id.contains("|")) {
            throw new IllegalArgumentException("invalid project id");
        }
        if (name == null || name.isBlank() || name.contains("|")) {
            throw new IllegalArgumentException("invalid project name");
        }
        this.id = id.trim();
        this.name = name.trim();
    }

    public String getId() { return id; }
    public String getName() { return name; }

    void addTask(Task task) { tasks.add(task); }

    public Optional<Task> findTask(String taskId) {
        return tasks.stream().filter(t -> t.getId().equals(taskId)).findFirst();
    }

    public List<Task> getTasks() { return List.copyOf(tasks); }

    /** Tasks ordered by the given strategy. */
    public List<Task> getTasks(SortStrategy strategy) {
        List<Task> sorted = new ArrayList<>(tasks);
        sorted.sort(strategy.comparator());
        return sorted;
    }

    @Override
    public String toString() { return id + " - " + name + " (" + tasks.size() + " tasks)"; }
}
