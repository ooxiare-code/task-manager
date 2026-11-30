package com.taskmanager.ui;

import com.taskmanager.domain.DeadlineTask;
import com.taskmanager.domain.Priority;
import com.taskmanager.domain.Project;
import com.taskmanager.domain.RecurringTask;
import com.taskmanager.domain.SimpleTask;
import com.taskmanager.domain.Task;
import com.taskmanager.domain.TaskManager;
import com.taskmanager.exception.TaskManagerException;
import com.taskmanager.persistence.FileTaskRepository;
import com.taskmanager.persistence.TaskRepository;
import com.taskmanager.strategy.ByDueDateSort;
import com.taskmanager.strategy.ByPrioritySort;
import com.taskmanager.strategy.ByTitleSort;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/** Console interface. */
public class Main {
    public static void main(String[] args) {
        TaskRepository repo = new FileTaskRepository(Path.of("tasks-data.txt"));
        TaskManager manager;
        try {
            manager = repo.load();
        } catch (IOException e) {
            System.out.println("Could not read data file (" + e.getMessage() + "). Starting empty.");
            manager = new TaskManager();
        }

        Scanner in = new Scanner(System.in);
        boolean running = true;
        while (running) {
            printMenu();
            String choice = in.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> {
                        manager.addProject(new Project(ask(in, "Project id: "), ask(in, "Name: ")));
                        System.out.println("Project added.");
                    }
                    case "2" -> addTask(manager, in);
                    case "3" -> {
                        System.out.println("Sorted by: " + manager.getSortStrategy().getName());
                        manager.listTasks(ask(in, "Project id: ")).forEach(System.out::println);
                    }
                    case "4" -> {
                        manager.completeTask(ask(in, "Task id: "), LocalDate.now());
                        System.out.println("Done.");
                    }
                    case "5" -> manager.getOverdueTasks(LocalDate.now()).forEach(System.out::println);
                    case "6" -> chooseStrategy(manager, in);
                    case "7" -> manager.getProjects().forEach(System.out::println);
                    case "0" -> running = false;
                    default -> System.out.println("Unknown option.");
                }
            } catch (TaskManagerException | IllegalArgumentException | DateTimeParseException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }

        try {
            repo.save(manager);
            System.out.println("Saved. Bye!");
        } catch (IOException e) {
            System.out.println("Could not save data: " + e.getMessage());
        }
    }

    private static void printMenu() {
        System.out.println("""

                === Task Manager ===
                1 Add project    2 Add task      3 List tasks
                4 Complete task  5 Overdue       6 Sort order
                7 List projects  0 Save & exit""");
        System.out.print("> ");
    }

    private static String ask(Scanner in, String prompt) {
        System.out.print(prompt);
        return in.nextLine().trim();
    }

    private static void addTask(TaskManager manager, Scanner in) throws TaskManagerException {
        String projectId = ask(in, "Project id: ");
        String type = ask(in, "Type (simple/deadline/recurring): ").toLowerCase();
        String id = ask(in, "Task id: ");
        String title = ask(in, "Title: ");
        Priority priority = Priority.valueOf(ask(in, "Priority (LOW/MEDIUM/HIGH): ").toUpperCase());
        Task task = switch (type) {
            case "simple" -> new SimpleTask(id, title, priority);
            case "deadline" -> new DeadlineTask(id, title, priority, LocalDate.parse(ask(in, "Due (yyyy-mm-dd): ")));
            case "recurring" -> new RecurringTask(id, title, priority,
                    LocalDate.parse(ask(in, "Next due (yyyy-mm-dd): ")), Integer.parseInt(ask(in, "Repeat every N days: ")));
            default -> throw new IllegalArgumentException("Unknown type: " + type);
        };
        manager.addTask(projectId, task);
        System.out.println("Task added.");
    }

    private static void chooseStrategy(TaskManager manager, Scanner in) {
        String choice = ask(in, "1) Due date  2) Priority  3) Title > ");
        manager.setSortStrategy(switch (choice) {
            case "2" -> new ByPrioritySort();
            case "3" -> new ByTitleSort();
            default -> new ByDueDateSort();
        });
        System.out.println("Sort order: " + manager.getSortStrategy().getName());
    }
}
