# Smart Concurrent Workflow Engine (SCWE) - Codebase Explained

Welcome! If you have just learned Java and want to understand how a "real-world" system is built using Core Java concepts, you are in the right place.

This project is a **Workflow Engine**. Think of it as a **Project Manager**. It accepts a list of "jobs" (Tasks), checks if they can be started (Rules), and assigns them to "workers" (Threads).

---

## 1. The Core Concepts (The "Why")

### Why "Concurrent"?
In simple programs, code runs line-by-line (sequentially). If Task A takes 10 seconds, the whole program waits.
In this project, we use **Multithreading**. We hire a team of workers (Threads) so multiple tasks can run at the same time. If Task A is waiting for data, Task B can still be processing.

### Why "Pure Java"?
We didn't use any frameworks (like Spring or Hibernate). This forces us to understand exactly how Java works under the hood: handling threads, synchronization, and memory ourselves.

---

## 2. Key Components Breakdown

### A. The Models (`com.scwe.model`)
This is the "Data" part of our application.

1.  **`TaskStatus` & `TaskPriority` (Enums)**
    *   **What**: Defines a fixed set of options (e.g., `PENDING`, `RUNNING`, `HIGH`, `LOW`).
    *   **Why**: Using Strings (e.g., "running") is error-prone. If you typo "runing", the code breaks. Enums prevent this.

2.  **`Task` (Abstract Class)**
    *   **What**: A template for any job. It has an `id`, `status`, and `priority`.
    *   **Why Abstract?**: We don't know *what* the specific job is yet. It could be sending an email or processing a file. We force subclasses (like `SimpleTask`) to implement the `execute()` method.

3.  **`TaskContext` (The "Shared Whiteboard")**
    *   **What**: A place to store data that needs to be passed between tasks.
    *   **Technical Detail**: We use `ConcurrentHashMap`.
    *   **Why**: Since multiple threads read/write to this at the same time, a normal `HashMap` could crash or corrupt data. `ConcurrentHashMap` is "Thread-Safe"—it handles the locking for us.

### B. The Rules (`com.scwe.rules`)
This is the "Logic" or "Gatekeeper" part.

1.  **`Rule` (Interface)**
    *   **What**: A simple contract: `evaluate(task) -> boolean`.
    *   **Why**: By using an `interface`, we can invent any rule we want later (e.g., "Only run on Tuesdays") without changing the Engine code. This is **Polymorphism**.

2.  **`DependencyRule`**
    *   **Logic**: "I cannot run until Task X is finished."

### C. The Engine (`com.scwe.engine`)
This is the "Brain" of the operation.

1.  **`WorkflowEngine`**
    *   **The Orchestrator**: It holds all the tasks in a list (`taskRegistry`).
    *   **The Thread Pool**: We use type `ExecutorService`.
    *   **Analogy**: Instead of creating a new Thread for every single task (which is expensive), we hire a fixed team of 3 workers (`newFixedThreadPool(3)`). They pick up tasks one by one.
    *   **The Loop**: A background thread constantly checks: "Are there any tasks that are PENDING and pass their Rules?". If yes, it submits them to the pool.

2.  **`TaskExecutor` (The Wrapper)**
    *   **What**: It wraps the user's `Task`.
    *   **Why**: The `Task` just has the code logic. The `TaskExecutor` handles the **safety gear**:
        *   Sets status to `RUNNING`.
        *   Runs the code.
        *   Catches Errors (Try/Catch).
        *   Handles Retries if it fails.
        *   Sets status to `COMPLETED` or `FAILED`.

### D. Reporting (`com.scwe.reports`)
This is the "Dashboard".

*   **`ReportGenerator`**
    *   **Tech**: Uses **Java Streams API**.
    *   **Why**: Instead of writing big `for ` loops to count successes, we write elegant functional code:
        ```java
        long successCount = tasks.stream()
            .filter(t -> t.getStatus() == TaskStatus.COMPLETED)
            .count();
        ```

---

## 3. The Execution Flow (Step-by-Step)

When you run the `Main` class, here is what happens:

1.  **Setup**: You create the `WorkflowEngine` with 3 threads.
2.  **Registration**: You create Tasks (A, B, C) and add Rules ("B depends on A"). You register them with the engine.
3.  **Start**: The Engine's "Polling Thread" wakes up.
    *   It looks at Task A. No dependencies? **Submit to Pool.**
    *   It looks at Task B. Depends on A? A is not done. **Skip.**
4.  **Execution** (Background):
    *   A worker thread picks up Task A.
    *   Runs it (sleeps 1000ms).
    *   Marks A as `COMPLETED`.
5.  **Next Cycle**:
    *   The Polling Thread looks at Task B again. Depends on A? A is `COMPLETED`. **Submit to Pool.**
6.  **Finish**: Once all tasks are done, the `Main` thread shuts down the engine and prints the report using the `ReportGenerator`.

---

## 4. How to Read the Code

Start in this order:
1.  `com.scwe.model.Task` (The base)
2.  `com.scwe.rules.Rule` (The logic)
3.  `com.scwe.engine.TaskExecutor` (The worker)
4.  `com.scwe.engine.WorkflowEngine` (The manager)
5.  `com.scwe.Main` (Where it all comes together)

Happy Coding!
