package net.epiclanka.apiautomation.reporting;

/**
 * Outcome of a single test, decoupled from TestNG so the reporting layer stays framework-agnostic.
 */
public enum TestStatus {
    PASSED,
    FAILED,
    SKIPPED
}
