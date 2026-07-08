Feature: User authentication
  As a registered banking customer
  I want to log into the platform
  So that I can access my accounts and perform operations

  # @smoke = critical tests, run on every PR
  # @auth = grouped by functional area

  Background:
    Given the banking platform is available

  @smoke @auth
  Scenario: Successful login with valid credentials
    Given the user is on the login page
    When the user logs in with username "ionut" and password "valid123"
    Then the login should be successful
    And the user should be redirected to the dashboard

  @auth
  Scenario Outline: Failed login attempts with invalid credentials
    Given the user is on the login page
    When the user logs in with username "<username>" and password "<password>"
    Then the login should fail with error "<errorMessage>"

    Examples:
      | username | password    | errorMessage              |
      | ionut    | wrongPass   | Invalid credentials       |
      | unknown  | valid123    | Invalid credentials       |
      |          | valid123    | Username is required      |
      | ionut    |             | Password is required      |
