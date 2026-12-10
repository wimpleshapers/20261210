package com.contoso.analyzer.maintenance;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Helper methods for overdue maintenance tasks.
 */
public final class OverdueTaskUtils {

    private OverdueTaskUtils() {
    }

    /**
     * Finds the maintenance tasks that are overdue.
     */
    public static List<OverdueTaskInfo> findOverdueTasks(
            MaintenanceTaskReader reader,
            Clock clock,
            LogWriter logWriter,
            boolean includeServiceTasks) {
        List<OverdueTaskInfo> overdueTasks = new ArrayList<>();

        for (MaintenanceTask task : reader.readAll()) {
            if (task.serviceOnly() && !includeServiceTasks) {
                continue;
            }

            Optional<Instant> lastCompleted = reader.readLastCompletion(task.code());
            if (lastCompleted.isEmpty()) {
                // Never completed, so it can't be overdue yet
                logWriter.debug("Task " + task.code() + " has never been completed");
                continue;
            }

            if (task.intervalDays() != null) {
                long daysOverdue = Duration.between(lastCompleted.get(), clock.now()).toDays() - task.intervalDays();
                if (daysOverdue > 0) {
                    overdueTasks.add(new OverdueTaskInfo(task.code(), task.name(), task.manual(),
                            lastCompleted.get(), true, daysOverdue, "Overdue by " + daysOverdue + " days"));
                }
            } else if (task.intervalRuns() != null) {
                int runsOverdue = reader.readRunCountSince(lastCompleted.get()) - task.intervalRuns();
                if (runsOverdue > 0) {
                    overdueTasks.add(new OverdueTaskInfo(task.code(), task.name(), task.manual(),
                            lastCompleted.get(), true, 0, "Overdue by " + runsOverdue + " runs"));
                }
            }
        }

        return overdueTasks;
    }

    /**
     * Formats an overdue task as a line of the CSV summary.
     */
    public static String formatSummaryLine(OverdueTaskInfo task) {
        return task.taskCode() + "," + task.taskName() + "," + task.statusText();
    }
}
