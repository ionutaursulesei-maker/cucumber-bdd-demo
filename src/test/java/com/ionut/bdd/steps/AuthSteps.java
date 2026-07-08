package com.ionut.bdd.steps;

import com.ionut.bdd.api.BankingMockApi.LoginResponse;
import com.ionut.bdd.context.ScenarioContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static org.testng.Assert.*;

/**
 * Authentication-related step definitions.
 *
 * Note how the SAME When step "the user logs in with username..." is reused
 * by multiple scenarios - that's the BDD value: write the step once, reuse
 * across all scenarios that need login.
 */
public class AuthSteps {

    private final ScenarioContext context;

    public AuthSteps(ScenarioContext context) {
        this.context = context;
    }

    @Given("the user is on the login page")
    public void userOnLoginPage() {
        // For a UI test: driver.get(loginPageUrl);
        // For an API-only test: nothing to do, but the step still documents intent.
    }

    /**
     * Reusable login step. Captures the response in ScenarioContext so that
     * Then steps (in this class OR in others) can verify it.
     *
     * Note the {string} cucumber expression - it captures any quoted value.
     */
    @When("the user logs in with username {string} and password {string}")
    public void userLogsIn(String username, String password) {
        LoginResponse response = context.api().login(username, password);
        context.setLastLoginResponse(response);

        if (response.success()) {
            context.setCurrentUser(username);
            context.setAuthToken(response.token());
        }
    }

    @Then("the login should be successful")
    public void loginSuccessful() {
        LoginResponse r = context.getLastLoginResponse();
        assertEquals(r.statusCode(), 200, "Expected HTTP 200 on successful login");
        assertTrue(r.success(), "Expected success=true");
        assertNotNull(r.token(), "Expected an auth token");
    }

    @Then("the user should be redirected to the dashboard")
    public void redirectedToDashboard() {
        // Placeholder: in a UI test we'd check the URL or a dashboard element.
        assertNotNull(context.getAuthToken(), "User should be authenticated");
    }

    @Then("the login should fail with error {string}")
    public void loginFails(String expectedError) {
        LoginResponse r = context.getLastLoginResponse();
        assertFalse(r.success(), "Expected login to fail but it succeeded");
        assertEquals(r.message(), expectedError,
                "Error message did not match expected");
    }

    /**
     * Helper Given used by features that need an already-authenticated user
     * without spelling out the login steps. Demonstrates "background-level"
     * setup that calls into other functionality.
     */
    @Given("the user {string} is authenticated")
    public void userIsAuthenticated(String username) {
        LoginResponse r = context.api().login(username, "valid123");
        assertTrue(r.success(), "Pre-condition: user " + username + " must authenticate");
        context.setCurrentUser(username);
        context.setAuthToken(r.token());
        context.setLastLoginResponse(r);
    }
}
