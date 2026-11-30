package com.taskmanager;

import com.taskmanager.domain.DeadlineTask;
import com.taskmanager.domain.Priority;
import com.taskmanager.domain.Project;
import com.taskmanager.domain.RecurringTask;
import com.taskmanager.domain.SimpleTask;
import com.taskmanager.domain.Task;
import com.taskmanager.domain.TaskManager;
import com.taskmanager.exception.DuplicateIdException;
import com.taskmanager.exception.NotFoundException;
import com.taskmanager.exception.TaskAlreadyDoneException;
import com.taskmanager.persistence.FileTaskRepository;
import com.taskmanager.strategy.ByPrioritySort;
import com.taskmanager.strategy.ByTitleSort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TaskManagerTest {
    private TaskManager manager;
    private final LocalDate today = LocalDate.of(2026, 11, 1);

    @BeforeEach
    void setUp() throws Exception {
        manager = new TaskManager();
        manager.addProject(new Project("P1", "Home"));
        manager.addTask("P1", new SimpleTask("T1", "Buy milk", Priority.LOW));
        manager.addTask("P1", new DeadlineTask("T2", "Pay rent", Priority.HIGH, today.plusDays(5)));
        manager.addTask("P1", new RecurringTask("T3", "Water plants", Priority.MEDIUM, today.plusDays(1), 7));
    }

    @Test
    void completingSimpleTaskMarksItDone() throws Exception {
        manager.completeTask("T1", today);
        assertTrue(manager.findTask("T1").isDone());
        assertThrows(TaskAlreadyDoneException.class, () -> manager.completeTask("T1", today));
    }

    @Test
    void recurringTaskMovesDueDateInsteadOfFinishing() throws Exception {
        manager.completeTask("T3", today);
        Task t = manager.findTask("T3");
        assertFalse(t.isDone());
        assertEquals(today.plusDays(8), t.getDueDate().get());
    }

    @Test
    void overdueDetection() throws Exception {
        List<Task> overdue = manager.getOverdueTasks(today.plusDays(2)); // T3 was due today+1
        assertEquals(1, overdue.size());
        assertEquals("T3", overdue.get(0).getId());
        manager.completeTask("T2", today);
        assertTrue(manager.getOverdueTasks(today.plusDays(30)).stream().noneMatch(t -> t.getId().equals("T2")));
    }

    @Test
    void strategiesChangeOrderWithoutChangingClient() throws Exception {
        assertEquals("T3", manager.listTasks("P1").get(0).getId());   // by due date: tomorrow first
        manager.setSortStrategy(new ByPrioritySort());
        assertEquals("T2", manager.listTasks("P1").get(0).getId());   // HIGH first
        manager.setSortStrategy(new ByTitleSort());
        assertEquals("T1", manager.listTasks("P1").get(0).getId());   // "Buy milk"
    }

    @Test
    void duplicateAndMissingIdsAreRejected() {
        assertThrows(DuplicateIdException.class, () -> manager.addTask("P1", new SimpleTask("T1", "Again", Priority.LOW)));
        assertThrows(NotFoundException.class, () -> manager.addTask("NOPE", new SimpleTask("T9", "X", Priority.LOW)));
        assertThrows(NotFoundException.class, () -> manager.completeTask("NOPE", today));
    }

    @Test
    void invalidObjectsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new SimpleTask("", "T", Priority.LOW));
        assertThrows(IllegalArgumentException.class, () -> new SimpleTask("X", "bad|title", Priority.LOW));
        assertThrows(IllegalArgumentException.class, () -> new RecurringTask("R", "T", Priority.LOW, today, 0));
    }

    @Test
    void dataSurvivesSaveAndLoad(@TempDir Path dir) throws Exception {
        manager.completeTask("T1", today);
        FileTaskRepository repo = new FileTaskRepository(dir.resolve("data.txt"));
        repo.save(manager);

        TaskManager loaded = repo.load();
        assertEquals(1, loaded.getProjects().size());
        assertEquals(3, loaded.findProject("P1").getTasks().size());
        assertTrue(loaded.findTask("T1").isDone());
        assertEquals(today.plusDays(1), loaded.findTask("T3").getDueDate().get());
    }

    @Test
    void missingFileGivesEmptyManager(@TempDir Path dir) throws Exception {
        assertTrue(new FileTaskRepository(dir.resolve("none.txt")).load().getProjects().isEmpty());
    }
}
