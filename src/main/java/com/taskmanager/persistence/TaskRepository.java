package com.taskmanager.persistence;

import com.taskmanager.domain.TaskManager;

import java.io.IOException;

/** Abstraction over where data is stored. */
public interface TaskRepository {
    void save(TaskManager manager) throws IOException;
    TaskManager load() throws IOException;
}
