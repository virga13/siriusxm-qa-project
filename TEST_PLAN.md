# Meeting Room Booking API – Test Plan

This plan defines how the Meeting Room Booking API is tested: scope, strategy, risks, test cases and traceability to the specification. All test cases are automated as Cucumber scenarios. Each scenario is tagged with its test case ID (e.g. `@TC-BK-03`), so every test case in this plan maps to exactly one scenario in the code.

**Summary**
- **System under test:** Meeting Room Booking REST API
- **Test type:** automated black-box API tests (Cucumber, REST Assured, JUnit 5)
- **Coverage:** 21 scenarios, 52 test cases. Every rule in the specification is traced to at least one test case
- **Priorities:** 10 P1, 7 P2 and 4 P3 scenarios
- **Status (2026-12-21):** 52 of 52 test cases pass. No defects found. 3 open questions for the product owner

## 1. Objective

Verify that the API meets the application specification (`APPLICATION_SPECS.md`), with the main focus on its core promise: employees can reserve meeting rooms **without double bookings**, including when requests arrive at the same time.

## 2. Scope

### In scope

All endpoints of the API:

| Endpoint | Purpose |
|---|---|
| `GET /api/rooms` | List the rooms |
| `GET /api/rooms/{id}` | Get one room |
| `GET /api/rooms/{id}/availability` | Check whether a room is free for a time slot |
| `POST /api/reservations` | Book a room |
| `GET /api/reservations` | List all reservations |
| `GET /api/reservations/{id}` | Get one reservation |
| `POST /api/reservations/{id}/cancel` | Cancel a reservation |
| `POST /api/test/reset` | Restore the initial data (test setup only) |

All rules of the specification: room data, booking validation, duration limits, overlap and concurrency rules, time zone handling, cancellation, availability, status codes and error bodies.

### Out of scope

- **Performance and load testing.** The concurrency tests verify correctness, not throughput.
- **Security and authentication.** The specification requires no sign-in.
- **Behaviour the specification doesn't define.** Such findings are raised as open questions (section 10).
- **Swagger UI, deployment and data persistence.** The specification defines the data as temporary.

## 3. Test strategy

### Approach

- **Black-box functional API testing:** the running application is tested through HTTP only, with no access to its code or database.
- **Executable specifications:** test cases are written in Gherkin, so they read as plain-English requirements, and run automatically with Maven.
- **Risk-based coverage:** the more a failure would hurt, the more test cases a rule gets. Double bookings get the most attention. Every other rule is covered by its boundaries and one case per class of invalid input.
- **Exploratory testing** complements the automated suite in the highest-risk areas: time zones, boundaries and concurrency. Any finding that exposes a realistic risk is added to the suite as a new test case.

### Test design techniques

| Technique | Applied to | Test cases |
|---|---|---|
| Boundary value analysis | Duration exactly at, and just outside, 15 minutes and 4 hours, to the millisecond. Slots that touch but don't overlap | TC-BK-03, TC-BK-07, TC-CNF-02 |
| Equivalence partitioning | One case per class of invalid input | TC-BK-04, TC-BK-06, TC-AV-03 |
| Interval overlap analysis | All five ways two slots can overlap, plus the same slot expressed in another time zone | TC-CNF-01 |
| State transition | ACTIVE to CANCELLED, and its effect on the room | TC-CAN-01, TC-CAN-02 |
| Concurrency testing | 20 bookings released at the same moment, identical and overlapping | TC-CON-01, TC-CON-02 |

### Verification

Each test checks more than the status code:
- **Successful responses:** every returned field is compared with the expected value.
- **Error responses:** the status code, all four error body fields (`timestamp`, `status`, `error`, `message`) and the exact error message.
- **Side effects:** confirmed with a separate request. A rejected booking leaves no reservation behind, an availability check leaves the room bookable, and a cancelled reservation is still returned.

### Priorities

| Priority | Meaning |
|---|---|
| P1 | A failure means a double booking, a lost booking, or a main flow that doesn't work |
| P2 | A rule is enforced incorrectly, but the data stays consistent |
| P3 | Error handling for missing items and unsupported operations |

### Test suites

Tags group the test cases into suites that can be run on their own.

| Suite | Tag | Scenarios | Test cases | Purpose |
|---|---|---|---|---|
| Smoke | `@smoke` | 4 | 4 | Quick health check: the main flow of each API area |
| Negative | `@negative` | 9 | 33 | Invalid input and error responses |
| API area | `@rooms`, `@reservations`, `@availability`, `@cancellation` | 4, 11, 3, 3 | 6, 32, 11, 3 | One area of the API |
| Single test case | `@TC-...` | 1 | 1 to 6 | One test case and all its variations |
| Full regression | (none) | 21 | 52 | The complete suite |

## 4. Risks and mitigation

| Risk | Impact | Mitigation |
|---|---|---|
| Two bookings for the same room accepted at the same moment | High | 20 simultaneous identical and overlapping bookings (TC-CON-01, TC-CON-02) |
| Overlap rules applied incorrectly | High | Every overlap shape and both touching edges (TC-CNF-01, TC-CNF-02, TC-AV-01) |
| Times compared as local clock times instead of instants | High | The same slot in another time zone; start and end in different time zones (TC-CNF-01, TC-AV-01, TC-BK-03, TC-BK-07) |
| Duration limits off by a second or less | Medium | Limits tested exactly at and just outside, to the millisecond (TC-BK-03, TC-BK-07, TC-AV-03) |
| A cancelled reservation still blocks the room | Medium | TC-CAN-02 |
| An availability check reserves the room | Medium | TC-AV-02 |
| An invalid booking is saved despite the error | Medium | Every rejected booking is followed by a check that no reservation was added (TC-BK-04, TC-BK-06, TC-BK-07, TC-CNF-01) |
| Tests influence each other through shared data | Test reliability | Data reset before every scenario; each scenario creates its own data |
| Results depend on the day of the run | Test reliability | All bookings use the fixed future date 2030-06-10 |
| The application is unavailable | Test reliability | Each scenario stops at once with a clear message if the API can't be reached |

## 5. Test environment and data

| Item | Detail |
|---|---|
| Application | Meeting Room Booking API in Docker, at `http://localhost:8080` (configurable with `-DbaseUrl`) |
| Initial data | Restored before every scenario: 3 rooms, no reservations, next reservation ID 1 |
| Dates | Fixed future date 2030-06-10. Times in UTC unless a test case is about time zones |
| Employees | `alice@example.com` and `bob@example.com`; generated addresses for the concurrency tests |
| Tools | Java 17, Maven, Cucumber 7, REST Assured 5, JUnit 5 |
| Reports | Cucumber HTML report, with every HTTP request and response attached to a failed test. JUnit XML for CI |
| Execution | `mvn clean test`. One test case: `mvn clean test "-Dcucumber.filter.tags=@TC-BK-07"` |

## 6. Test cases

| Area | Feature file | Scenarios | Test cases | P1 | P2 | P3 |
|---|---|---|---|---|---|---|
| Rooms | `rooms.feature` | 4 | 6 | 1 | 1 | 2 |
| Reservations | `reservations.feature` | 11 | 32 | 5 | 5 | 1 |
| Availability | `availability.feature` | 3 | 11 | 2 | 1 | 0 |
| Cancellation | `cancellation.feature` | 3 | 3 | 2 | 0 | 1 |
| **Total** | | **21** | **52** | **10** | **7** | **4** |

A Scenario Outline runs once for each line of test data. Each line is one test case.

### Rooms

| ID | Scenario | Test data | Expected result | P |
|---|---|---|---|---|
| TC-RM-01 | Employee sees all predefined meeting rooms | All rooms | 200. Exactly Atlas (4, Floor 1), Orion (8, Floor 2) and Phoenix (12, Floor 3) | P1 |
| TC-RM-02 | Employee retrieves a room by ID | Room 2 | 200. Orion, capacity 8, Floor 2 | P2 |
| TC-RM-03 | A room that does not exist is not found | Room 99 | 404 `Room not found: 99` | P3 |
| TC-RM-04 | Rooms cannot be added, edited or removed | `POST /rooms`<br>`PUT /rooms/1`<br>`DELETE /rooms/1` | 405 `HTTP method not allowed`. The room list is unchanged | P3 |

### Reservations

| ID | Scenario | Test data | Expected result | P |
|---|---|---|---|---|
| TC-BK-01 | Employee books an available room | Room 1, 10:00–11:00Z | 201. ID 1, the data sent, status ACTIVE. The same reservation is returned by ID | P1 |
| TC-BK-02 | Times sent with an offset are returned in UTC | 12:00–13:30+02:00 | 201. Returned as 10:00–11:30Z | P2 |
| TC-BK-03 | Bookings of exactly 15 minutes or exactly 4 hours are accepted | Exactly 15 min<br>Exactly 4 h<br>Exactly 15 min, end in another time zone | 201. One active reservation | P2 |
| TC-BK-04 | Invalid booking requests are rejected | Start equals end<br>Start after end<br>No time zone offset<br>Invalid email<br>Empty email<br>Room 99 | 400 with the message for that problem (404 `Room not found: 99` for room 99). Nothing saved | P2 |
| TC-BK-05 | A reservation that does not exist is not found | Reservation 999 | 404 `Reservation not found: 999` | P3 |
| TC-BK-06 | A booking with a required field missing is rejected | No `roomId`<br>No `employeeEmail`<br>No `startTime`<br>No `endTime` | 400 naming the missing field, e.g. `roomId: must not be null`. Nothing saved | P2 |
| TC-BK-07 | Bookings shorter than 15 minutes or longer than 4 hours are rejected | 14 min 59 s<br>14 min 59.999 s<br>4 h 0 min 1 s<br>4 h 0 min 0.001 s<br>4 h 0 min 1 s, end in another time zone | 400 `Duration must be between 15 minutes and 4 hours`. Nothing saved | P2 |
| TC-CNF-01 | A booking that overlaps an active reservation is rejected<br>*(room 1 is booked 10:00–11:00Z)* | Identical slot<br>Inside<br>Over the start<br>Over the end<br>Around<br>Same slot in +02:00 | 409 `Room already has an active reservation in this interval`. Still one active reservation | P1 |
| TC-CNF-02 | Back-to-back bookings and bookings in other rooms are allowed<br>*(room 1 is booked 10:00–11:00Z)* | Starts at 11:00<br>Ends at 10:00<br>Same slot in another room | 201. The two reservations have different IDs | P1 |
| TC-CON-01 | Only one of 20 simultaneous identical bookings succeeds | 20 bookings of room 3, 10:00–11:00Z, sent at once | One 201; nineteen 409 with the conflict message. One active reservation | P1 |
| TC-CON-02 | Only one of 20 simultaneous overlapping bookings succeeds | 20 bookings of room 3, from 10:00–11:00Z to 10:19–11:19Z, sent at once | One 201; nineteen 409 with the conflict message. One active reservation | P1 |

### Availability

| ID | Scenario | Test data | Expected result | P |
|---|---|---|---|---|
| TC-AV-01 | Availability reflects active reservations<br>*(room 1 is booked 10:00–11:00Z)* | Overlapping slot<br>Same slot in +02:00<br>Starts when the other ends<br>Same slot in another room | 200 with the room ID, and in the same order: unavailable, unavailable, available, available | P1 |
| TC-AV-02 | Checking availability does not reserve the room | Room 2, 10:00–11:00Z | 200, available. No reservation created, and the slot can then be booked | P1 |
| TC-AV-03 | Availability checks use the same validation as booking | Start equals end<br>Start after end<br>14 min 59 s<br>4 h 0 min 1 s<br>No time zone offset<br>Room 99 | 400 with the same messages as booking (404 `Room not found: 99` for room 99) | P2 |

### Cancellation

| ID | Scenario | Test data | Expected result | P |
|---|---|---|---|---|
| TC-CAN-01 | Employee cancels an active reservation | Reservation 1 | 200, status CANCELLED. Still returned by ID and in the list | P1 |
| TC-CAN-02 | A cancelled reservation no longer blocks the room<br>*(reservation 1 is cancelled)* | The same slot | Reported available, and can be booked again | P1 |
| TC-CAN-03 | Cancelling a reservation that does not exist | Reservation 999 | 404 `Reservation not found: 999` | P3 |

## 7. Requirements traceability

| Area | Specification rule | Test cases |
|---|---|---|
| Rooms | The 3 rooms exist with the given name, capacity and location; they can be listed and retrieved by ID | TC-RM-01, TC-RM-02 |
| Rooms | Rooms can't be added, edited or removed | TC-RM-04 |
| Reservations | A booking needs an existing room, a valid non-blank email, and start and end times with time zone offsets | TC-BK-04, TC-BK-06 |
| Reservations | Start must be strictly earlier than end | TC-BK-04, TC-AV-03 |
| Reservations | Duration between 15 minutes and 4 hours, inclusive | TC-BK-03, TC-BK-07, TC-AV-03 |
| Reservations | A successful booking returns 201 with a unique ID and ACTIVE status | TC-BK-01, TC-CNF-02 |
| Reservations | Two ACTIVE reservations in the same room can't overlap | TC-CNF-01, TC-AV-01 |
| Reservations | …including when requests arrive concurrently | TC-CON-01, TC-CON-02 |
| Reservations | A booking may start exactly when another ends | TC-CNF-02, TC-AV-01 |
| Reservations | Bookings in different rooms don't conflict | TC-CNF-02, TC-AV-01 |
| Reservations | Times represent actual instants | TC-CNF-01, TC-AV-01, TC-BK-03, TC-BK-07 |
| Reservations | Responses express timestamps in UTC | TC-BK-02 |
| Reservations | Invalid requests return 400 | TC-BK-04, TC-BK-06, TC-BK-07, TC-AV-03 |
| Reservations | A missing room returns 404 | TC-RM-03, TC-BK-04, TC-AV-03 |
| Reservations | A missing reservation returns 404 | TC-BK-05, TC-CAN-03 |
| Reservations | A booking conflict returns 409 | TC-CNF-01, TC-CON-01, TC-CON-02 |
| Reservations | Reservations can be listed and retrieved by ID | TC-BK-01, TC-CAN-01 |
| Reservations | The list includes cancelled reservations | TC-CAN-01 |
| Reservations | Errors are JSON objects with `timestamp`, `status`, `error` and `message` | All negative test cases, and the rejected bookings in TC-CON-01 and TC-CON-02 |
| Cancellation | Cancelling an ACTIVE reservation returns 200 with CANCELLED status | TC-CAN-01 |
| Cancellation | A cancelled reservation remains retrievable | TC-CAN-01 |
| Cancellation | A cancelled reservation no longer blocks the room | TC-CAN-02 |
| Cancellation | Cancelling a missing reservation returns 404 | TC-CAN-03 |
| Availability | Availability uses the same interval validation as booking | TC-AV-03 |
| Availability | Only ACTIVE reservations affect the result | TC-AV-01, TC-CAN-02 |
| Availability | A check returns 200 with the room ID and a boolean `available` | TC-AV-01, TC-AV-02 |
| Availability | A check doesn't reserve the room | TC-AV-02 |
| Environment | The application starts with 3 rooms, no reservations and next ID 1; the reset restores this state | All scenarios (reset before each); TC-BK-01 (first ID is 1) |

## 8. Not covered by automation

These areas are left out of the automated suite on purpose. The reason for each is given below.

| Area | Rationale |
|---|---|
| Further time zone offsets and bookings across midnight | Same equivalence class as the existing time zone cases, which already show that times are compared as instants |
| Further invalid input: other email formats, malformed JSON, wrong field types, an email of only spaces | Same equivalence class and the same 400 response as an existing case. An email of only spaces can't be expressed in a Gherkin table, which trims its cells |
| Overlaps by a single second; touching slots in other time zones | Same boundary as the touching cases in TC-CNF-02 and the time zone case in TC-CNF-01 |
| Non-numeric and negative IDs | Not defined by the specification |
| Cancelling a reservation twice; bookings in the past | The expected result isn't specified, so they are raised as open questions (section 10) |
| Who may cancel a reservation | The specification requires no sign-in, so there is no rule to test |
| JSON types of response fields | Values are compared as text. Schema validation against the OpenAPI document is the recommended next step |
| Concurrent bookings that don't conflict | The concurrency risk is a double booking, which TC-CON-01 and TC-CON-02 cover |
| Load and performance | Out of scope. The concurrency tests verify correctness, not throughput |

## 9. Entry and exit criteria

**Entry criteria**
- The application is deployed and reachable.
- The data reset returns 200.
- The test project builds.

**Exit criteria**
- All 52 test cases have been executed and pass.
- Every failure has been analysed. It is either reported as a defect, with the HTTP requests and responses from the report, or traced to a change in the specification.
- The open questions in section 10 are answered or accepted.

## 10. Assumptions and open questions

**Assumptions**

- The order of the room list isn't specified, so rooms are matched by ID, not by position.
- The spec says rooms can't be added, edited or removed, but not which status code to expect. The tests expect 405 Method Not Allowed, which is what the API returns, and check that the rooms are unchanged.
- The spec says what an error body contains, but not the wording of its `message`. The tests expect the messages the API returns today (e.g. `Room not found: 99`), so a reworded message fails a test even if the behaviour is still correct.

**Open questions**

- Does the room list come back in a guaranteed order?
- Cancelling an already CANCELLED reservation returns 200 again, with the same body. The spec only covers an ACTIVE reservation (200) and a missing one (404). Is that intended, or should it be rejected (e.g. 409)? It isn't tested, because the expected result isn't specified.
- Bookings in the past are accepted: a booking for 2020 returns 201. The spec doesn't mention past bookings. Is that intended? It isn't tested, because the expected result isn't specified.
