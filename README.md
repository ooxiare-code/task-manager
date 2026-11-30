# Task Manager

A console Java application for organising work into projects and tasks, with deadlines, recurring tasks and priorities.

## Problem statement
People juggle many to-dos: one-off chores, tasks with deadlines and routines that repeat. Task Manager lets a user group tasks in projects, see what is overdue, order the list in different ways, and keep the data between runs.

## Prerequisites
- JDK 17 or newer
- Maven 3.8 or newer

## Build, test and run
```bash
mvn clean test                               # build + run all JUnit tests
mvn clean package                            # build the jar
java -jar target/task-manager-1.0.0.jar      # run the app
```
Data is saved to `tasks-data.txt` in the working directory when you choose `0` (Save & exit).

## Sample usage
```
1  -> add project:  P1 / Home
2  -> add task:     P1 / deadline / T1 / Pay rent / HIGH / 2026-12-01
2  -> add task:     P1 / recurring / T2 / Water plants / MEDIUM / 2026-11-30 / 7
3  -> list tasks of P1
4  -> complete T2   (next due date moves forward 7 days)
6  -> change sort order to Priority
0  -> save and exit
```

## Implemented requirements
| Requirement | Where |
|---|---|
| Encapsulation | private fields, validating constructors, no public mutable fields (`domain/*`) |
| Abstraction | interface `Completable`, abstract class `Task`, interfaces `SortStrategy` and `TaskRepository` |
| Inheritance and polymorphism | `SimpleTask`, `DeadlineTask`, `RecurringTask` extend `Task` and override `complete()`: simple/deadline tasks become done, a recurring task moves its due date forward. Called through the `Task` type at runtime. |
| Relationships | `TaskManager` aggregates `Project`s; `Project` composes its `Task`s (1 to 0..*); see UML |
| Collections and generics | `List<Task>`, `Map<String, Project>`; sorting with `Comparator<Task>` and lambdas in `strategy/*` |
| Exceptions | custom checked hierarchy: `NotFoundException`, `DuplicateIdException`, `TaskAlreadyDoneException`; `IllegalArgumentException` for invalid input |
| Persistence | `FileTaskRepository` reads/writes a text file with try-with-resources |
| Testing | JUnit 5 tests in `src/test/java` |
| Build | Maven (`pom.xml`) |

## Design pattern: Strategy
- **Problem:** users want to list tasks in different orders (due date, priority, title) and the order should be switchable at runtime without changing the code that lists tasks.
- **Participating classes:** `SortStrategy` (strategy interface), `ByDueDateSort`, `ByPrioritySort`, `ByTitleSort` (concrete strategies), `TaskManager` (context: holds the current strategy), `Project.getTasks(SortStrategy)` (uses it).
- **Benefit:** new orderings can be added without modifying existing classes (open/closed principle).
- A factory method (`createTask` in `FileTaskRepository`) builds the correct `Task` subtype when loading data.

## Design decisions and known limitations
- Text file with `|` separators keeps persistence simple; titles and names may not contain `|`.
- Task ids are unique across the whole application.
- Completed recurring tasks are not logged, only rescheduled.
- No GUI, no editing/deleting of tasks, no user accounts.

## Documentation
- [UML class diagram](docs/class-diagram.md)
- [User stories](docs/user-stories.md)

## Author
Bat-Erdene Odsuren

## License
MIT, see [LICENSE](LICENSE).
Built with Java 17 and Maven
