package com.taskmanager.exception;

public class TaskAlreadyDoneException extends TaskManagerException {
    public TaskAlreadyDoneException(String taskId) {
        super("Task " + taskId + " is already completed.");
    }
}
