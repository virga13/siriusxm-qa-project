@availability
Feature: Checking room availability
  Employees can check whether a room is free for a time slot before booking it.

  @TC-AV-01
  Scenario Outline: Availability reflects active reservations
    Given "alice@example.com" has booked room 1 from "2030-06-10T10:00:00Z" to "2030-06-10T11:00:00Z"
    When the employee checks if room <room> is available from "<start>" to "<end>"
    Then the response status is 200
    And room <room> is reported as <result>

    Examples:
      | case                       | room | start                     | end                       | result      |
      | overlapping slot           | 1    | 2030-06-10T10:30:00Z      | 2030-06-10T11:30:00Z      | unavailable |
      | same slot in +02:00        | 1    | 2030-06-10T12:00:00+02:00 | 2030-06-10T13:00:00+02:00 | unavailable |
      | starts when the other ends | 1    | 2030-06-10T11:00:00Z      | 2030-06-10T12:00:00Z      | available   |
      | same slot in another room  | 2    | 2030-06-10T10:00:00Z      | 2030-06-10T11:00:00Z      | available   |

  @smoke @TC-AV-02
  Scenario: Checking availability does not reserve the room
    When the employee checks if room 2 is available from "2030-06-10T10:00:00Z" to "2030-06-10T11:00:00Z"
    Then the response status is 200
    And room 2 is reported as available
    And no reservation has been created
    And "bob@example.com" can book room 2 from "2030-06-10T10:00:00Z" to "2030-06-10T11:00:00Z"

  @negative @TC-AV-03
  Scenario Outline: Availability checks use the same validation as booking
    When the employee checks if room <room> is available from "<start>" to "<end>"
    Then the request is rejected with status <status> and the message "<message>"

    Examples:
      | problem             | room | start                | end                  | status | message                                                                                      |
      | start equals end    | 1    | 2030-06-10T10:00:00Z | 2030-06-10T10:00:00Z | 400    | startTime must be strictly earlier than endTime                                              |
      | start after end     | 1    | 2030-06-10T11:00:00Z | 2030-06-10T10:00:00Z | 400    | startTime must be strictly earlier than endTime                                              |
      | 14 min 59 s         | 1    | 2030-06-10T10:00:00Z | 2030-06-10T10:14:59Z | 400    | Duration must be between 15 minutes and 4 hours                                              |
      | 4 h 0 min 1 s       | 1    | 2030-06-10T10:00:00Z | 2030-06-10T14:00:01Z | 400    | Duration must be between 15 minutes and 4 hours                                              |
      | no timezone offset  | 1    | 2030-06-10T10:00:00  | 2030-06-10T11:00:00  | 400    | Invalid request: check required fields, parameter types and ISO 8601 timestamps with offsets |
      | room does not exist | 99   | 2030-06-10T10:00:00Z | 2030-06-10T11:00:00Z | 404    | Room not found: 99                                                                           |
