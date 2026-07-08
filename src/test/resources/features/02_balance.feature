Feature: Account balance lookup
  As an authenticated banking customer
  I want to check my account balance
  So that I know my available funds

  Background:
    Given the banking platform is available
    And the following accounts exist in the system:
      | accountId | owner | balance | currency |
      | ACC-001   | ionut | 5000.00 | EUR      |
    And the user "ionut" is authenticated

  @smoke @account
  Scenario: Retrieve current balance for primary account
    When the user requests the balance for account "ACC-001"
    Then the response status should be 200
    And the response should contain the account balance in EUR
    And the balance should be "5000.00" EUR
