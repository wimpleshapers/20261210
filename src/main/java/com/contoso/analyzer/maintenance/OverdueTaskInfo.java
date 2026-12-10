package com.contoso.analyzer.maintenance;

import java.time.Instant;

/**
 * Information about an overdue maintenance task.
 *
 * @param taskCode      the task's code
 * @param taskName      the task's name
 * @param manual        true if an operator performs the task
 * @param lastCompleted when the task was last completed
 * @param isOverdue     true if the task is overdue
 * @param daysOverdue   number of days the task is overdue
 * @param statusText    status shown to the user, e.g. "Overdue by 3 days"
 */
public record OverdueTaskInfo(
        String taskCode,
        String taskName,
        boolean manual,
        Instant lastCompleted,
        boolean isOverdue,
        long daysOverdue,
        String statusText) {
}
