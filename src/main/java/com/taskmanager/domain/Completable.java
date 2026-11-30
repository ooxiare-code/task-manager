package com.taskmanager.domain;

import com.taskmanager.exception.TaskAlreadyDoneException;

import java.time.LocalDate;

/** Abstraction: the stable contract for anything that can be completed. */
public interface Completable {
    boolean isDone();
    void complete(LocalDate today) throws TaskAlreadyDoneException;
}
