---
name: triage-failures
description: Diagnose why the API tests failed and decide whether each failure is a real bug, a test bug, or infra/flakiness. Use after a red run or CI failure.
---

# Triage test failures

## Steps
1. Make sure a run exists. If not, run `mvn test` (failures are expected here; we want the evidence).
2. Gather evidence (most useful first):
   - `target/surefire-reports/*.txt` and `testng-results.xml` - what failed and the assertion.
   - `target/logs/api-automation.log` - the actual `METHOD uri -> status` for every call, with bodies at DEBUG.
   - `target/reports/extent/index.html` - per-test request/response.
3. **Delegate to the `test-failure-analyst` agent** with the failure list. Ask it to group by root cause and classify each as product defect / test defect / infra / contract drift, citing the actual status + body.
4. Act on the verdict:
   - **Test defect** -> fix the test (use `api-test-generator` / `api-test-reviewer`).
   - **Infra/flaky** -> re-run; consider `-Dretry.count=2`. Known restful-booker quirks: transient 5xx, and `418` if the `Accept` header isn't exactly `application/json`.
   - **Product defect / contract drift** -> report it clearly with the evidence; do not "fix" the test to hide it.

## Output
A short, ranked summary: each distinct failure, its category and confidence, and the one action to take first. Never silently weaken an assertion to make a run green.
