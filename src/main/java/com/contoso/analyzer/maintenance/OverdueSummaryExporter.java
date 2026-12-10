package com.contoso.analyzer.maintenance;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Exports a summary of overdue maintenance tasks to a CSV file.
 */
public class OverdueSummaryExporter {

    private final LogWriter logWriter;

    public OverdueSummaryExporter(LogWriter logWriter) {
        this.logWriter = logWriter;
    }

    /**
     * Writes the summary.
     *
     * @return true if the file was written
     */
    public boolean export(List<OverdueTaskInfo> tasks, Path file) {
        try (BufferedWriter out = Files.newBufferedWriter(file)) {
            out.write("Code,Name,Status");
            out.newLine();

            for (OverdueTaskInfo task : tasks) {
                out.write(OverdueTaskUtils.formatSummaryLine(task));
                out.newLine();
            }

            return true;
        } catch (IOException e) {
            logWriter.error("Failed to export overdue summary: " + e.getMessage());
            return false;
        }
    }
}
