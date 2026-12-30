# Myntra Selenium practice project

This is an Eclipse-importable Maven project using Selenium, TestNG, and the Page Object Model. Page classes live under `src/main/java/example/pages`, test classes live under `src/test/java/example/tests`, the WebDriver factory is under `src/test/java/example/utils`, and the TestNG failure listener is under `src/test/java/example/listeners`. `src/test/resources/testng.xml` defines the suite and registers the listener.

The browser suite covers public navigation and search, filters and sorting, product details and size availability, delivery checks, and bag add/remove/refresh flows. It stops before account sign-in, checkout, payment, or order placement. If Myntra requires an account for a bag action, that case cannot complete in this non-account suite; no credentials or OTP are entered.

The regression component tests cover an available size, a size that is not offered, an out-of-stock size, and duplicate size elements where an earlier match is hidden.

## Test suites

- Sanity: homepage, search, and primary department navigation.
- Smoke: search, product details, add to bag, and remove from bag.
- Regression: category/brand/partial/unmatched searches; browser back/forward and refresh; brand and color filters; price sorting in both directions; bag refresh; and optional one-day delivery verification.
- Scenario steps, expected outcomes, current automation mapping, and additional manual cases are documented in [docs/e2e-test-scenarios.md](docs/e2e-test-scenarios.md).

Run a suite from the project folder with `mvn -Psanity test`, `mvn -Psmoke test`, or `mvn -Pregression test`. The delivery test runs only when a six-digit pincode is supplied as a local Maven property, for example `mvn -Pregression -Dmyntra.pincode=123456 test`; choose a pincode you are authorized to use. Live catalog, stock, pricing, delivery estimates, site markup, and authentication can change, so these browser checks depend on Myntra's current state. The tests stop at cart review and never place an order.

Browser, headless mode, base URL, and wait timeout are configurable with `-Dbrowser=chrome|edge|firefox`, `-Dheadless=true`, `-Dmyntra.baseUrl=https://www.myntra.com/`, and `-DtimeoutSeconds=25`. Selenium Manager resolves the browser driver.

Run all grouped tests without opening a browser window with `mvn test "-Dheadless=true"`. Headed mode is the default.

On UI test failure, the TestNG listener writes a screenshot under `target/test-artifacts/screenshots` and a separate log with the stack trace and browser page context under `target/test-artifacts/logs`. The suite does not automate account sign-in, checkout, payment, or order placement.

## Requirements

- Java 17 or newer
- Eclipse IDE with Maven support (m2e)
- Google Chrome
- Network access so Maven can download Selenium dependencies

## Import and run

1. In Eclipse, choose **File → Import → Maven → Existing Maven Projects**.
2. Select this project folder and finish the import. If needed, right-click the project and choose **Maven → Update Project**.
3. Open a test class and choose **Run As → TestNG Test**. Maven can also run a suite from the project folder.
4. The test runs without console input. Browser tests use live catalog data, so stock, sign-in requirements, delivery estimates, and site markup can affect results.

Myntra can change its page markup or show additional prompts; if a locator stops matching, update the CSS selectors in the relevant page class under `src/main/java/example/pages`.
