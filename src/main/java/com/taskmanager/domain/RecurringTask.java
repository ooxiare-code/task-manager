package com.taskmanager.domain;

import java.time.LocalDate;
import java.util.Optional;

/** A task that repeats: completing it moves the due date forward instead of finishing it. */
public class RecurringTask extends Task {
    private final int everyDays;
    private LocalDate nextDue;

    public RecurringTask(String id, String title, Priority priority, LocalDate nextDue, int everyDays) {
        super(id, title, priority, false);
        if (nextDue == null) {
            throw new IllegalArgumentException("nextDue must not be null");
        }
        if (everyDays <= 0) {
            throw new IllegalArgumentException("everyDays must be positive");
        }
        this.nextDue = nextDue;
        this.everyDays = everyDays;
    }

    public int getEveryDays() { return everyDays; }

    @Override
    public void complete(LocalDate today) {
        nextDue = nextDue.plusDays(everyDays); // never becomes "done"
    }

    @Override public String getType() { return "RECURRING"; }
    @Override public String getDetail() { return "every " + everyDays + " days, next " + nextDue; }
    @Override public Optional<LocalDate> getDueDate() { return Optional.of(nextDue); }
}
