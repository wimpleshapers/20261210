package com.contoso.analyzer.maintenance;

import java.time.Instant;

/**
 * Internal API for writing maintenance task data to the database.
 */
public interface MaintenanceTaskWriter {

    void writeCompletion(String taskCode, String userInitials, Instant completedAt);
}
