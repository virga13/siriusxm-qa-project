@rooms
Feature: Meeting rooms
  Employees can see which meeting rooms exist before booking one.

  @smoke
  Scenario: Employee sees all predefined meeting rooms
    When the employee requests the list of meeting rooms
    Then the response status is 200
    And the employee sees exactly these rooms:
      | id | name    | capacity | location |
      | 1  | Atlas   | 4        | Floor 1  |
      | 2  | Orion   | 8        | Floor 2  |
      | 3  | Phoenix | 12       | Floor 3  |
