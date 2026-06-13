# CLAUDE.md

Guidance for AI assistants working in this repository. Keep it accurate; update it when conventions change.

## What this is
An **AI-augmented API test automation framework**: Rest-Assured + TestNG (Java 17, Maven), with Extent (HTML) and a custom OpenPDF (PDF) report. The system under test is the public **restful-booker** API (auth + full CRUD playground).

## Stack
Rest-Assured 5.5 · TestNG 7.10 · Jackson · Hamcrest · JSON-Schema-Validator · Extent 5.1 (HTML) · OpenPDF 1.3 + JFreeChart (PDF) · Log4j2 · DataFaker. Base package: `net.epiclanka.apiautomation`.

## Architecture (layers, `src/main/java`)
- `config/ConfigManager` — config with precedence: `-Dkey` > env var > `config-<env>.properties` > `config.properties`. Use the typed accessors (`baseUri()`, `username()`, …); don't read raw properties in tests.
- `constants/` — `ApiPaths` (routes), `StatusCodes` (named codes). **No magic literals in tests.**
- `models/` — Jackson POJOs (`Booking`, `BookingDates`, `CreateBookingResponse`, `AuthCredentials`, `AuthResponse`) with fluent `builder()`s and `@JsonIgnoreProperties(ignoreUnknown=true)`.
- `clients/` — one client per resource, all extend `BaseClient` (shared `RequestSpecification`: base URI, JSON, timeouts, reporting filter). Clients return `io.restassured.response.Response`. Write ops take a `token`; `*WithoutAuth` variants exist for negative tests.
- `reporting/` — the reporting engine:
  - `RestAssuredReportFilter` captures every request/response into a thread-local `InteractionRecorder`.
  - `TestListener` (TestNG `ITestListener` + `ISuiteListener`) mirrors each test into Extent, records a `TestCaseResult` into `ReportStore`, and on suite finish flushes the HTML and builds the PDF via `PdfReportGenerator`.
- `listeners/` — `RetryAnalyzer` + `RetryTransformer` (auto-retry up to `retry.count`).
- `utils/` — `JsonUtils` (shared ObjectMapper), `TestDataFactory` (DataFaker bookings).

Tests (`src/test/java`) extend `base/BaseTest` (shared clients + per-test evidence reset + `createBooking` helpers). Resources: `config/`, `schemas/`, `testdata/`, `testng.xml`, `log4j2.xml`.

## Conventions (follow these)
- Tests **independent & parallel-safe** (suite runs `parallel="classes"`): each test creates its own data; never rely on order or another test's state.
- Every `@Test` has `groups` (`smoke`,`crud`,`negative`,`schema`,`security`,`data-driven`,…) and a `description`.
- Assert **status + body** (Hamcrest) and/or a JSON schema (`matchesJsonSchemaInClasspath`).
- HTTP only through a `clients/` client. New route → `ApiPaths`. New test class → register in `testng.xml`.

## Commands
```bash
mvn test                              # full suite -> HTML + PDF
mvn test -Dgroups=smoke               # subset by group
mvn test -Dtest=BookingCrudTests      # one class
mvn test -Dbase.uri=https://host      # retarget host, no code change
mvn -o test-compile                   # offline compile check
```
Reports: `target/reports/extent/index.html`, `target/reports/pdf/Epic-Lanka-API-Automation-Report.pdf`, log at `target/logs/api-automation.log`.

## Gotchas (learned the hard way)
- **restful-booker returns `418` for `POST /booking` unless `Accept` is EXACTLY `application/json`.** Rest-Assured's `ContentType.JSON` sends a multi-value Accept that the API rejects, so `BaseClient` sets `setAccept("application/json")`. Don't change this back.
- `DELETE /booking/{id}` returns **201**, not 200/204. `/ping` returns **201**. `/auth` with bad credentials returns **200** with `{"reason":"Bad credentials"}` (no token).
- restful-booker is a public Heroku app — transient 5xx happen; `retry.count` (default 1) absorbs them. Set `0` to see raw results.
- PDF uses AWT (JFreeChart) in headless mode — already forced in `PdfReportGenerator`.

## AI agents & skills (`.claude/`)
- Agents: `api-test-generator` (add coverage), `api-test-reviewer` (read-only review), `test-failure-analyst` (triage).
- Skills: `add-api-test`, `run-api-tests`, `triage-failures`.
Prefer delegating coverage work to these agents so output stays convention-consistent.
