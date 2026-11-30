package com.taskmanager.exception;

public class DuplicateIdException extends TaskManagerException {
    public DuplicateIdException(String what, String id) {
        super(what + " id already exists: " + id);
    }
}
