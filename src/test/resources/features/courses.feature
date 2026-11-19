Feature: Course requests

  Scenario: Request the course list without authentication
    When I request the course list without authentication
    Then an API response is received
    And no authentication token is stored
    And the API response status is 200