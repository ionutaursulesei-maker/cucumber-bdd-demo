package com.ionut.bdd.steps;

import com.ionut.bdd.context.ScenarioContext;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Common / Background steps - reusable across multiple Features.
 *
 * These are the kind of pre-conditions you'd want to share between several
 * functional areas (authentication, account ops, transfers, etc.).
 */
public class CommonSteps {

    private final ScenarioContext context;

    // Constructor injection - PicoContainer wires the same ScenarioContext
    // instance into every step class for the current scenario.
    public CommonSteps(ScenarioContext context) {
        this.context = context;
    }

    @Given("the banking platform is available")
    public void platformAvailable() {
        // In a real project: ping a health endpoint, check API is reachable.
        // For the demo we assume the mock is always up.
    }

    /**
     * Seeds the in-memory backend with a list of accounts described in a
     * Gherkin DataTable. Demonstrates the powerful DataTable feature.
     */
    @Given("the following accounts exist in the system:")
    public void seedAccounts(DataTable table) {
        List<Map<String, String>> rows = table.asMaps();
        for (Map<String, String> row : rows) {
            context.api().seedAccount(
                    row.get("accountId"),
                    row.get("owner"),
                    new BigDecimal(row.get("balance")),
                    row.get("currency")
            );
        }
    }
}
