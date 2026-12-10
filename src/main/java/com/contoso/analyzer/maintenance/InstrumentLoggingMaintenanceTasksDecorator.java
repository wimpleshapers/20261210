package com.contoso.analyzer.maintenance;

import java.util.List;

/**
 * Decorates {@link MaintenanceTasks} to write an instrument log entry for each recorded completion.
 */
public class InstrumentLoggingMaintenanceTasksDecorator implements MaintenanceTasks {

    private final MaintenanceTasks underlyingTasks;
    private final InstrumentLog instrumentLog;

    public InstrumentLoggingMaintenanceTasksDecorator(MaintenanceTasks underlyingTasks, InstrumentLog instrumentLog) {
        this.underlyingTasks = underlyingTasks;
        this.instrumentLog = instrumentLog;
    }

    @Override
    public List<MaintenanceTask> list() {
        return underlyingTasks.list();
    }

    @Override
    public void recordCompletion(String taskCode) {
        underlyingTasks.recordCompletion(taskCode);

        instrumentLog.write(InstrumentLogMessage.MAINTENANCE_TASK_COMPLETED, taskCode);
    }

    @Override
    public List<OverdueTaskInfo> getOverdueTasks(boolean includeServiceTasks) {
        return underlyingTasks.getOverdueTasks(includeServiceTasks);
    }

    @Override
    public void acknowledgeOverdue(String taskCode, String taskName, boolean manual) {
        underlyingTasks.acknowledgeOverdue(taskCode, taskName, manual);
    }

    @Override
    public boolean exportOverdueSummary(String fileName) {
        return underlyingTasks.exportOverdueSummary(fileName);
    }
}
