package com.taskmanager.domain;

import com.taskmanager.exception.TaskAlreadyDoneException;

import java.time.LocalDate;
import java.util.Optional;

/** A task that must be finished by a due date. */
public class DeadlineTask extends Task {
    private final LocalDate dueDate;

    public DeadlineTask(String id, String title, Priority priority, LocalDate dueDate) {
        this(id, title, priority, dueDate, false);
    }

    public DeadlineTask(String id, String title, Priority priority, LocalDate dueDate, boolean done) {
        super(id, title, priority, done);
        if (dueDate == null) {
            throw new IllegalArgumentException("dueDate must not be null");
        }
        this.dueDate = dueDate;
    }

    @Override
    public void complete(LocalDate today) throws TaskAlreadyDoneException {
        if (isDone()) throw new TaskAlreadyDoneException(getId());
        setDone(true);
    }

    @Override public String getType() { return "DEADLINE"; }
    @Override public String getDetail() { return "due " + dueDate; }
    @Override public Optional<LocalDate> getDueDate() { return Optional.of(dueDate); }
}
