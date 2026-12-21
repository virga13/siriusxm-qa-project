@reservations
Feature: Booking a meeting room
  Employees can reserve a room for a time slot. Two active reservations in the same room never overlap.

  @smoke @TC-BK-01
  Scenario: Employee books an available room
    When "alice@example.com" books room 1 from "2030-06-10T10:00:00Z" to "2030-06-10T11:00:00Z"
    Then the response status is 201
    And the reservation details are:
      | id | roomId | employeeEmail     | startTime            | endTime              | status |
      | 1  | 1      | alice@example.com | 2030-06-10T10:00:00Z | 2030-06-10T11:00:00Z | ACTIVE |
    And the same reservation is returned when it is looked up by ID

  @TC-BK-02
  Scenario: Times sent with an offset are returned in UTC
    When "alice@example.com" books room 2 from "2030-06-10T12:00:00+02:00" to "2030-06-10T13:30:00+02:00"
    Then the response status is 201
    And the reservation details are:
      | startTime            | endTime              |
      | 2030-06-10T10:00:00Z | 2030-06-10T11:30:00Z |

  @TC-BK-03
  Scenario Outline: Bookings of exactly 15 minutes or exactly 4 hours are accepted
    When "alice@example.com" books room 3 from "<start>" to "<end>"
    Then the response status is 201
    And room 3 has 1 active reservation

    Examples:
      | duration                              | start                     | end                  |
      | exactly 15 min                        | 2030-06-10T10:00:00Z      | 2030-06-10T10:15:00Z |
      | exactly 4 h                           | 2030-06-10T10:00:00Z      | 2030-06-10T14:00:00Z |
      | exactly 15 min, end in another offset | 2030-06-10T10:00:00+02:00 | 2030-06-10T08:15:00Z |

  @negative @TC-BK-04
  Scenario Outline: Invalid booking requests are rejected
    When "<email>" books room <room> from "<start>" to "<end>"
    Then the request is rejected with status <status> and the message "<message>"
    And no reservation has been created

    Examples:
      | problem             | email             | room | start                | end                  | status | message                                                                                      |
      | start equals end    | alice@example.com | 1    | 2030-06-10T10:00:00Z | 2030-06-10T10:00:00Z | 400    | startTime must be strictly earlier than endTime                                              |
      | start after end     | alice@example.com | 1    | 2030-06-10T11:00:00Z | 2030-06-10T10:00:00Z | 400    | startTime must be strictly earlier than endTime                                              |
      | no timezone offset  | alice@example.com | 1    | 2030-06-10T10:00:00  | 2030-06-10T11:00:00  | 400    | Invalid request: check required fields, parameter types and ISO 8601 timestamps with offsets |
      | invalid email       | alice.example.com | 1    | 2030-06-10T10:00:00Z | 2030-06-10T11:00:00Z | 400    | employeeEmail: must be a well-formed email address                                           |
      | empty email         |                   | 1    | 2030-06-10T10:00:00Z | 2030-06-10T11:00:00Z | 400    | employeeEmail: must not be blank                                                             |
      | room does not exist | alice@example.com | 99   | 2030-06-10T10:00:00Z | 2030-06-10T11:00:00Z | 404    | Room not found: 99                                                                           |

  @negative @TC-BK-05
  Scenario: A reservation that does not exist is not found
    When the employee requests reservation 999
    Then the request is rejected with status 404 and the message "Reservation not found: 999"

  @negative @TC-BK-06
  Scenario Outline: A booking with a required field missing is rejected
    When an otherwise valid booking is sent without the "<field>" field
    Then the request is rejected with status 400 and the message "<message>"
    And no reservation has been created

    Examples:
      | field         | message                          |
      | roomId        | roomId: must not be null         |
      | employeeEmail | employeeEmail: must not be blank |
      | startTime     | startTime: must not be null      |
      | endTime       | endTime: must not be null        |

  @negative @TC-BK-07
  Scenario Outline: Bookings shorter than 15 minutes or longer than 4 hours are rejected
    When "alice@example.com" books room 3 from "<start>" to "<end>"
    Then the request is rejected with status 400 and the message "Duration must be between 15 minutes and 4 hours"
    And no reservation has been created

    Examples:
      | duration                             | start                     | end                      |
      | 14 min 59 s                          | 2030-06-10T10:00:00Z      | 2030-06-10T10:14:59Z     |
      | 14 min 59.999 s                      | 2030-06-10T10:00:00Z      | 2030-06-10T10:14:59.999Z |
      | 4 h 0 min 1 s                        | 2030-06-10T10:00:00Z      | 2030-06-10T14:00:01Z     |
      | 4 h 0 min 0.001 s                    | 2030-06-10T10:00:00Z      | 2030-06-10T14:00:00.001Z |
      | 4 h 0 min 1 s, end in another offset | 2030-06-10T10:00:00+02:00 | 2030-06-10T12:00:01Z     |

  @negative @TC-CNF-01
  Scenario Outline: A booking that overlaps an active reservation is rejected
    Given "alice@example.com" has booked room 1 from "2030-06-10T10:00:00Z" to "2030-06-10T11:00:00Z"
    When "bob@example.com" books room 1 from "<start>" to "<end>"
    Then the request is rejected with status 409 and the message "Room already has an active reservation in this interval"
    And room 1 has 1 active reservation

    Examples:
      | overlap             | start                     | end                       |
      | identical slot      | 2030-06-10T10:00:00Z      | 2030-06-10T11:00:00Z      |
      | inside              | 2030-06-10T10:15:00Z      | 2030-06-10T10:45:00Z      |
      | overlaps the start  | 2030-06-10T09:30:00Z      | 2030-06-10T10:30:00Z      |
      | overlaps the end    | 2030-06-10T10:30:00Z      | 2030-06-10T11:30:00Z      |
      | surrounds           | 2030-06-10T09:00:00Z      | 2030-06-10T12:00:00Z      |
      | same slot in +02:00 | 2030-06-10T12:00:00+02:00 | 2030-06-10T13:00:00+02:00 |

  @TC-CNF-02
  Scenario Outline: Back-to-back bookings and bookings in other rooms are allowed
    Given "alice@example.com" has booked room 1 from "2030-06-10T10:00:00Z" to "2030-06-10T11:00:00Z"
    When "bob@example.com" books room <room> from "<start>" to "<end>"
    Then the response status is 201
    And the 2 reservations have different IDs

    Examples:
      | case                       | room | start                | end                  |
      | starts when the other ends | 1    | 2030-06-10T11:00:00Z | 2030-06-10T12:00:00Z |
      | ends when the other starts | 1    | 2030-06-10T09:00:00Z | 2030-06-10T10:00:00Z |
      | same slot in another room  | 2    | 2030-06-10T10:00:00Z | 2030-06-10T11:00:00Z |

  @TC-CON-01
  Scenario: Only one of 20 simultaneous identical bookings succeeds
    When 20 employees book room 3 from "2030-06-10T10:00:00Z" to "2030-06-10T11:00:00Z" at the same time
    Then exactly 1 of the bookings is accepted
    And all other bookings are rejected with status 409 and the message "Room already has an active reservation in this interval"
    And room 3 has 1 active reservation

  @TC-CON-02
  Scenario: Only one of 20 simultaneous overlapping bookings succeeds
    When 20 employees book room 3 from "2030-06-10T10:00:00Z" to "2030-06-10T11:00:00Z" at the same time, each slot 1 minute later than the one before
    Then exactly 1 of the bookings is accepted
    And all other bookings are rejected with status 409 and the message "Room already has an active reservation in this interval"
    And room 3 has 1 active reservation
