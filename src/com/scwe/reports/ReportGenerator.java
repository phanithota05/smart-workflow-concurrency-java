package com.scwe.reports;

import com.scwe.model.Task;
import com.scwe.model.TaskStatus;

import java.util.Collection;
import java.util.Map;

public class ReportGenerator {

        public void generateReport(Map<String, Task> taskRegistry) {
                // Generate String Report
                StringBuilder sb = new StringBuilder();
                sb.append("\n\n==========================================\n");
                sb.append("       SCWE Execution Report\n");
                sb.append("==========================================\n");

                Collection<Task> tasks = taskRegistry.values();

                // 1. Total Tasks
                long totalTasks = tasks.size();

                // 2. Success Count
                long successCount = tasks.stream()
                                .filter(t -> t.getStatus() == TaskStatus.COMPLETED)
                                .count();

                // 3. Failed Count
                long failedCount = tasks.stream()
                                .filter(t -> t.getStatus() == TaskStatus.FAILED)
                                .count();

                // 4. Success Rate
                double successRate = (totalTasks > 0) ? ((double) successCount / totalTasks) * 100 : 0.0;

                sb.append(String.format("Total Tasks Submitted: %d%n", totalTasks));
                sb.append(String.format("Successful Executions: %d%n", successCount));
                sb.append(String.format("Failed Executions:     %d%n", failedCount));
                sb.append(String.format("Success Rate:          %.2f%%%n", successRate));

                sb.append("------------------------------------------\n");
                sb.append("Detailed Task Status:\n");
                tasks.stream()
                                .sorted((t1, t2) -> t1.getName().compareTo(t2.getName()))
                                .forEach(t -> sb.append(String.format(" - %-25s [%s]%n", t.getName(), t.getStatus())));

                sb.append("==========================================\n");

                String report = sb.toString();
                System.out.println(report);

                // Save to File
                saveReportToFile(report);
        }

        private void saveReportToFile(String report) {
                String filename = "report_" + System.currentTimeMillis() + ".txt";
                try (java.io.FileWriter writer = new java.io.FileWriter(filename)) {
                        writer.write(report);
                        System.out.println("Report saved to: " + new java.io.File(filename).getAbsolutePath());
                } catch (java.io.IOException e) {
                        System.err.println("Failed to save report to file: " + e.getMessage());
                }
        }
}
