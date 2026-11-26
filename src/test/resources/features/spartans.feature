Feature: Spartan requests

  @authenticated
  Scenario: Spartan list returns a collection
    When I request the Spartan list
    Then the API response status is 200
    And the response body is a JSON array
    And the response body contains at least one Spartan

  @authenticated
  Scenario: Existing Spartan returns expected fields and types
    When I request Spartan with ID "1"
    Then the API response status is 200
    And the response field "id" is the number 1
    And the response field "firstName" is a non-empty string
    And the response field "lastName" is a non-empty string
    And the response field "university" is a string
    And the response field "degree" is a string
    And the response field "course" is a string
    And the response field "courseId" is a number
    And the response field "graduated" is a boolean

  @authenticated
  Scenario: Non-numeric Spartan ID returns a validation error
    When I request Spartan with ID "abc"
    Then the API response status is 400
    And the response content type is JSON
    And the validation error identifies the id field

  @authenticated
  Scenario: Missing Spartan returns no content
    When I request Spartan with ID "8754"
    Then the API response status is 204
    And the response body is empty