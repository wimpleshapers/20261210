package com.contoso.analyzer.maintenance;

import java.util.List;

/**
 * Public API for maintenance tasks.
 *
 * <p>Tasks are identified by code. The implementation enforces the logged-in user's permissions.
 */
public interface MaintenanceTasks {

    /**
     * Lists the maintenance tasks the logged-in user may see.
     */
    List<MaintenanceTask> list();

    /**
     * Records that the logged-in user has completed a task.
     *
     * @throws UnknownMaintenanceTaskException if no task has the given code
     * @throws PermissionDeniedException       if the user may not perform the task
     */
    void recordCompletion(String taskCode);

    /**
     * Lists the overdue maintenance tasks.
     *
     * @param includeServiceTasks true to include service-only tasks
     */
    List<OverdueTaskInfo> getOverdueTasks(boolean includeServiceTasks);

    /**
     * Acknowledges that a task is overdue. The acknowledgement is recorded in the instrument log.
     */
    void acknowledgeOverdue(String taskCode, String taskName, boolean manual);

    /**
     * Exports a summary of the overdue tasks to the support folder.
     *
     * @return true if the summary was exported
     */
    boolean exportOverdueSummary(String fileName);
}
