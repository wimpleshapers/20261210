package com.contoso.analyzer.maintenance;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Internal API for reading maintenance tasks from the database.
 */
public interface MaintenanceTaskReader {

    List<MaintenanceTask> readAll();

    Optional<MaintenanceTask> find(String code);

    /**
     * Reads the most recent completion time of every task, keyed by task code. Tasks that have never
     * been completed are absent from the map.
     */
    Map<String, Instant> readLastCompletions();

    /**
     * Reads the most recent completion time of a task.
     */
    Optional<Instant> readLastCompletion(String code);

    /**
     * Counts the runs performed since the given time.
     */
    int readRunCountSince(Instant since);
}
