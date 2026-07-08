package com.ionut.bdd.steps;

import com.ionut.bdd.api.BankingMockApi.BalanceResponse;
import com.ionut.bdd.api.BankingMockApi.BeneficiaryResponse;
import com.ionut.bdd.context.ScenarioContext;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.math.BigDecimal;
import java.util.Map;

import static org.testng.Assert.*;

public class AccountSteps {

    private final ScenarioContext context;

    public AccountSteps(ScenarioContext context) {
        this.context = context;
    }

    @When("the user requests the balance for account {string}")
    public void requestBalance(String accountId) {
        BalanceResponse response = context.api().getBalance(accountId);
        context.setLastBalanceResponse(response);
        // Track which response was most recent so the generic status step
        // verifies the right one (see ScenarioContext.lastStatusCode).
        context.setLastStatusCode(response.statusCode());
    }

    @Then("the response status should be {int}")
    public void responseStatusShouldBe(int expectedStatus) {
        Integer actualStatus = context.getLastStatusCode();
        assertNotNull(actualStatus, "No response captured to verify status code");
        assertEquals(actualStatus.intValue(), expectedStatus,
                "Response status code mismatch");
    }

    @Then("the response should contain the account balance in EUR")
    public void responseContainsBalance() {
        BalanceResponse r = context.getLastBalanceResponse();
        assertNotNull(r.balance(), "Balance should be present in response");
        assertEquals(r.currency(), "EUR", "Currency should be EUR");
    }

    /**
     * Money amounts are captured as String and converted with the
     * BigDecimal(String) constructor - NOT BigDecimal.valueOf(double) - to
     * avoid floating-point rounding artifacts. Critical in financial domains.
     */
    @Then("the balance should be {string} EUR")
    public void balanceShouldBe(String expectedBalance) {
        BalanceResponse r = context.getLastBalanceResponse();
        assertEquals(r.balance().compareTo(new BigDecimal(expectedBalance)), 0,
                "Balance mismatch. Expected " + expectedBalance + " but got " + r.balance());
    }

    @Then("the balance of {string} should be {string} EUR")
    public void balanceOfAccountShouldBe(String accountId, String expected) {
        BalanceResponse r = context.api().getBalance(accountId);
        assertEquals(r.balance().compareTo(new BigDecimal(expected)), 0,
                "Balance mismatch for " + accountId
                        + ". Expected " + expected + " EUR but got " + r.balance());
    }

    @Then("the balance of {string} should remain {string} EUR")
    public void balanceShouldRemain(String accountId, String expected) {
        // Alias to make negative scenarios read naturally
        balanceOfAccountShouldBe(accountId, expected);
    }

    @When("the user adds a new beneficiary with:")
    public void addBeneficiary(DataTable table) {
        // single-row DataTable - asMaps().get(0) gives us field -> value
        Map<String, String> row = table.asMaps().get(0);
        BeneficiaryResponse response = context.api().addBeneficiary(
                context.getCurrentUser(),
                row.get("name"),
                row.get("accountId"),
                row.get("bank")
        );
        context.setLastBeneficiaryResponse(response);
    }

    @Then("the beneficiary should be saved successfully")
    public void beneficiarySaved() {
        BeneficiaryResponse r = context.getLastBeneficiaryResponse();
        assertNotNull(r, "No beneficiary response captured");
        assertEquals(r.statusCode(), 201, "Expected 201 Created for new beneficiary");
        assertTrue(r.success(), "Beneficiary creation should report success");
        assertNotNull(r.beneficiary(), "Created beneficiary should be returned");
    }
}
