# Meeting Room Booking API – Test Automation

Automated tests for the Meeting Room Booking REST API. Scenarios are written in plain English (Gherkin) and run as real HTTP calls against the API.

**Stack:** Java 17+, Maven, Cucumber, REST Assured, JUnit 5.

## Quick start

**Requirements:** JDK 17+, Maven 3.6.3+, Docker with Compose v2.

1. Start the application. Run these commands in the delivery package folder for your machine (`linux-amd64` or `linux-arm64`):
   ```bash
   docker load -i meeting-room-booking-aut.tar
   docker compose up -d
   docker compose ps   # wait until it shows "healthy"
   ```
   To check it's running, open http://localhost:8080/api/rooms.
2. Run the tests from the project root:
   ```bash
   mvn clean test
   ```
3. Open the report in a browser: `target/cucumber-reports/cucumber.html`

## What's tested

52 test cases in 21 scenarios, covering every rule in the application specification. Every test that expects an error also checks the error message. Each scenario is tagged with its test case ID, e.g. `@TC-BK-03`.

The [test plan](TEST_PLAN.md) uses the same IDs and adds the test strategy, risks, each test case's priority and expected result, traceability to every spec rule, and what isn't automated and why.

| Feature file | What it covers | Test case IDs |
|---|---|---|
| `rooms.feature` | Listing the rooms, getting one by ID, a missing room (404), rooms can't be added, edited or removed (405) | TC-RM-01 to 04 |
| `reservations.feature` | Booking; times returned in UTC; the 15 min to 4 h duration limits, including fractions of a second and a start and end in different offsets; invalid values and missing fields (400, 404); a missing reservation (404); overlapping bookings (409); back-to-back bookings and other rooms; unique IDs; 20 identical, and 20 overlapping, bookings sent at the same moment | TC-BK-01 to 07, TC-CNF-01 and 02, TC-CON-01 and 02 |
| `availability.feature` | Free and taken slots, checking doesn't reserve the room, the same validation as booking (400, 404) | TC-AV-01 to 03 |
| `cancellation.feature` | Cancelling, a cancelled reservation no longer blocks the room, a missing reservation (404) | TC-CAN-01 to 03 |

## Options

| What | Command |
|---|---|
| Use a different API address (default `http://localhost:8080`) | `mvn clean test "-DbaseUrl=http://my-host:8080"` |
| Run only scenarios with certain tags | `mvn clean test "-Dcucumber.filter.tags=@smoke"` |

Keep the quotes. Without them, PowerShell splits `-D` arguments that contain dots.

### Tags

| Tag | Put it on | Meaning |
|---|---|---|
| `@rooms` `@reservations` `@cancellation` `@availability` | Feature | The API area. Every scenario in the file gets the tag |
| `@smoke` | Scenario | The main happy path |
| `@negative` | Scenario | Invalid input and error responses |
| `@TC-...` | Scenario | The test case ID, e.g. `@TC-BK-03`. Use it to run a single test case |
| `@wip` | Scenario | Work in progress. **Skipped by default** |

You can combine tags, e.g. `"-Dcucumber.filter.tags=@reservations and @negative"`. A filter you pass replaces the default `not @wip`. Scenarios the filter leaves out are shown as Skipped.

## Results

- **Console:** whether each step passed or failed, then `BUILD SUCCESS` or `BUILD FAILURE`.
- **`target/cucumber-reports/cucumber.html`:** the full report.
- **`target/surefire-reports/`:** JUnit XML reports, for CI tools.

When a scenario fails, the report attaches every HTTP request and response it made, under **"HTTP requests and responses"**. You can see what was sent and what the API answered without running the test again.

When a status code check fails, the message also shows the response body, so the API's reason (e.g. `employeeEmail: must not be blank`) is visible in the console.

## How it works

```
features/rooms.feature   What to test, in plain English
        ↓
steps/RoomSteps          Turns each sentence into code and checks the result
        ↓
api/RoomsApi             Sends the HTTP request
        ↓
Booking API              The application on localhost:8080
```

```
src/test/java/com/raul/booking/
├── RunCucumberTest.java          Entry point: Maven runs it, and it runs the feature files
├── api/                          HTTP calls, one class per endpoint group
│   ├── BaseApi.java              Settings every request shares: base URL, /api, JSON, HTTP recording
│   ├── RoomsApi.java             Rooms and availability
│   ├── ReservationsApi.java      Book, list, look up and cancel reservations
│   └── TestSupportApi.java       Test data reset
├── model/ReservationRequest.java The booking request body, turned into JSON
├── steps/                        Turn sentences into code and checks
│   ├── CommonSteps.java          Steps every feature uses: status code, error body, details table
│   ├── RoomSteps.java
│   ├── ReservationSteps.java
│   ├── AvailabilitySteps.java
│   ├── CancellationSteps.java
│   └── ConcurrencySteps.java     Sends many bookings at the same moment
├── context/ScenarioContext.java  What one scenario remembers: the last response, the last reservation ID, the HTTP log
├── hooks/Hooks.java              Before each scenario: reset the data. After a failure: attach the HTTP log
└── config/TestConfig.java        The API address
src/test/resources/
├── features/                     Scenarios, in Gherkin: rooms, reservations, availability, cancellation
└── junit-platform.properties     Cucumber settings: report, step package, skip @wip
```

## Adding a test

1. Write the scenario in a `.feature` file in `src/test/resources/features/`.
2. **New endpoint?** Add a method to an `api/` class. A new API class must extend `BaseApi` and call `super(context)` in its constructor, so its traffic is recorded.
3. **New sentence?** Add a step in `steps/`. Steps that several features use go in `CommonSteps`.

The data reset, HTTP logging, reports and tags apply to the new test automatically. Cucumber also finds new classes in `steps/` and `hooks/` without any setup.

## Test data

Before every scenario, the data is reset with `POST /api/test/reset`. This leaves the three predefined rooms, no reservations, and reservation IDs starting again at 1. Because of this:
- every scenario starts from the same state;
- each scenario creates the data it needs itself;
- scenarios can run in any order.

All scenarios book on the fixed date 2030-06-10, so results don't depend on the day you run them.

If the reset fails, the scenario stops before its first step:
- the application can't be reached (not started, or a wrong `baseUrl`): `Cannot reach the API at http://localhost:8080. Is the application running?`
- the reset returns an error: `test data reset failed`, followed by the response body.

## Assumptions

- The order of the room list isn't specified, so rooms are matched by ID, not by position.
- The spec says rooms can't be added, edited or removed, but not which status code to expect. The tests expect 405 Method Not Allowed, which is what the API returns, and check that the rooms are unchanged.
- The spec says what an error body contains, but not the wording of its `message`. The tests expect the messages the API returns today (e.g. `Room not found: 99`), so a reworded message fails a test even if the behaviour is still correct.

## Open questions

- Does the room list come back in a guaranteed order?
- Cancelling an already CANCELLED reservation returns 200 again, with the same body. The spec only covers an ACTIVE reservation (200) and a missing one (404). Is that intended, or should it be rejected (e.g. 409)? It isn't tested, because the expected result isn't specified.
- Bookings in the past are accepted: a booking for 2020 returns 201. The spec doesn't mention past bookings. Is that intended? It isn't tested, because the expected result isn't specified.

## Limitations

- Each rule is tested with representative cases, not every variation. For example, one non-UTC offset (`+02:00`) shows that times are compared as instants, and one case per kind of invalid input shows the 400.
- Concurrency is checked with 20 bookings sent at the same moment, once for the same slot and once for overlapping slots. It isn't a load or performance test.
- Response values are compared as text, so a field's JSON type isn't checked: `"capacity": "8"` would pass the same as `8`. Checking responses against the JSON schemas in the API docs would close this gap.
- Scenarios run one at a time, because the reset clears data for everyone. Parallel runs aren't supported.
- The suite wipes all data before each scenario. Don't run it against an application instance that others are using.
- What was left out of automation, and why, is listed in the test plan under [Not covered by automation](TEST_PLAN.md#8-not-covered-by-automation).
