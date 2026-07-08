package com.ionut.bdd.steps;

import com.ionut.bdd.api.BankingMockApi.TransferResponse;
import com.ionut.bdd.context.ScenarioContext;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.math.BigDecimal;

import static org.testng.Assert.*;

/**
 * Transfer-related step definitions.
 *
 * Demonstrates: numeric parameters captured as String (then converted via
 * the BigDecimal(String) constructor for monetary precision), multi-parameter
 * steps, and "Then" verifications that go BEYOND the immediate response
 * (fee ledger, audit log, notifications) - typical for banking where side
 * effects matter as much as the response.
 */
public class TransferSteps {

    private final ScenarioContext context;

    // Remember the accounts of the last transfer so audit checks can be specific.
    private String lastFromAccount;
    private String lastToAccount;

    public TransferSteps(ScenarioContext context) {
        this.context = context;
    }

    @When("the user initiates a transfer of {string} EUR from {string} to {string} with description {string}")
    public void initiateTransfer(String amount, String fromAccount, String toAccount, String description) {
        this.lastFromAccount = fromAccount;
        this.lastToAccount = toAccount;

        TransferResponse response = context.api().transfer(
                fromAccount,
                toAccount,
                new BigDecimal(amount),   // String constructor - no float artifacts
                description,
                context.getCurrentUser()
        );
        context.setLastTransferResponse(response);
        context.setLastStatusCode(response.statusCode());
    }

    @Then("the transfer should be confirmed with status {string}")
    public void transferConfirmed(String expectedStatus) {
        TransferResponse r = context.getLastTransferResponse();
        assertEquals(r.statusCode(), 200, "Expected HTTP 200 on successful transfer");
        assertEquals(r.status(), expectedStatus, "Transfer status mismatch");
        assertNotNull(r.transactionId(), "Transaction ID should be returned");
    }

    @Then("the transfer should be rejected with error {string}")
    public void transferRejected(String expectedError) {
        TransferResponse r = context.getLastTransferResponse();
        assertNotEquals(r.statusCode(), 200, "Expected a non-200 status for rejected transfer");
        assertEquals(r.status(), expectedError, "Error code mismatch");
    }

    /**
     * Verifies the fee was actually recorded in the ledger for the right
     * account and amount - not just that "a transaction happened".
     */
    @Then("a fee of {string} EUR should be charged to {string}")
    public void feeShouldBeCharged(String expectedFee, String accountId) {
        BigDecimal actualFee = context.api().feeChargedTo(accountId);
        assertNotNull(actualFee, "No fee was recorded for account " + accountId);
        assertEquals(actualFee.compareTo(new BigDecimal(expectedFee)), 0,
                "Fee mismatch for " + accountId
                        + ". Expected " + expectedFee + " but got " + actualFee);
    }

    @Then("an audit log entry should exist for the transfer with operation {string}")
    public void auditLogShouldExist(String operation) {
        assertTrue(
                context.api().hasAuditEntry(operation, lastFromAccount, lastToAccount),
                "Expected an audit entry with operation " + operation
                        + " from " + lastFromAccount + " to " + lastToAccount);
    }

    @Then("no audit log entry should be created for this transfer")
    public void noAuditLog() {
        // Rejected transfers must NOT leave an audit trail (otherwise we'd be
        // logging garbage and triggering noisy downstream alerts).
        assertEquals(context.api().auditEntryCount(), 0,
                "No audit entries expected for rejected transfer");
    }

    @Then("a notification should be sent to {string} with type {string}")
    public void notificationShouldBeSent(String user, String type) {
        assertTrue(context.api().hasNotification(user, type),
                "Expected a " + type + " notification for user " + user);
    }
}
