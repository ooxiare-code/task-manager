package com.taskmanager.exception;

/** Base checked exception for domain-rule violations. */
public class TaskManagerException extends Exception {
    public TaskManagerException(String message) {
        super(message);
    }
}
