package com.contoso.analyzer.maintenance;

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

    public MaintenanceTasksApiAdapter(
            MaintenanceTaskReader reader,
            MaintenanceTaskWriter writer,
            SecurityContext securityContext,
            Clock clock) {
        this.reader = reader;
        this.writer = writer;
        this.securityContext = securityContext;
        this.clock = clock;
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

        if (task.serviceOnly() && !securityContext.currentUser().hasRole(Role.SERVICE)) {
            throw new PermissionDeniedException(Role.SERVICE);
        }

        writer.writeCompletion(task.code(), securityContext.currentUser().initials(), clock.now());
    }
}
