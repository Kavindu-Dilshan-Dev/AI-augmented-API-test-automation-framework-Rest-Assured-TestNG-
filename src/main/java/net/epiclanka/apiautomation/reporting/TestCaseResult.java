package net.epiclanka.apiautomation.reporting;

import java.util.Collections;
import java.util.List;

/**
 * Immutable snapshot of one executed test, including its captured HTTP evidence.
 * This is the unit the {@link PdfReportGenerator} renders.
 */
public class TestCaseResult {

    private final String name;
    private final String className;
    private final String category;
    private final TestStatus status;
    private final long durationMs;
    private final String errorMessage;
    private final List<Interaction> interactions;

    public TestCaseResult(String name, String className, String category, TestStatus status,
                          long durationMs, String errorMessage, List<Interaction> interactions) {
        this.name = name;
        this.className = className;
        this.category = category;
        this.status = status;
        this.durationMs = durationMs;
        this.errorMessage = errorMessage;
        this.interactions = interactions == null ? Collections.emptyList() : List.copyOf(interactions);
    }

    public String getName()                 { return name; }
    public String getClassName()            { return className; }
    public String getCategory()             { return category; }
    public TestStatus getStatus()           { return status; }
    public long getDurationMs()             { return durationMs; }
    public String getErrorMessage()         { return errorMessage; }
    public List<Interaction> getInteractions() { return interactions; }
}
