# UML class diagram

Mermaid source (GitHub renders it automatically).

```mermaid
classDiagram
    class Completable {
        <<interface>>
        +isDone() boolean
        +complete(LocalDate)
    }
    class Task {
        <<abstract>>
        -String id
        -String title
        -Priority priority
        -boolean done
        +complete(LocalDate)*
        +getType()* String
        +getDetail()* String
        +getDueDate()* Optional~LocalDate~
        +isOverdue(LocalDate) boolean
    }
    class SimpleTask
    class DeadlineTask { -LocalDate dueDate }
    class RecurringTask {
        -int everyDays
        -LocalDate nextDue
    }
    class Priority {
        <<enumeration>>
        LOW
        MEDIUM
        HIGH
    }
    class Project {
        -String id
        -String name
        -List~Task~ tasks
        +findTask(String) Optional~Task~
        +getTasks(SortStrategy) List~Task~
    }
    class TaskManager {
        -SortStrategy sortStrategy
        +addProject(Project)
        +addTask(String, Task)
        +completeTask(String, LocalDate)
        +listTasks(String) List~Task~
        +getOverdueTasks(LocalDate) List~Task~
        +setSortStrategy(SortStrategy)
    }
    class SortStrategy {
        <<interface>>
        +comparator() Comparator~Task~
        +getName() String
    }
    class ByDueDateSort
    class ByPrioritySort
    class ByTitleSort
    class TaskRepository {
        <<interface>>
        +save(TaskManager)
        +load() TaskManager
    }
    class FileTaskRepository
    class TaskManagerException
    class NotFoundException
    class DuplicateIdException
    class TaskAlreadyDoneException

    Completable <|.. Task
    Task <|-- SimpleTask
    Task <|-- DeadlineTask
    Task <|-- RecurringTask
    SortStrategy <|.. ByDueDateSort
    SortStrategy <|.. ByPrioritySort
    SortStrategy <|.. ByTitleSort
    TaskRepository <|.. FileTaskRepository
    TaskManagerException <|-- NotFoundException
    TaskManagerException <|-- DuplicateIdException
    TaskManagerException <|-- TaskAlreadyDoneException

    TaskManager "1" o-- "0..*" Project : aggregates
    Project "1" *-- "0..*" Task : composes
    Task --> "1" Priority
    TaskManager --> "1" SortStrategy : uses
    FileTaskRepository ..> TaskManager : saves/loads
```
