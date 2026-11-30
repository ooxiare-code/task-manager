package com.taskmanager.domain;

import com.taskmanager.exception.DuplicateIdException;
import com.taskmanager.exception.NotFoundException;
import com.taskmanager.exception.TaskAlreadyDoneException;
import com.taskmanager.exception.TaskManagerException;
import com.taskmanager.strategy.ByDueDateSort;
import com.taskmanager.strategy.SortStrategy;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Aggregate root: holds projects and the currently selected sort strategy (the Strategy "context"). */
public class TaskManager {
    private final Map<String, Project> projects = new LinkedHashMap<>();
    private SortStrategy sortStrategy = new ByDueDateSort();

    public SortStrategy getSortStrategy() { return sortStrategy; }

    public void setSortStrategy(SortStrategy sortStrategy) {
        if (sortStrategy == null) {
            throw new IllegalArgumentException("sortStrategy must not be null");
        }
        this.sortStrategy = sortStrategy;
    }

    public void addProject(Project project) throws DuplicateIdException {
        if (projects.containsKey(project.getId())) {
            throw new DuplicateIdException("Project", project.getId());
        }
        projects.put(project.getId(), project);
    }

    public Project findProject(String id) throws NotFoundException {
        Project p = projects.get(id);
        if (p == null) throw new NotFoundException("Project", id);
        return p;
    }

    public List<Project> getProjects() { return new ArrayList<>(projects.values()); }

    public void addTask(String projectId, Task task) throws TaskManagerException {
        Project project = findProject(projectId);
        for (Project p : projects.values()) {
            if (p.findTask(task.getId()).isPresent()) {
                throw new DuplicateIdException("Task", task.getId());
            }
        }
        project.addTask(task);
    }

    public Task findTask(String taskId) throws NotFoundException {
        for (Project p : projects.values()) {
            var found = p.findTask(taskId);
            if (found.isPresent()) return found.get();
        }
        throw new NotFoundException("Task", taskId);
    }

    public void completeTask(String taskId, LocalDate today) throws NotFoundException, TaskAlreadyDoneException {
        findTask(taskId).complete(today);
    }

    /** Tasks of one project, ordered by the current strategy. */
    public List<Task> listTasks(String projectId) throws NotFoundException {
        return findProject(projectId).getTasks(sortStrategy);
    }

    public List<Task> getOverdueTasks(LocalDate today) {
        List<Task> result = new ArrayList<>();
        for (Project p : projects.values()) {
            for (Task t : p.getTasks(sortStrategy)) {
                if (t.isOverdue(today)) result.add(t);
            }
        }
        return result;
    }
}
