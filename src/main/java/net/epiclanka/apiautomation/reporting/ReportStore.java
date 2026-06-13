package net.epiclanka.apiautomation.reporting;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Thread-safe accumulator of {@link TestCaseResult}s gathered across the whole suite
 * (including parallel threads). Drained once at suite end to build the PDF.
 */
public final class ReportStore {

    private static final List<TestCaseResult> RESULTS = new CopyOnWriteArrayList<>();

    private ReportStore() {
    }

    public static void add(TestCaseResult result) {
        RESULTS.add(result);
    }

    public static List<TestCaseResult> all() {
        return List.copyOf(RESULTS);
    }

    public static long countByStatus(TestStatus status) {
        return RESULTS.stream().filter(r -> r.getStatus() == status).count();
    }

    public static long totalDurationMs() {
        return RESULTS.stream().mapToLong(TestCaseResult::getDurationMs).sum();
    }

    public static void clear() {
        RESULTS.clear();
    }
}
