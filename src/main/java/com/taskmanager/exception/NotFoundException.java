package com.taskmanager.exception;

public class NotFoundException extends TaskManagerException {
    public NotFoundException(String what, String id) {
        super(what + " not found: " + id);
    }
}
