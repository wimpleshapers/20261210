package com.contoso.analyzer.maintenance;

/**
 * A maintenance task that is performed on the instrument.
 *
 * @param code        unique code identifying the task
 * @param name        the task's name
 * @param manual      true if an operator performs the task; false if the instrument runs it
 * @param serviceOnly true if only a service engineer may see or perform the task
 */
public record MaintenanceTask(String code, String name, boolean manual, boolean serviceOnly) {
}
