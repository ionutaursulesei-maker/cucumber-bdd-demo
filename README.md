# Cucumber BDD Demo — Banking Scenarios

A small sandbox project built to explore **Cucumber + TestNG + REST Assured** with BDD scenarios inspired by a banking domain. The goal is to demonstrate the BDD building blocks end-to-end on realistic, multi-step flows.

## Stack

- **Java 17**
- **Cucumber 7** (`cucumber-java`, `cucumber-testng`, `cucumber-picocontainer`)
- **TestNG 7** as the test engine
- **REST Assured 5** (dependency in place for future real-API integration; the demo runs against an in-memory mock to be self-contained)
- **Maven** for build

## Project Structure

```
cucumber-bdd-demo/
├── pom.xml
└── src/test/
    ├── java/com/ionut/bdd/
    │   ├── api/              # In-memory mock backend
    │   │   └── BankingMockApi.java
    │   ├── context/          # Shared state between step classes (PicoContainer DI)
    │   │   └── ScenarioContext.java
    │   ├── hooks/            # @Before / @After lifecycle
    │   │   └── TestHooks.java
    │   ├── steps/            # Step definitions, grouped by domain
    │   │   ├── CommonSteps.java
    │   │   ├── AuthSteps.java
    │   │   ├── AccountSteps.java
    │   │   └── TransferSteps.java
    │   └── runners/
    │       └── CucumberTestRunner.java
    └── resources/
        ├── features/
        │   ├── 01_login.feature
        │   ├── 02_balance.feature
        │   └── 03_transfer.feature
        └── testng.xml
```

## What's Inside

### Feature 1 — Login (`01_login.feature`)
The simplest case. Shows:
- A `Background` shared by every scenario in the file
- A happy-path `Scenario`
- A `Scenario Outline` with `Examples` for data-driven negative cases
- Tags (`@smoke`, `@auth`) for selective execution

### Feature 2 — Balance lookup (`02_balance.feature`)
A focused API scenario. Shows:
- A pre-authenticated user via a reusable `Given the user "..." is authenticated`
- A clean `When/Then` pair for an API call

### Feature 3 — Money transfer (`03_transfer.feature`)
The complex case the project was built around. One scenario covers:
1. Pre-setup of accounts via a `DataTable` in `Background`
2. Authentication
3. Pre-transfer balance verification
4. Adding a beneficiary (another `DataTable`)
5. The actual transfer operation
6. Multiple post-transfer checks: fee, source balance, destination balance, audit log entry, notification

It is paired with a negative scenario (insufficient funds) verifying that no side effects (audit log) are produced on rejection.

## Cucumber Patterns Demonstrated

- **Step reuse** across scenarios and features (single `When the user logs in...` reused everywhere)
- **Shared state** between step classes via PicoContainer dependency injection (`ScenarioContext`)
- **DataTables** for tabular setup data (account seeding, beneficiary fields)
- **Scenario Outline + Examples** for data-driven negative tests
- **Hooks** (`@Before` / `@After`) for setup, teardown, and post-failure handling
- **Tagged scenarios** for selective execution (`@smoke`, `@regression`)
- **Cucumber Expressions** for type-safe parameter capture (`{string}`, `{int}`, `{double}`)

## How to Run

```bash
# Run all scenarios
mvn test

# Run only smoke tests
mvn test -Dcucumber.filter.tags="@smoke"

# Run only the transfer regression
mvn test -Dcucumber.filter.tags="@transfer and @regression"
```

Reports are generated at:
- `target/cucumber-report.html`
- `target/cucumber-report.json`

## Notes

The backend is intentionally a simple in-memory mock so the project can be cloned and run with zero external setup. The step definitions are written so that swapping the mock for real REST Assured calls (against a live API) is a one-class change — the Gherkin scenarios stay the same.

## Design Decisions Worth Noting

- **Monetary values are captured as `String`, not `double`.** In the Gherkin steps, amounts like `"4749.00"` are quoted and converted via the `new BigDecimal(String)` constructor. Using `{double}` + `BigDecimal.valueOf(double)` can introduce floating-point rounding artifacts — unacceptable in a financial domain. This is a deliberate choice to mirror how money should be handled in real banking code.
- **Side effects are verified, not assumed.** A successful transfer is checked beyond its HTTP status: the fee is asserted against a ledger entry, both account balances are re-read, an audit log entry is matched on operation + accounts, and the customer notification is verified. Conversely, a rejected transfer is asserted to leave **no** audit trail.
- **Test isolation via DI.** Each scenario gets a fresh `ScenarioContext` (and thus a fresh backend) through PicoContainer, with state reset in a `@Before` hook — no shared static state between scenarios.
