---
name: run-api-tests
description: Run the API automation suite (all, by group, by class, or against a different environment) and open the HTML + PDF reports. Use when the user asks to run, execute, or smoke-test the API tests.
---

# Run the API tests

## Common invocations
```bash
# Everything (uses src/test/resources/testng.xml: parallel classes, 3 threads)
mvn test

# Smoke only (fast signal)
mvn test -Dgroups=smoke

# A single class or a single method
mvn test -Dtest=BookingCrudTests
mvn test -Dtest=BookingCrudTests#deleteBookingThenNotFound

# By area
mvn test -Dgroups=negative
mvn test -Dgroups=schema

# Point at another environment / host (no code change)
mvn test -Dbase.uri=https://my-staging-host
mvn test -Denv=staging          # loads config/config-staging.properties if present
```

## Where the results land
- **HTML dashboard:** `target/reports/extent/index.html` (open in a browser)
- **PDF report:** `target/reports/pdf/Epic-Lanka-API-Automation-Report.pdf`
- **Run log (every HTTP call):** `target/logs/api-automation.log`
- **Surefire raw output:** `target/surefire-reports/`

Open the reports on Windows:
```powershell
start target\reports\extent\index.html
start target\reports\pdf\Epic-Lanka-API-Automation-Report.pdf
```

## Notes
- A non-zero exit code means at least one test failed - **the reports are still generated** (they are built in the suite-finished listener). To triage, use the `triage-failures` skill.
- `retry.count` (default 1) absorbs transient 5xx from the public demo host. Set `-Dretry.count=0` to see raw results.
