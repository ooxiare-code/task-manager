package com.taskmanager.persistence;

import com.taskmanager.domain.DeadlineTask;
import com.taskmanager.domain.Priority;
import com.taskmanager.domain.Project;
import com.taskmanager.domain.RecurringTask;
import com.taskmanager.domain.SimpleTask;
import com.taskmanager.domain.Task;
import com.taskmanager.domain.TaskManager;
import com.taskmanager.exception.TaskManagerException;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

/**
 * Plain-text persistence, one record per line, fields separated by '|':
 * PROJECT|id|name
 * TASK|projectId|TYPE|id|title|PRIORITY|done|due|everyDays
 */
public class FileTaskRepository implements TaskRepository {
    private final Path file;

    public FileTaskRepository(Path file) {
        this.file = file;
    }

    @Override
    public void save(TaskManager manager) throws IOException {
        try (BufferedWriter out = Files.newBufferedWriter(file)) {
            for (Project p : manager.getProjects()) {
                out.write("PROJECT|" + p.getId() + "|" + p.getName());
                out.newLine();
                for (Task t : p.getTasks()) {
                    String due = t.getDueDate().map(LocalDate::toString).orElse("");
                    String every = t instanceof RecurringTask r ? String.valueOf(r.getEveryDays()) : "";
                    out.write("TASK|" + p.getId() + "|" + t.getType() + "|" + t.getId() + "|" + t.getTitle()
                            + "|" + t.getPriority() + "|" + t.isDone() + "|" + due + "|" + every);
                    out.newLine();
                }
            }
        }
    }

    @Override
    public TaskManager load() throws IOException {
        TaskManager manager = new TaskManager();
        if (!Files.exists(file)) {
            return manager; // first run
        }
        try (BufferedReader in = Files.newBufferedReader(file)) {
            String line;
            while ((line = in.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] p = line.split("\\|", -1);
                try {
                    switch (p[0]) {
                        case "PROJECT" -> manager.addProject(new Project(p[1], p[2]));
                        case "TASK" -> manager.addTask(p[1], createTask(p[2], p[3], p[4],
                                Priority.valueOf(p[5]), Boolean.parseBoolean(p[6]), p[7], p[8]));
                        default -> throw new IOException("Unknown record: " + line);
                    }
                } catch (RuntimeException | TaskManagerException e) {
                    throw new IOException("Corrupt data line: " + line, e);
                }
            }
        }
        return manager;
    }

    /** Factory method: builds the right Task subtype from stored fields. */
    private static Task createTask(String type, String id, String title, Priority priority,
                                   boolean done, String due, String every) {
        return switch (type) {
            case "SIMPLE" -> new SimpleTask(id, title, priority, done);
            case "DEADLINE" -> new DeadlineTask(id, title, priority, LocalDate.parse(due), done);
            case "RECURRING" -> new RecurringTask(id, title, priority, LocalDate.parse(due), Integer.parseInt(every));
            default -> throw new IllegalArgumentException("Unknown task type: " + type);
        };
    }
}
