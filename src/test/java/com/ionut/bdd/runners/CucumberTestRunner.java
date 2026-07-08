package com.ionut.bdd.runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

/**
 * TestNG runner that bridges Cucumber and Maven Surefire.
 *
 * Each Cucumber scenario will appear as a TestNG test method, which means we
 * get TestNG reporting + parallel execution capabilities for free.
 *
 * Tag filtering can also be passed at runtime via:
 *   mvn test -Dcucumber.filter.tags="@smoke"
 */
@CucumberOptions(
        features = "src/test/resources/features",
        glue = {
                "com.ionut.bdd.steps",
                "com.ionut.bdd.hooks"
        },
        plugin = {
                "pretty",
                "html:target/cucumber-report.html",
                "json:target/cucumber-report.json",
                "summary"
        },
        monochrome = true
)
public class CucumberTestRunner extends AbstractTestNGCucumberTests {
}
