@rooms
Feature: Meeting rooms
  Employees can see which meeting rooms exist before booking one.

  @smoke @TC-RM-01
  Scenario: Employee sees all predefined meeting rooms
    When the employee requests the list of meeting rooms
    Then the response status is 200
    And the employee sees exactly these rooms:
      | id | name    | capacity | location |
      | 1  | Atlas   | 4        | Floor 1  |
      | 2  | Orion   | 8        | Floor 2  |
      | 3  | Phoenix | 12       | Floor 3  |

  @TC-RM-02
  Scenario: Employee retrieves a room by ID
    When the employee requests room 2
    Then the response status is 200
    And the room details are:
      | id | name  | capacity | location |
      | 2  | Orion | 8        | Floor 2  |

  @negative @TC-RM-03
  Scenario: A room that does not exist is not found
    When the employee requests room 99
    Then the request is rejected with status 404 and the message "Room not found: 99"

  @negative @TC-RM-04
  Scenario Outline: Rooms cannot be added, edited or removed
    When the employee sends a <method> request to "<path>"
    Then the request is rejected with status 405 and the message "HTTP method not allowed"
    And the room list still shows exactly these rooms:
      | id | name    | capacity | location |
      | 1  | Atlas   | 4        | Floor 1  |
      | 2  | Orion   | 8        | Floor 2  |
      | 3  | Phoenix | 12       | Floor 3  |

    Examples:
      | action | method | path     |
      | add    | POST   | /rooms   |
      | edit   | PUT    | /rooms/1 |
      | remove | DELETE | /rooms/1 |
