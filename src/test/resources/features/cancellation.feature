@cancellation
Feature: Cancelling a reservation
  Employees can cancel an active reservation. A cancelled reservation stays visible but no longer blocks the room.

  @smoke @TC-CAN-01
  Scenario: Employee cancels an active reservation
    Given "alice@example.com" has booked room 1 from "2030-06-10T10:00:00Z" to "2030-06-10T11:00:00Z"
    When the employee cancels the reservation
    Then the response status is 200
    And the reservation details are:
      | id | roomId | employeeEmail     | startTime            | endTime              | status    |
      | 1  | 1      | alice@example.com | 2030-06-10T10:00:00Z | 2030-06-10T11:00:00Z | CANCELLED |
    And the same reservation is returned when it is looked up by ID
    And the reservation list contains the same reservation

  @TC-CAN-02
  Scenario: A cancelled reservation no longer blocks the room
    Given "alice@example.com" has booked room 1 from "2030-06-10T10:00:00Z" to "2030-06-10T11:00:00Z"
    And the reservation has been cancelled
    When the employee checks if room 1 is available from "2030-06-10T10:00:00Z" to "2030-06-10T11:00:00Z"
    Then the response status is 200
    And room 1 is reported as available
    And "bob@example.com" can book room 1 from "2030-06-10T10:00:00Z" to "2030-06-10T11:00:00Z"

  @negative @TC-CAN-03
  Scenario: Cancelling a reservation that does not exist
    When the employee cancels reservation 999
    Then the request is rejected with status 404 and the message "Reservation not found: 999"
