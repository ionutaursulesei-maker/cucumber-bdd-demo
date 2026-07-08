package com.ionut.bdd.hooks;

import com.ionut.bdd.context.ScenarioContext;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Lifecycle hooks - the BDD equivalent of @BeforeMethod / @AfterMethod.
 *
 * Hooks run for EVERY scenario by default. Tagged hooks can target a subset:
 *
 *   @Before("@smoke")
 *   public void onlyForSmoke() { ... }
 */
public class TestHooks {

    private static final Logger log = LoggerFactory.getLogger(TestHooks.class);

    private final ScenarioContext context;

    public TestHooks(ScenarioContext context) {
        this.context = context;
    }

    @Before(order = 0)
    public void beforeScenario(Scenario scenario) {
        log.info("=== STARTING SCENARIO: {} ===", scenario.getName());
        // Reset domain state so each scenario starts from a clean slate
        context.api().resetState();
    }

    @After(order = 0)
    public void afterScenario(Scenario scenario) {
        if (scenario.isFailed()) {
            log.error("--- SCENARIO FAILED: {} ---", scenario.getName());
            // In a real UI project you'd attach a screenshot here:
            // scenario.attach(screenshotBytes, "image/png", "failure");
        } else {
            log.info("--- SCENARIO PASSED: {} ---", scenario.getName());
        }
    }
}
