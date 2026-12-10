package com.contoso.analyzer.maintenance;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Checks for overdue maintenance tasks every hour and notifies listeners when a task becomes overdue or
 * is no longer overdue.
 *
 * <p>Call {@link #start()} before using {@link #getOverdueTasks()}.
 */
public class OverdueTaskMonitor {

    private final MaintenanceTaskReader reader;
    private final Clock clock;
    private final LogWriter logWriter;
    private final InstrumentLog instrumentLog;

    private final ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();
    private final Map<String, OverdueTaskInfo> overdueTasks = new HashMap<>();
    private final List<OverdueTaskListener> overdueListeners = new ArrayList<>();
    private final List<OverdueTaskClearedListener> clearedListeners = new ArrayList<>();
    private boolean checkInProgress;

    /**
     * @param instrumentLog optional; when null, overdue tasks are not written to the instrument log
     */
    public OverdueTaskMonitor(
            MaintenanceTaskReader reader,
            Clock clock,
            LogWriter logWriter,
            InstrumentLog instrumentLog) {
        this.reader = reader;
        this.clock = clock;
        this.logWriter = logWriter;
        this.instrumentLog = instrumentLog;
    }

    public void addOverdueTaskListener(OverdueTaskListener listener) {
        overdueListeners.add(listener);
    }

    public void addOverdueTaskClearedListener(OverdueTaskClearedListener listener) {
        clearedListeners.add(listener);
    }

    /**
     * Starts checking for overdue tasks. The returned future completes when the first check is done.
     */
    public CompletableFuture<Void> start() {
        executor.scheduleAtFixedRate(this::check, 0, 1, TimeUnit.HOURS);
        return CompletableFuture.completedFuture(null);
    }

    /**
     * Checks for overdue tasks now. The returned future completes when the check is done.
     */
    public CompletableFuture<Void> refresh() {
        if (checkInProgress) {
            return CompletableFuture.completedFuture(null);
        }
        return CompletableFuture.runAsync(this::check);
    }

    /**
     * The tasks that were overdue at the last check.
     */
    public List<OverdueTaskInfo> getOverdueTasks() {
        return new ArrayList<>(overdueTasks.values());
    }

    private void check() {
        checkInProgress = true;
        try {
            List<OverdueTaskInfo> current = OverdueTaskUtils.findOverdueTasks(reader, clock, logWriter, true);

            for (OverdueTaskInfo task : current) {
                if (!overdueTasks.containsKey(task.taskCode())) {
                    overdueTasks.put(task.taskCode(), task);

                    for (OverdueTaskListener listener : overdueListeners) {
                        listener.onTaskOverdue(task);
                    }

                    if (instrumentLog != null) {
                        instrumentLog.write(InstrumentLogMessage.MAINTENANCE_TASK_OVERDUE, task.taskCode());
                    }
                }
            }

            for (String taskCode : new ArrayList<>(overdueTasks.keySet())) {
                if (current.stream().noneMatch(task -> task.taskCode().equals(taskCode))) {
                    overdueTasks.remove(taskCode);

                    for (OverdueTaskClearedListener listener : clearedListeners) {
                        listener.onTaskCleared(taskCode);
                    }
                }
            }
        } catch (Exception e) {
            logWriter.error("Overdue task check failed: " + e.getMessage());
        } finally {
            checkInProgress = false;
        }
    }
}
