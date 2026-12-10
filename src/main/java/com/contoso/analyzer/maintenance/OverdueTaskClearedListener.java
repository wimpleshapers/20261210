package com.contoso.analyzer.maintenance;

/**
 * Notified when a maintenance task is no longer overdue.
 */
@FunctionalInterface
public interface OverdueTaskClearedListener {

    void onTaskCleared(String taskCode);
}
