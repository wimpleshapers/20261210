package com.contoso.analyzer.maintenance;

/**
 * Notified when a maintenance task becomes overdue.
 */
@FunctionalInterface
public interface OverdueTaskListener {

    void onTaskOverdue(OverdueTaskInfo task);
}
