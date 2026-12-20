# Meeting Room Booking API – Automated Tests

Automated REST API tests for the Meeting Room Booking application, written with **Java, Maven, Cucumber (Gherkin) and REST Assured**.

## Tech stack

| Library | Purpose |
|---|---|
| Cucumber (`cucumber-java`) | Gherkin scenarios and step definitions |
| Cucumber JUnit Platform engine + JUnit Platform Suite | Run Cucumber through JUnit 5, so Maven Surefire can execute it |
| Cucumber PicoContainer | Dependency injection: shares state and API clients between step classes |
| REST Assured | HTTP client for calling the API |
| Jackson Databind | Converts Java objects to and from JSON request and response bodies |
| JUnit Jupiter API | Assertions |
| Maven Surefire | Runs the tests during `mvn test` |

Library versions are managed in `pom.xml`. Cucumber and JUnit modules are kept in sync through their BOMs.

## Prerequisites

| Tool | Version |
|---|---|
| JDK | 17 or later (tested with 21) |
| Maven | 3.6.3 or later (tested with 3.10.3) |
| Docker | Docker Desktop or Docker Engine with Compose v2, to run the application under test |

The application under test must be running and healthy before you start the tests. From the folder of the delivery package that matches your Docker architecture (`linux-amd64` or `linux-arm64`):

```bash
docker load -i meeting-room-booking-aut.tar
docker compose up -d
docker compose ps          # wait until the service is "healthy"
```

Check that the API is responding: http://localhost:8080/api/rooms

## Running the tests

From the project root (the folder containing `pom.xml`):

```bash
mvn clean test
```

### Using a different API address

The base URL defaults to `http://localhost:8080`. To override it:

```bash
mvn clean test -DbaseUrl=http://my-host:8080
```

> **Windows PowerShell:** wrap the whole `-D` argument in quotes, e.g. `mvn clean test "-DbaseUrl=http://my-host:8080"`. Otherwise PowerShell can split arguments that contain dots.

### Running a subset (tags)

| Tag | Put it on | Meaning |
|---|---|---|
| `@rooms`, `@reservations`, `@cancellation`, `@availability` | `Feature:` line | The area of the API. Every scenario in the file inherits it |
| `@smoke` | `Scenario:` line | The main happy path of a feature: a quick health check |
| `@negative` | `Scenario:` line | Invalid input and error responses (400, 404, 409) |
| `@wip` | `Scenario:` line | Work in progress. **Skipped by default** (`cucumber.filter.tags=not @wip` in `junit-platform.properties`) |

```bash
mvn clean test "-Dcucumber.filter.tags=@smoke"
mvn clean test "-Dcucumber.filter.tags=@reservations and @negative"
mvn clean test "-Dcucumber.filter.tags=not @wip and not @negative"
```

A `-Dcucumber.filter.tags` value replaces the default filter. Scenarios that don't match are shown as **Skipped** in the summary. That's how the Cucumber engine reports filtered-out scenarios, not an error.

## Test results

| Where | What |
|---|---|
| Console | Each scenario and step, green (passed) or red (failed), followed by a summary and `BUILD SUCCESS` / `BUILD FAILURE` |
| `target/cucumber-reports/cucumber.html` | HTML report with every feature, scenario, step and failure message. Open it in a browser |
| `target/surefire-reports/` | JUnit XML and text reports, for CI tools |

The `target/` folder is recreated on every `mvn clean test`, so reports always come from the latest run.

### When a scenario fails

Every HTTP request and response a scenario makes is recorded: method, URL, headers and body, including the data reset. If the scenario fails, this log is attached to it in the HTML report as **"HTTP requests and responses"**, so you can see exactly what was sent and what the API answered, such as its error message, without re-running anything. The console shows `Embedding HTTP requests and responses` at that point. Passing scenarios get no attachment, to keep the report small.

## Project structure

```
src/test/java/com/raul/booking/
├── RunCucumberTest.java       # Entry point: tells Maven (Surefire) to run Cucumber on the features folder
├── config/TestConfig.java     # Run-time settings (base URL)
├── context/ScenarioContext.java  # State shared within one scenario: last response, HTTP log
├── hooks/Hooks.java           # Before each scenario: reset data. After a failed one: attach the HTTP log
├── api/                       # HTTP clients: one class per endpoint group, all URL/JSON details live here
│   ├── BaseApi.java           #   Common setup: base URL, /api prefix, JSON, HTTP logging
│   ├── RoomsApi.java          #   /api/rooms
│   └── TestSupportApi.java    #   /api/test/reset
└── steps/                     # Step definitions: translate Gherkin into API calls and assertions
    ├── CommonSteps.java       #   Steps shared by all features (e.g. response status)
    └── RoomSteps.java
src/test/resources/
├── features/                  # Gherkin scenarios (business behaviour, readable without Java)
│   └── rooms.feature
└── junit-platform.properties  # Cucumber settings: report plugins and step definition package
```

### How the layers work together

**Feature file** (what the business expects) → **step definitions** (translate and assert) → **API clients** (HTTP details) → REST Assured.

- A new endpoint gets a method in an `api/` class. A new API class extends `BaseApi` and has a constructor that takes `ScenarioContext` and calls `super(context)`. That's what records its requests in the failure log.
- A new behaviour gets a scenario in a `.feature` file, plus step definitions if its steps don't exist yet.
- Steps that several features need (status codes, error bodies) go in `CommonSteps`.
- Step classes share data through `ScenarioContext`. PicoContainer creates a fresh one for every scenario, so nothing leaks between scenarios.
- Classes in `hooks/` and `steps/` are found automatically, because they are under the package set in `cucumber.glue` (`com.raul.booking`).

## Test data and independence

Before **every** scenario, `Hooks` calls `POST /api/test/reset`. This restores the three predefined rooms, deletes all reservations and resets the next reservation ID to 1. As a result:

- Each scenario starts from the same known state, so scenarios can run in any order and the suite can be re-run without restarting the application.
- Scenarios create the data they need themselves (for example, a booking in a `Given` step) instead of relying on data left behind by another scenario.
- If the reset fails (for example, the application is down), the scenario stops immediately with the message `test data reset failed`.

## Assumptions

- The order of the room list is not specified, so rooms are matched by ID, not by position in the list.

## Clarification questions

- Is the room list guaranteed to be returned in a particular order (for example by ID)?
- What should happen when an already CANCELLED reservation is cancelled again? The specification only defines cancelling an ACTIVE reservation (200) and a missing one (404).
- Can reservations be created for times in the past?

## Known gaps and limitations

- Coverage currently includes listing rooms only. Reservations, cancellation and availability scenarios are in progress.
- Because the data reset is global, scenarios must run one at a time. Parallel execution is not supported.
- The suite wipes all application data before every scenario. Do not run it against an application instance that other people or other test runs are using at the same time.
