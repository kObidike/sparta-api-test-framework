Feature: Course requests

  Scenario: Request the course list without authentication
    When I request the course list without authentication
    Then an API response is received
    And no authentication token is stored
    And the API response status is 200

  @authenticated
  Scenario: Course list returns a collection with expected field types
    When I request the course list
    Then the API response status is 200
    And the response content type is JSON
    And the response body is a collection of courses
    And each course has an integer id
    And each course has a string name
    And each course has a string stream
    And each course has a string trainer
    And each course has a list of Spartan names
    And each course has string startDate and endDate fields

  @authenticated
  Scenario: Existing course returns expected fields and types
    When I request course 1
    Then the API response status is 200
    And the response content type is JSON
    And the course id is 1
    And the course name is "TECH 300"
    And the course stream is "C# Dev"
    And the course trainer is "Phil Windridge"
    And the Spartans field is a list of strings
    And the startDate field is a string
    And the endDate field is a string

  @authenticated
  Scenario: Non-existent numeric course ID returns no content
    When I request course 999999
    Then the API response status is 204

  @authenticated
  Scenario: Non-numeric course ID returns a validation error
    When I request course with ID "abc"
    Then the API response status is 400
    And the response content type is JSON
    And the validation error identifies the id field

  Scenario: Course list remains callable without authentication
    When I request the course list without authentication
    Then an API response is received
    And no authentication token is stored
    And the API response status is 200
    And the response content type is JSON