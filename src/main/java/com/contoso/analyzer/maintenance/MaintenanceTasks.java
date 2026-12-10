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
}
