package com.scwe;

import com.scwe.demo.SimpleTask;
import com.scwe.engine.WorkflowEngine;
import com.scwe.engine.XmlWorkflowLoader;
import com.scwe.model.Task;
import com.scwe.model.TaskPriority;
import com.scwe.model.TaskStatus;
import com.scwe.rules.DependencyRule;

import java.util.Scanner;
import java.util.List;
import java.util.ArrayList;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("=== Smart Concurrent Workflow Engine (SCWE) ===");

        while (true) {
            System.out.println("\nSelect Mode:");
            System.out.println("1. Run Built-in Demo");
            System.out.println("2. Load Workflow from XML");
            System.out.println("3. Create Custom Workflow (Interactive)");
            System.out.println("4. Exit");
            System.out.print("> ");

            String choice = scanner.nextLine();

            try {
                switch (choice) {
                    case "1":
                        runDemo();
                        break;
                    case "2":
                        runXmlWorkflow();
                        break;
                    case "3":
                        runInteractiveMode();
                        break;
                    case "4":
                        System.out.println("Exiting...");
                        return;
                    default:
                        System.out.println("Invalid choice. Try again.");
                }
            } catch (Exception e) {
                System.err.println("Error during execution: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    private static void runDemo() throws InterruptedException {
        System.out.println("\n--- Running Built-in Demo ---");
        WorkflowEngine engine = new WorkflowEngine(3);

        Task taskA = new SimpleTask("Task A (Load Data)", 1000, TaskPriority.HIGH);
        Task taskB = new SimpleTask("Task B (Process Data)", 2000, TaskPriority.MEDIUM);
        Task taskC = new SimpleTask("Task C (Generate Report)", 1000, TaskPriority.LOW);
        Task taskD = new SimpleTask("Task D (Send Email)", 500, TaskPriority.LOW);

        // Fail once demo
        SimpleTask flakyTask = new SimpleTask("Task E (Flaky API)", 1000, TaskPriority.HIGH, true);
        flakyTask.setMaxRetries(2);

        taskB.addRule(new DependencyRule(List.of(taskA.getId())));
        taskC.addRule(new DependencyRule(List.of(taskB.getId())));
        taskD.addRule(new DependencyRule(List.of(taskC.getId())));

        // Flaky task runs independently

        engine.registerTask(taskA);
        engine.registerTask(taskB);
        engine.registerTask(taskC);
        engine.registerTask(taskD);
        engine.registerTask(flakyTask);

        engine.start();
        monitor(engine);
        engine.shutdown();

        new com.scwe.reports.ReportGenerator().generateReport(engine.getTaskRegistry());
    }

    private static void runXmlWorkflow() throws Exception {
        System.out.print("Enter XML file path (default: workflow.xml): ");
        String path = scanner.nextLine();
        if (path.isEmpty())
            path = "workflow.xml";

        WorkflowEngine engine = new WorkflowEngine(3);
        List<Task> tasks = new XmlWorkflowLoader().loadWorkflow(path);

        System.out.println("Loaded " + tasks.size() + " tasks from XML.");
        for (Task t : tasks) {
            engine.registerTask(t);
        }

        engine.start();
        monitor(engine);
        engine.shutdown();

        new com.scwe.reports.ReportGenerator().generateReport(engine.getTaskRegistry());
    }

    private static void runInteractiveMode() throws InterruptedException {
        System.out.println("\n--- Interactive Workflow Creator ---");
        WorkflowEngine engine = new WorkflowEngine(3);
        List<Task> createdTasks = new ArrayList<>();

        while (true) {
            System.out.println("\nCreate new Task? (y/n)");
            if (!scanner.nextLine().equalsIgnoreCase("y"))
                break;

            System.out.print("Task Name: ");
            String name = scanner.nextLine();

            System.out.print("Duration (ms): ");
            int duration = Integer.parseInt(scanner.nextLine());

            System.out.print("Priority (LOW, MEDIUM, HIGH, CRITICAL): ");
            TaskPriority priority = TaskPriority.valueOf(scanner.nextLine().toUpperCase());

            System.out.print("Max Retries (0-5): ");
            int retries = Integer.parseInt(scanner.nextLine());

            SimpleTask task = new SimpleTask(name, duration, priority);
            task.setMaxRetries(retries);

            createdTasks.add(task);
            engine.registerTask(task);
            System.out.println("Task created with ID: " + task.getId());
        }

        if (createdTasks.isEmpty())
            return;

        System.out.println("\nDefine Dependencies? (y/n)");
        if (scanner.nextLine().equalsIgnoreCase("y")) {
            System.out.println("Available Tasks:");
            for (int i = 0; i < createdTasks.size(); i++) {
                System.out.printf("%d. %s (ID: %s)%n", i + 1, createdTasks.get(i).getName(),
                        createdTasks.get(i).getId());
            }

            while (true) {
                System.out.println("Enter dependency rule (e.g., '2 depends on 1') or 'done':");
                System.out.println("Format: [TaskIndex] [DependencyIndex] (1-based)");
                String input = scanner.nextLine();
                if (input.equalsIgnoreCase("done"))
                    break;

                try {
                    String[] parts = input.split(" ");
                    int taskIdx = Integer.parseInt(parts[0]) - 1;
                    int depIdx = Integer.parseInt(parts[1]) - 1;

                    Task target = createdTasks.get(taskIdx);
                    Task dep = createdTasks.get(depIdx);

                    target.addRule(new DependencyRule(List.of(dep.getId())));
                    System.out.println("Added dependency: " + target.getName() + " -> " + dep.getName());
                } catch (Exception e) {
                    System.out.println("Invalid format. Try again.");
                }
            }
        }

        System.out.println("Starting Engine...");
        engine.start();
        monitor(engine);
        engine.shutdown();

        new com.scwe.reports.ReportGenerator().generateReport(engine.getTaskRegistry());
    }

    private static void monitor(WorkflowEngine engine) throws InterruptedException {
        boolean allFinished = false;
        while (!allFinished) {
            Thread.sleep(1000);
            long pending = engine.getTaskRegistry().values().stream()
                    .filter(t -> t.getStatus() == TaskStatus.PENDING ||
                            t.getStatus() == TaskStatus.READY ||
                            t.getStatus() == TaskStatus.RUNNING ||
                            t.getStatus() == TaskStatus.RETRYING)
                    .count();

            System.out.print("."); // Heartbeat

            if (pending == 0) {
                allFinished = true;
            }
        }
        System.out.println();
    }
}
