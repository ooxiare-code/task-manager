package com.taskmanager.domain;

import com.taskmanager.exception.TaskAlreadyDoneException;

import java.time.LocalDate;
import java.util.Optional;

/** A task with no deadline. */
public class SimpleTask extends Task {
    public SimpleTask(String id, String title, Priority priority) {
        super(id, title, priority, false);
    }

    public SimpleTask(String id, String title, Priority priority, boolean done) {
        super(id, title, priority, done);
    }

    @Override
    public void complete(LocalDate today) throws TaskAlreadyDoneException {
        if (isDone()) throw new TaskAlreadyDoneException(getId());
        setDone(true);
    }

    @Override public String getType() { return "SIMPLE"; }
    @Override public String getDetail() { return ""; }
    @Override public Optional<LocalDate> getDueDate() { return Optional.empty(); }
}
