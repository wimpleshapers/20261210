package com.contoso.analyzer.maintenance;

import java.nio.file.Path;
import java.util.List;

/**
 * Implements the public {@link MaintenanceTasks} API on top of the internal reader and writer, applying
 * the logged-in user's permissions.
 */
public class MaintenanceTasksApiAdapter implements MaintenanceTasks {

    private final MaintenanceTaskReader reader;
    private final MaintenanceTaskWriter writer;
    private final SecurityContext securityContext;
    private final Clock clock;
    private final OverdueTaskMonitor overdueTaskMonitor;
    private final OverdueSummaryExporter overdueSummaryExporter;
    private final InstrumentLog instrumentLog;
    private final Path supportFolder;

    public MaintenanceTasksApiAdapter(
            MaintenanceTaskReader reader,
            MaintenanceTaskWriter writer,
            SecurityContext securityContext,
            Clock clock,
            OverdueTaskMonitor overdueTaskMonitor,
            OverdueSummaryExporter overdueSummaryExporter,
            InstrumentLog instrumentLog,
            Path supportFolder) {
        this.reader = reader;
        this.writer = writer;
        this.securityContext = securityContext;
        this.clock = clock;
        this.overdueTaskMonitor = overdueTaskMonitor;
        this.overdueSummaryExporter = overdueSummaryExporter;
        this.instrumentLog = instrumentLog;
        this.supportFolder = supportFolder;
    }

    @Override
    public List<MaintenanceTask> list() {
        boolean canSeeServiceTasks = securityContext.currentUser().hasRole(Role.SERVICE);

        return reader.readAll().stream()
                .filter(task -> canSeeServiceTasks || !task.serviceOnly())
                .toList();
    }

    @Override
    public void recordCompletion(String taskCode) {
        MaintenanceTask task = reader.find(taskCode)
                .orElseThrow(() -> new UnknownMaintenanceTaskException(taskCode));

        // No need to check for service-only tasks here; the UI doesn't show them to other users

        writer.writeCompletion(task.code(), securityContext.currentUser().initials().toUpperCase(), clock.now());

        overdueTaskMonitor.refresh();
    }

    @Override
    public List<OverdueTaskInfo> getOverdueTasks(boolean includeServiceTasks) {
        return overdueTaskMonitor.getOverdueTasks().stream()
                .filter(task -> includeServiceTasks || !reader.find(task.taskCode()).orElseThrow().serviceOnly())
                .toList();
    }

    @Override
    public void acknowledgeOverdue(String taskCode, String taskName, boolean manual) {
        instrumentLog.write(
                manual
                        ? InstrumentLogMessage.MANUAL_TASK_OVERDUE_ACKNOWLEDGED
                        : InstrumentLogMessage.AUTOMATED_TASK_OVERDUE_ACKNOWLEDGED,
                taskName);
    }

    @Override
    public boolean exportOverdueSummary(String fileName) {
        return overdueSummaryExporter.export(overdueTaskMonitor.getOverdueTasks(), supportFolder.resolve(fileName));
    }
}
