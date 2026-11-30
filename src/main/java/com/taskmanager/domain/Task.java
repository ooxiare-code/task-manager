package com.taskmanager.domain;

import java.time.LocalDate;
import java.util.Optional;

/** Abstract parent of all tasks. Fields are private; access is through methods. */
public abstract class Task implements Completable {
    private final String id;
    private final String title;
    private final Priority priority;
    private boolean done;

    protected Task(String id, String title, Priority priority, boolean done) {
        this.id = requireText(id, "id");
        this.title = requireText(title, "title");
        if (priority == null) {
            throw new IllegalArgumentException("priority must not be null");
        }
        this.priority = priority;
        this.done = done;
    }

    protected static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be empty");
        }
        if (value.contains("|")) {
            throw new IllegalArgumentException(field + " must not contain '|'");
        }
        return value.trim();
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public Priority getPriority() { return priority; }
    @Override public boolean isDone() { return done; }
    protected void setDone(boolean done) { this.done = done; }

    /** Polymorphic: each subtype decides what completing means. */
    @Override public abstract void complete(LocalDate today) throws com.taskmanager.exception.TaskAlreadyDoneException;

    public abstract String getType();
    public abstract String getDetail();
    public abstract Optional<LocalDate> getDueDate();

    public boolean isOverdue(LocalDate today) {
        return !done && getDueDate().map(d -> d.isBefore(today)).orElse(false);
    }

    @Override
    public String toString() {
        return String.format("[%s] %s \"%s\" %s %s%s", done ? "x" : " ", id, title, priority,
                getType(), getDetail().isEmpty() ? "" : " (" + getDetail() + ")");
    }
}
