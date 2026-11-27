Feature: Spartan requests

  @authenticated
  Scenario: Spartan list returns a collection
    When I request the Spartan list
    Then the API response status is 200
    And the response body is a JSON array
    And the response body contains at least one Spartan

  @authenticated
  Scenario: Existing Spartan returns expected fields and types
    When I request an existing Spartan selected from the Spartan list
    Then the API response status is 200
    And the response field "id" is a positive number
    And the response field "firstName" is a non-empty string
    And the response field "lastName" is a non-empty string
    And the response field "university" is a string
    And the response field "degree" is a string
    And the response field "course" is a string
    And the optional response field "stream" is absent, null, or a string
    And the optional response field "links" is absent, null, or an array of Link objects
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

  @authenticated
  Scenario: Valid Spartan creation returns success and creates a retrievable record
    Given I load the "post500Observed" Spartan test record with unique names
    When I submit the Spartan creation request
    And I retrieve the Spartan by those test names
    Then the retrieved Spartan has those names
    And the create response status is 200

  @authenticated
  Scenario: Updating a Spartan persists the changed field
    Given I load the "post500Observed" Spartan test record with unique names
    When I submit the Spartan creation request
    And I retrieve the Spartan by those test names
    And I update the retrieved Spartan's degree to "Updated Computer Science"
    Then the update response status is 204
    When I retrieve the Spartan by its created ID
    Then the retrieved Spartan's degree is "Updated Computer Science"

  @authenticated
  Scenario: Deleting a Spartan removes it
    Given I load the "post500Observed" Spartan test record with unique names
    When I submit the Spartan creation request
    And I retrieve the Spartan by those test names
    When I delete the Spartan by its created ID
    Then the delete response status is 204
    When I retrieve the Spartan by its created ID
    Then the API response status is 204
    And the response body is empty

  @authenticated
  Scenario Outline: Spartan names enforce the 6-to-50-character limit
    Given I load the "post500Observed" Spartan test record with unique names
    And I set "<nameField>" to a unique value of length <length>
    When I submit the Spartan creation request
    Then a Spartan matching those test names is "<recordOutcome>"
    And the create response status is <expectedStatus>

    Examples:
      | nameField | length | recordOutcome | expectedStatus |
      | firstName | 5      | not found     | 400            |
      | firstName | 6      | found         | 200            |
      | firstName | 50     | found         | 200            |
      | firstName | 51     | not found     | 400            |
      | lastName  | 5      | not found     | 400            |
      | lastName  | 6      | found         | 200            |
      | lastName  | 50     | found         | 200            |
      | lastName  | 51     | not found     | 400            |

  @authenticated
  Scenario Outline: Missing required Spartan name is rejected without creating a record
    Given I load the "post500Observed" Spartan test record with unique names
    And I remove the "<missingField>" field from the Spartan request
    When I submit the Spartan creation request
    Then the create response status is 400
    And the validation error identifies the "<errorField>" field
    And no Spartan matching the remaining test name is found

    Examples:
      | missingField | errorField |
      | firstName    | FirstName  |
      | lastName     | LastName   |

  @authenticated
  Scenario: String value for graduated is rejected without creating a Spartan
    Given I load the "post500Observed" Spartan test record with unique names
    And I set "graduated" to the string "false"
    When I submit the Spartan creation request
    Then the create response status is 400
    And a Spartan matching those test names is "not found"

  @authenticated
  Scenario: Nonexistent course reference is rejected without creating a Spartan
    Given I load the "post500Observed" Spartan test record with unique names
    And I set the course reference to a non-existent ID
    When I submit the Spartan creation request
    Then the create response status is 400
    And a Spartan matching those test names is "not found"

  @authenticated
  Scenario: Null Course is rejected as a required field
    Given I load the "post500Observed" Spartan test record with unique names
    And I set the course field to null and courseId to 999999
    When I submit the Spartan creation request
    Then the create response status is 400
    And the validation error identifies the "Course" field
    And a Spartan matching those test names is "not found"