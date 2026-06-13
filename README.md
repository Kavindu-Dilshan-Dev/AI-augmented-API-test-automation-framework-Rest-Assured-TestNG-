# Epic Lanka — API Automation (Rest Assured)

An **AI-augmented API test automation framework** built with **Rest Assured + TestNG (Java 17, Maven)**, with a rich **Extent HTML dashboard** and a custom, **detailed & modern PDF report** (branded, with a donut chart and full request/response evidence per test).

The system under test is the public **[restful-booker](https://restful-booker.herokuapp.com/apidoc/index.html)** API — a real auth + CRUD playground — so the suite runs end-to-end out of the box.

> ✅ Verified: `mvn test` runs **18 tests** against the live API and produces both reports.

---

## ✨ Highlights

- **Layered, maintainable design** — config / constants / models / clients / tests cleanly separated.
- **Industry best practices** — POJO serialization, reusable request spec, JSON-schema contract tests, negative & security paths, data-driven tests, randomized data (DataFaker), parallel execution, auto-retry for flaky infra.
- **Self-healing** — transient-only retry (5xx/timeouts retry, real defects fail fast), automatic **token refresh on 401/403** mid-test, and **CRUD precondition recovery** (a flaky booking create is re-established before the test is allowed to fail).
- **Dual reporting** — interactive **Extent HTML** dashboard **and** a **custom PDF** with a summary donut chart, environment table, results table, and per-test captured HTTP request/response.
- **AI built in** — project-scoped **Claude Code agents and skills** that know this framework's conventions (generate tests, review tests, triage failures).
- **CI ready** — GitHub Actions workflow runs the suite and uploads the reports as artifacts.

---

## 🧱 Tech stack

| Concern | Choice |
|---|---|
| Language / build | Java 17 · Maven |
| API testing | Rest Assured 5.5 · Hamcrest · JSON Schema Validator |
| Test runner | TestNG 7.10 (parallel, data providers, listeners, retry) |
| Serialization | Jackson (POJOs) |
| HTML report | Extent Reports 5.1 (Spark, dark theme) |
| PDF report | OpenPDF 1.3 + JFreeChart (LGPL/MPL — commercial-safe) |
| Logging | Log4j2 (console + rolling file) |
| Test data | DataFaker |

---

## 📁 Project structure

```
api-automation-restassured/
├── pom.xml
├── CLAUDE.md                         # guide for AI assistants
├── README.md
├── .github/workflows/ci.yml          # CI: run suite + upload reports
├── .claude/
│   ├── agents/                       # api-test-generator, api-test-reviewer, test-failure-analyst
│   └── skills/                       # add-api-test, run-api-tests, triage-failures
└── src/
    ├── main/java/net/epiclanka/apiautomation/
    │   ├── config/      ConfigManager
    │   ├── constants/   ApiPaths, StatusCodes
    │   ├── models/      Booking, BookingDates, CreateBookingResponse, AuthCredentials, AuthResponse
    │   ├── clients/     BaseClient, PingClient, AuthClient, BookingClient, TokenManager
    │   ├── reporting/   RestAssuredReportFilter, InteractionRecorder, ExtentManager,
    │   │                TestListener, ReportStore, TestCaseResult, PdfReportGenerator
    │   ├── listeners/   RetryAnalyzer, RetryTransformer
    │   └── utils/       JsonUtils, TestDataFactory
    └── test/
        ├── java/.../tests/           # Ping, Auth, BookingCrud, BookingNegative, BookingSchema, BookingDataDriven
        ├── java/.../base/BaseTest
        ├── java/.../dataproviders/BookingDataProvider
        └── resources/  config/ · schemas/ · testdata/ · testng.xml · log4j2.xml
```

---

## 🚀 Quick start

### Prerequisites
- **JDK 17+** and **Maven 3.9+** (`java -version`, `mvn -version`)
- Internet access (the suite hits the public restful-booker API)

### Run everything
```bash
mvn test
```
Then open the reports:
```powershell
start target\reports\extent\index.html
start target\reports\pdf\Epic-Lanka-API-Automation-Report.pdf
```

### Targeted runs
```bash
mvn test -Dgroups=smoke                       # quick smoke signal
mvn test -Dgroups=negative                    # negative paths only
mvn test -Dtest=BookingCrudTests              # one class
mvn test -Dtest=BookingCrudTests#deleteBookingThenNotFound   # one method
mvn test -Dbase.uri=https://my-host           # retarget host (no code change)
mvn test -Dthreads=5                           # (edit testng.xml thread-count to honor)
```

---

## 📊 Reporting

Every test run produces three artifacts:

| Artifact | Path | What's in it |
|---|---|---|
| **HTML dashboard** | `target/reports/extent/index.html` | Pass/fail charts, category filters, per-test steps with request/response code blocks, system info. |
| **PDF report** | `target/reports/pdf/Epic-Lanka-API-Automation-Report.pdf` | Branded title band, metric cards, **donut chart**, environment table, zebra results table, and **per-test request/response evidence cards**. Footer with page numbers. |
| **Run log** | `target/logs/api-automation.log` | One line per HTTP call (`METHOD uri -> status (ms)`), bodies at DEBUG. |

How it works: a Rest Assured **filter** captures every request/response into a thread-local buffer; a TestNG **listener** mirrors each test into Extent and records results; at suite end it flushes the HTML and renders the PDF with OpenPDF + JFreeChart. All automatic — no per-test wiring.

> The reporting + retry listeners are attached on `BaseTest` (via `@Listeners`) as well as in `testng.xml`, so the reports are generated **no matter how the run is launched** — full suite, `-Dtest=`, or straight from the IDE. (Surefire ignores `<suiteXmlFiles>` when `-Dtest=` is used, which would otherwise skip the report build.)

---

## 🩹 Self-healing

The suite recovers from transient and credential failures instead of flaking, while still failing fast on real defects:

| Mechanism | Where | Behavior |
|---|---|---|
| **Transient-only retry** | `RetryAnalyzer` | Retries only network timeouts/connection errors and `5xx` responses. A wrong status (404), body mismatch, or schema violation **fails fast on attempt 1** — no masking real bugs. Toggle with `retry.transient.only`. |
| **Token refresh on 401/403** | `BaseClient.withTokenHealing` + `TokenManager` | If a write (`PUT`/`PATCH`/`DELETE`) is rejected because the token expired or was revoked mid-test, a fresh token is minted once and the call retried — keeping the CRUD chain alive. Negative `*WithoutAuth` tests bypass this, so the 403 assertions still hold. |
| **CRUD precondition recovery** | `BaseTest.createBooking` | The booking that most tests depend on is re-created up to `retry.count` extra times if creation flakes with a transient non-200, then asserted. A clean 200 returns immediately — the happy path pays nothing. |

---

## 🤖 AI agents & skills

This repo is wired for **Claude Code**. The agents/skills encode the framework's conventions so AI-generated work stays consistent.

**Agents** (`.claude/agents/`)
- **api-test-generator** — adds endpoints, tests, models, schemas that match the existing patterns.
- **api-test-reviewer** — read-only review for correctness, independence, conventions, coverage gaps.
- **test-failure-analyst** — triages a red run: real bug vs test bug vs infra/flake, with evidence.

**Skills** (`.claude/skills/`) — invoke with `/add-api-test`, `/run-api-tests`, `/triage-failures`.

Example: *"Add full coverage for booking name-filter search"* → the `add-api-test` skill drives the generator agent, wires the new class into `testng.xml`, compiles, runs, and asks the reviewer agent to sign off.

---

## ⚙️ Configuration

Defaults live in `src/test/resources/config/config.properties`. Override any key three ways (highest priority first): **`-Dkey=value`** → **environment variable** (`BASE_URI`, `AUTH_USERNAME`, …) → **`config-<env>.properties`** (via `-Denv=staging`) → the committed defaults.

| Key | Default | Purpose |
|---|---|---|
| `base.uri` | `https://restful-booker.herokuapp.com` | System under test |
| `auth.username` / `auth.password` | `admin` / `password123` | Token credentials |
| `request.timeout.ms` | `30000` | Connect/read timeout |
| `retry.count` | `2` | Auto-retry budget for flaky infra (0 disables) |
| `retry.transient.only` | `true` | Retry only transient failures (5xx/timeouts); deterministic failures fail fast. Set `false` to retry any failure |

---

## 🧪 What's covered

| Area | Tests |
|---|---|
| Health | `GET /ping` is up (201) |
| Auth | token issuance, bad-credentials rejection, token schema |
| CRUD | create + echo, get by id, list contains id, PUT replace, PATCH subset, DELETE → 404 |
| Negative / security | unknown id → 404, update/delete without token → 403 |
| Contract | create-response & booking JSON schemas |
| Data-driven | create from a JSON dataset (incl. zero-price and unicode edge cases) |

---

## 🔁 CI

`.github/workflows/ci.yml` runs on push/PR (and a weekly cron), executes `mvn -B test`, and uploads `target/reports/**`, logs, and surefire results as the **`api-automation-reports`** artifact — even when tests fail.

---

## 🛠️ Troubleshooting

- **`POST /booking` returns `418`** — restful-booker requires the `Accept` header to be *exactly* `application/json`. The framework already sets this in `BaseClient`; don't revert it.
- **Transient `5xx` / timeouts** — the demo host is a free Heroku app. `retry.count` absorbs blips (transient-only by default); re-run if needed.
- **A real failure isn't being retried** — that's intentional: `retry.transient.only=true` retries only 5xx/timeouts so genuine defects surface immediately. Set it to `false` to retry any failure.
- **`401`/`403` on a write mid-run** — handled automatically: the token is refreshed once and the call retried (`BaseClient.withTokenHealing`). Persistent 403s usually mean bad `auth.username`/`auth.password`.
- **No report after `mvn test -Dtest=…`** — fixed: listeners are attached on `BaseTest`, so reports build on every launch path. If you removed that `@Listeners`, run the full suite (`mvn test`) instead.
- **`DELETE` returns `201`** and **`/ping` returns `201`** — expected restful-booker behavior, not a bug.

---

## 📚 Sample API reference
restful-booker API docs: https://restful-booker.herokuapp.com/apidoc/index.html
