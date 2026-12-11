# PHPTRAVELS Demo UI Automation

Java 17, Selenium 4.18.0, TestNG 7.11.0, and Maven UI tests for the live PHPTRAVELS demo.
The project follows the provided `baseTest`, `pages`, and `tests` layout and uses Edge by
default; Selenium Manager resolves the browser driver automatically.

## Run

Install JDK 17, Maven, and Microsoft Edge, then run from the project root:

```shell
mvn clean test
```

Use Chrome instead:

```shell
mvn clean test -Dbrowser=chrome
```

Failed-test screenshots are written to `target/screenshots`.

## Live demo destinations

The current [demo page](https://phptravels.com/demo) links to the storefront at
`https://phptravels.net/` and the admin at `https://phptravels.net/admin`. The sign-in page is
`https://phptravels.net/login`; the signup page is `https://phptravels.net/signup`. Flight search
and booking are available at `https://phptravels.net/flights`.

At inspection time, the page showed a "Get your demo access" form. Its instructions say
credentials appear on the page and are emailed after the form is completed; no email/password
credentials were displayed before submitting the form. It requests personal/business contact
details, and no access request was submitted as part of this test setup.

## Account tests

`UserLoginTests` runs in order: it registers a brand-new customer account (unique email, phone and
password generated per run by `utils/TestData`), then tries the wrong logins (unknown email, wrong
password, empty form), and finally logs in with the account it just created.
`SignupTests.validSignup_createsCustomerAccount` also registers a fresh account on every run.

Only the valid admin login is optional: it is skipped unless `ADMIN_EMAIL` and `ADMIN_PASSWORD`
(or `-Dadmin.email` / `-Dadmin.password`) are set.

## Test areas

`testng.xml` selects the PHPTRAVELS test classes. Tests cover the demo page and required-field
validation, flight search and invalid airport input, selecting a flight into checkout and rejecting
an invalid promo code, customer login, signup validation, and admin login. Browser interactions
and assertions are encapsulated in page objects; explicit Selenium waits are used throughout.

## Reports and retries

Every run writes an HTML report to `target/extent-reports/PHPTravelsReport.html` (ExtentReports;
failed tests include an embedded screenshot). Automatic retry is available but switched off (a retry re-uses the browser
that just failed). To turn it on, add `<listener class-name="listeners.RetryTransformer"/>` to `testng.xml`.

## Test speed

A short pause (default 700 ms) is added after every page load, click and typed text so the run
is easy to watch. Change it with `mvn clean test -DstepDelayMs=1500` (slower) or
`-DstepDelayMs=0` (full speed).
