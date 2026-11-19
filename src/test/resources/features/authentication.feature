Feature: Authentication

  @authenticated
  Scenario: Valid credentials return success and a token
    Then the login response is successful and contains a token

  Scenario: Invalid credentials are rejected
    When I submit invalid login credentials
    Then the login response status is 401

  Scenario: Missing credentials are rejected
    When I submit login without credentials
    Then the login response status is 400

  Scenario: Protected endpoint behavior with an invalid token
    When I request courses with an invalid token
    Then the API response status is 200