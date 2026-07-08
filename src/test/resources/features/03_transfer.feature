Feature: Money transfer between accounts
  As an authenticated banking customer
  I want to transfer money to another account
  So that I can pay beneficiaries and manage my finances

  # This feature shows a COMPLEX multi-step scenario:
  # 1. Background pre-setup (platform + test accounts seeded)
  # 2. Authentication step
  # 3. Several preparation steps (verify balances, add beneficiary)
  # 4. The actual transfer action
  # 5. Multiple verifications (debit, credit, fee, audit log, notification)

  Background:
    Given the banking platform is available
    And the following accounts exist in the system:
      | accountId | owner     | balance | currency |
      | ACC-001   | ionut     | 5000.00 | EUR      |
      | ACC-002   | anamaria  | 1200.00 | EUR      |
      | ACC-003   | external  |  100.00 | EUR      |

  @transfer @regression
  Scenario: Successful EUR transfer with fee, audit log and notification
    # --- Setup & authentication ---
    Given the user is on the login page
    When the user logs in with username "ionut" and password "valid123"
    Then the login should be successful

    # --- Pre-transfer verifications ---
    When the user requests the balance for account "ACC-001"
    Then the response status should be 200
    And the balance should be "5000.00" EUR

    # --- Add beneficiary before transferring ---
    When the user adds a new beneficiary with:
      | name           | accountId | bank        |
      | Anamaria Test  | ACC-002   | DemoBank RO |
    Then the beneficiary should be saved successfully

    # --- Perform transfer ---
    When the user initiates a transfer of "250.00" EUR from "ACC-001" to "ACC-002" with description "Rent share"
    Then the transfer should be confirmed with status "COMPLETED"

    # --- Post-transfer verifications (multiple, business-relevant) ---
    And a fee of "1.00" EUR should be charged to "ACC-001"
    And the balance of "ACC-001" should be "4749.00" EUR
    And the balance of "ACC-002" should be "1450.00" EUR
    And an audit log entry should exist for the transfer with operation "TRANSFER_OUT"
    And a notification should be sent to "ionut" with type "TRANSFER_CONFIRMATION"

  @transfer @regression @negative
  Scenario: Transfer rejected due to insufficient funds
    Given the user is on the login page
    When the user logs in with username "ionut" and password "valid123"
    Then the login should be successful

    When the user initiates a transfer of "10000.00" EUR from "ACC-001" to "ACC-002" with description "Too much"
    Then the transfer should be rejected with error "INSUFFICIENT_FUNDS"
    And the balance of "ACC-001" should remain "5000.00" EUR
    And no audit log entry should be created for this transfer
