# Code Review Exercise: Overdue Maintenance

## Background

The product is the control software for an automated clinical laboratory analyzer, written in Java.
Operators and service engineers perform **maintenance tasks** on the instrument (cleaning probes,
replacing filters, and so on). Some tasks are manual; others the instrument runs itself. Some tasks
are restricted to service engineers.

The code is layered:

- **Public API** (`MaintenanceTasks`): what client code (the UI, scripting) calls. It identifies tasks
  by their code, and the implementation enforces the logged-in user's permissions.
- **Adapter** (`MaintenanceTasksApiAdapter`): implements the public API on top of the internal API,
  and is where permissions are applied.
- **Internal API** (`MaintenanceTaskReader`, `MaintenanceTaskWriter`): data access used only by
  server-side code.
- **Decorators** add cross-cutting behaviour around an interface. For example,
  `InstrumentLoggingMaintenanceTasksDecorator` writes the instrument log, which is an audit trail the
  customer and Bio-Rad service both rely on.

## The feature

> **User story:** Bio-Rad defines a default interval for each maintenance task, either in days or in
> number of runs. As a lab supervisor, I want to see which maintenance tasks are overdue so that they
> are not missed. Operators can acknowledge an overdue task, and the acknowledgement is recorded in
> the instrument log. Support wants to be able to export a summary of overdue tasks to attach to a
> support ticket.

A developer has opened a pull request that implements this story.

## Your task

Review the pull request (the most recent commit) as you would a teammate's.

- Note anything you would raise in review: correctness, design, maintainability, testability,
  naming, scope. Point to the file and the code concerned.
- Rank your comments: which would you insist on before merging, and which are suggestions?
- Where you can, say what you would do instead. Sketch code if it helps.

Notes:
- The code is not expected to compile on its own. Dependency-injection configuration, persistence
  implementations, and the UI are not shown.
- `Clock`, `LogWriter`, `InstrumentLog`, `InstrumentLogMessage`, `SecurityContext`, `Role`,
  `UnknownMaintenanceTaskException` and `PermissionDeniedException` are existing application types
  (not shown). `Clock.now()` returns the current `Instant`.
