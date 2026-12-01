# Selenium Java Automation

[![CI](https://github.com/mdrylewicz/SeleniumJavaAutomation/actions/workflows/ci.yml/badge.svg)](https://github.com/mdrylewicz/SeleniumJavaAutomation/actions/workflows/ci.yml)
[![Regression](https://github.com/mdrylewicz/SeleniumJavaAutomation/actions/workflows/regression.yml/badge.svg)](https://github.com/mdrylewicz/SeleniumJavaAutomation/actions/workflows/regression.yml)
![Selenium](https://img.shields.io/badge/Selenium-4.54-43B02A?logo=selenium&logoColor=white)
![Java](https://img.shields.io/badge/Java-21%2B-ED8B00?logo=openjdk&logoColor=white)
![JUnit](https://img.shields.io/badge/JUnit-6-25A162?logo=junit5&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-3.10-C71A36?logo=apachemaven&logoColor=white)

A UI and API test automation framework built with **Selenium WebDriver**, **REST Assured**, **JUnit** and **Maven**. It tests public demo apps and APIs, and shows how I structure a suite that is easy to read, extend and run in CI:

- **Page Object Model** with a clear split between *locators*, *actions* and *tests*
- **Multiple applications** in one repo, each fully self-contained
- **No sleeps:** every action uses explicit waits, and assertions retry until the page catches up
- **API tests** with REST Assured, plus UI tests checked against the API and UI tests fed mocked API data through **WebDriver BiDi** network interception
- **Data-driven tests** read row by row from an **Excel (.xlsx)** workbook
- **Allure reporting** with readable steps, labels, parameters, HTTP exchanges, and a screenshot + page HTML on failure
- **Cross-browser** runs (Chrome, Firefox, Edge) and **parallel** test classes
- **Selenium Grid** in Docker Compose, used by the Jenkins pipeline and available locally
- **Gated CI**: build, lint and the smoke suite must pass on every pull request; nightly full regression on one runner per browser
- **Strict build**: compiler warnings are errors, and formatting is checked with google-java-format before any test runs

There are also Playwright versions of this framework in [TypeScript](https://github.com/mdrylewicz/PlaywrightTypeScriptAutomation), [Python](https://github.com/mdrylewicz/PlaywrightPythonAutomation) and [Java](https://github.com/mdrylewicz/PlaywrightJavaAutomation), with the same apps, structure and tests.

| | |
|---|---|
| **Language** | Java 21+ (records, text blocks, pattern matching) |
| **Browser automation** | Selenium WebDriver 4.54, with Selenium Manager for drivers and WebDriver BiDi for network mocking |
| **API testing** | REST Assured 6 |
| **Test runner** | JUnit 6 (Jupiter) |
| **Build** | Maven (wrapper included: no Maven install needed) |
| **Reporting** | Allure 3 (allure-jupiter, allure-rest-assured, allure-maven), JUnit XML |
| **Test data** | Excel workbooks via Apache POI |
| **Quality gate** | `javac -Xlint:all -Werror`, Spotless + google-java-format |
| **CI** | GitHub Actions (PR gate + nightly regression across browsers), Jenkins (declarative pipeline on Selenium Grid) |
| **Tests** | 59 tests: 54 browser tests × 2 browsers locally (× 3 in CI) + 5 API tests = 113 runs (167 in CI) |

![Allure report: 113 passed tests with environment metadata](docs/images/allure-report.png)

*Allure report from a local run. See [Reporting](#reporting) for how to generate it.*

---

## Applications under test

| App | URL | What's covered |
|---|---|---|
| **Sauce Demo** | https://www.saucedemo.com | Login (valid, locked-out, invalid and missing credentials, logout, protected routes), product sorting, cart badge, cart management, full checkout, form validation, price/tax/total calculation |
| **TodoMVC** | https://demo.playwright.dev/todomvc/ | Adding, completing, editing and deleting todos, "mark all", "clear completed", filters, browser history, persistence across reload, plus Excel-driven input cases (unicode, HTML, whitespace, long text…) |
| **Restful Booker API** | https://restful-booker.herokuapp.com | REST API only: health check, listing and filtering bookings, response schema, 404 handling |
| **Shady Meadows B&B** | https://automationintesting.online | Rooms on the home page compared against the public room API, and the UI rendering mocked API responses |

---

## Project structure

Everything is test code, so it lives under `src/test`. Each application is a package with the same three sub-packages, so a new app follows the same pattern. API-only apps have no `page` package.

```
src/test/java/io/github/mdrylewicz/
├── saucedemo/
│   ├── SauceDemoTest.java     # Base class: base URL + methods classes for each test
│   ├── page/                  # Locators only (By): where things are on the page
│   ├── methods/               # Actions: what a user does (login, add to cart, checkout…)
│   │   └── TestData.java      #   users, products, customer details
│   └── tests/                 # Tests: what we verify
├── todomvc/                   # TodoMvcTest.java, page/, methods/, tests/
├── shadymeadows/              # UI + API: ShadyMeadowsTest.java, page/, methods/ (incl. RoomApi client), tests/
├── restfulbooker/             # API only: RestfulBookerTest.java, methods/ (BookingApi client), tests/
└── utility/                   # Shared across all apps
    ├── DriverFactory.java     #   starts Chrome / Firefox / Edge, locally or on a Grid
    ├── BrowserTest.java       #   base of every UI test: a fresh browser per test, quit afterwards
    ├── BaseMethods.java       #   base of every methods class: click, type, read text… with explicit waits
    ├── Eventually.java        #   assertions that retry until they pass or time out
    ├── ScreenshotOnFailure.java # attaches screenshot, URL and page HTML when a test fails
    ├── Api.java               #   REST Assured request spec with the Allure filter
    ├── AllureUtils.java       #   attachments and parameters for Allure
    ├── AllureEnvironment.java #   OS / Java / Selenium / browser info for the report
    ├── AppConfig.java         #   per-app base URL, overridable with BASE_URL_<APP>
    ├── Excel.java             #   reads .xlsx sheets into rows and JUnit arguments
    └── XPath.java             #   safe XPath text matching for test data
src/test/resources/
├── todomvc/todo-data.xlsx     # One sheet per data-driven scenario
└── junit-platform.properties  # Parallel execution
pom.xml                        # Dependencies, one surefire execution per browser, "ci" profile
docker-compose.yml             # Selenium Grid: hub + Chrome, Firefox and Edge nodes
Jenkinsfile
.github/workflows/             # ci.yml (PR gate), regression.yml (nightly, one runner per browser)
```

---

## How the layers fit together

The framework separates **where** elements are, **how** a user interacts with them, and **what** a test checks. When the UI changes, you usually only edit one file in `page/`.

**1. `page/`: locators only, no actions**

```java
public final class LoginPage {
  public static final String PATH = "/";

  public static final By USERNAME_INPUT = By.cssSelector("[data-test='username']");
  public static final By PASSWORD_INPUT = By.cssSelector("[data-test='password']");
  public static final By LOGIN_BUTTON = By.cssSelector("[data-test='login-button']");
  public static final By ERROR_MESSAGE = By.cssSelector("[data-test='error']");
}
```

Locators that depend on test data are small methods, e.g. the *Add to cart* button of one product:

```java
public static By addToCartButton(String name) {
  return By.xpath(item(name) + "//button[normalize-space()='Add to cart']");
}
```

**2. `methods/`: user actions, built on the locators**

Methods classes extend [`BaseMethods`](src/test/java/io/github/mdrylewicz/utility/BaseMethods.java), whose `click()`, `type()` and `text()` wait for the element first (clickable or visible). Each action is annotated with Allure's `@Step`, so it shows up as a named step in the report. Placeholders are the method's parameter names.

```java
public class LoginMethods extends BaseMethods {
  @Step("Log in with username \"{username}\"")
  public void login(String username, String password) {
    type(USERNAME_INPUT, username);
    type(PASSWORD_INPUT, password);
    click(LOGIN_BUTTON);
  }

  public String getErrorMessage() {
    return text(ERROR_MESSAGE);
  }
}
```

**3. `tests/`: readable tests, no selectors**

Test classes extend their app's base class, which starts a fresh browser and creates the methods classes before each test. Tests don't need setup code.

```java
@Test
@DisplayName("locked out user sees an error")
void lockedOutUserSeesAnError() {
  login.login(Users.LOCKED_OUT, PASSWORD);
  Eventually.assertEquals(
      "Epic sadface: Sorry, this user has been locked out.", login::getErrorMessage);
}
```

### Waiting: explicit waits and retrying assertions

Selenium doesn't wait on its own, and a sleep is either too short (flaky) or too long (slow). The framework uses two kinds of waits instead, both up to 10 seconds (`-Dtimeout.seconds=…` changes it):

- **Before acting:** `BaseMethods` waits with `WebDriverWait` until the element is visible or clickable.
- **When asserting:** [`Eventually`](src/test/java/io/github/mdrylewicz/utility/Eventually.java) polls a value until it matches, like Playwright's `expect()`. A failure reports the last value seen:

```java
Eventually.assertEquals("3", header::getCartBadgeText);
// AssertionFailedError: Expected "3" within 10s, but was "2"
```

The implicit wait is set to zero, so checks that something is *absent* (no cart badge, no todos) are instant.

---

## Getting started

### Prerequisites

- A [JDK](https://adoptium.net/) **21 or newer**
- Git

That's all. The Maven Wrapper (`./mvnw`) downloads Maven. [Selenium Manager](https://www.selenium.dev/documentation/selenium_manager/) finds the installed Chrome and Firefox and downloads the matching drivers, or downloads the browsers too if they aren't installed. The Allure plugin downloads what it needs to build the report.

### Install and run

```bash
git clone https://github.com/mdrylewicz/SeleniumJavaAutomation.git
cd SeleniumJavaAutomation
./mvnw clean test
```

Tests run **headless**, each with its own fresh browser, with test classes **in parallel** (one per CPU core). Results go to `target/allure-results/` and `target/surefire-reports/`.

> Use `clean test`, not just `test`: results accumulate in `target/` until it's cleaned.

---

## Running tests

| Command | What it does |
|---|---|
| `./mvnw clean test` | Run everything, all apps, Chrome + Firefox |
| `./mvnw clean test -Dgroups=smoke` | Only the smoke tests: critical paths, runs in seconds |
| `./mvnw clean test -Dgroups=saucedemo` | Only Sauce Demo (likewise `todomvc`, `shadymeadows`) |
| `./mvnw clean test -Dgroups=api` | Only the API tests (no browser) |
| `./mvnw clean test -Dgroups="smoke & todomvc"` | Tags combine with JUnit tag expressions |
| `./mvnw clean test -Dskip.firefox` | Chrome only (likewise `-Dskip.chrome`) |
| `./mvnw clean test -Dskip.edge=false` | Edge as well |
| `./mvnw clean test -Dheaded=true` | Visible browser windows |
| `./mvnw clean test -Dgrid.url=http://localhost:4444` | Run the browsers on a Selenium Grid (see below) |
| `./mvnw spotless:apply` | Format the code (`spotless:check` is what CI runs) |
| `./mvnw clean test allure:report` | Run the tests, then build the Allure report |

**Smoke tests** are marked with a JUnit tag. Add it to make any test part of the smoke suite:

```java
@Test
@Tag("smoke")
void userCanCompleteAPurchase() { … }
```

Each app's base class carries the app's tag (`@Tag("saucedemo")`…), and the API tests also carry `api`.

**A single test**, by class and method:

```bash
./mvnw clean test -Dtest='LoginTest#userCanLogOut' -Dskip.firefox -Dheaded=true
```

> **Browsers:** each browser is a separate surefire execution in `pom.xml`. Chrome and Firefox run by default everywhere. Edge is added by the `ci` Maven profile, which turns on automatically when the `CI` environment variable is set, because not every machine has Edge installed.

### Selenium Grid (Docker)

[`docker-compose.yml`](docker-compose.yml) starts a Selenium Grid: a hub plus one Chrome, one Firefox and one Edge node, each running up to 4 browsers. Nothing but Docker is needed on the machine, and every run uses the same browser versions.

```bash
docker compose up -d --wait
./mvnw clean test -Dgrid.url=http://localhost:4444 -Dskip.edge=false
docker compose down
```

The Grid console at http://localhost:4444/ui shows the running sessions and the queue. The Jenkins pipeline runs the tests this way.

---

## API testing

API tests use [REST Assured](https://rest-assured.io/) and run without a browser. API clients live in `methods/`, like the UI actions, and are created by the app's base class with a shared request spec ([`utility/Api.java`](src/test/java/io/github/mdrylewicz/utility/Api.java)): base URL, default headers, and the Allure filter, which attaches every request and response to the report.

```java
public class BookingApi {
  private final RequestSpecification spec;

  @Step("GET /booking/{id}")
  public Response getBooking(int id) {
    return given().spec(spec).get("/booking/{id}", id);
  }
}
```

```java
@Test
@DisplayName("an unknown booking returns 404")
void anUnknownBookingReturns404() {
  assertEquals(404, bookingApi.getBooking(999_999_999).statusCode());
}
```

Three kinds of tests use the API:

| Kind | Where | What it shows |
|---|---|---|
| **Pure API** | [`restfulbooker/tests/BookingApiTest.java`](src/test/java/io/github/mdrylewicz/restfulbooker/tests/BookingApiTest.java) | Status codes, headers, response schema, query filters, error handling |
| **API to UI** | [`shadymeadows/tests/RoomsTest.java`](src/test/java/io/github/mdrylewicz/shadymeadows/tests/RoomsTest.java) | Reads the rooms from the API, then checks every room, price and feature is shown in the UI |
| **Mocked API** | [`shadymeadows/tests/RoomsTest.java`](src/test/java/io/github/mdrylewicz/shadymeadows/tests/RoomsTest.java) | Intercepts the browser's room request with WebDriver BiDi and serves known data, so the UI is tested with exact inputs, including the empty state |

**Mocking with WebDriver BiDi.** [BiDi](https://www.selenium.dev/documentation/webdriver/bidi/) is the W3C successor of the Chrome DevTools Protocol, so the same code works in Chrome, Edge and Firefox, and on a Grid. The Shady Meadows tests start the browser with BiDi on, and [`HomeMethods.mockRooms()`](src/test/java/io/github/mdrylewicz/shadymeadows/methods/HomeMethods.java) answers the room request itself:

```java
network.addIntercept(new AddInterceptParameters(InterceptPhase.BEFORE_REQUEST_SENT)
    .urlPattern(new UrlPattern().pathname("/ui-api/room")));
network.onBeforeRequestSent(event ->
    network.provideResponse(new ProvideResponseParameters(event.getRequest().getRequestId())
        .statusCode(200)
        .body(new BytesValue(BytesValue.Type.STRING, json))));
```

These tests are **read-only on purpose**: the APIs are shared public demos, so the suite doesn't create or change other people's data.

---

## Data-driven tests (Excel)

Static inputs for TodoMVC live in [`src/test/resources/todomvc/todo-data.xlsx`](src/test/resources/todomvc/todo-data.xlsx). **Every row becomes its own test**, so QA can add cases in Excel without touching code.

| Sheet | Columns | Used for |
|---|---|---|
| `Todos` | `title` | Default todo list shared by the regular tests |
| `AddTodo` | `run`, `testName`, `input`, `expectedTitles`, `expectedCount` | Input handling: unicode, HTML, whitespace, empty, long text… |
| `EditTodo` | `run`, `testName`, `original`, `newText`, `key`, `expectedTitle` | Editing with Enter / Escape, trimming, clearing |
| `Filters` | `run`, `testName`, `todos`, `completed`, `filter`, `expectedVisible`, `expectedCount` | All / Active / Completed combinations |

**Conventions:**
- **`testName`** becomes the test's display name, so it must be unique within a sheet.
- **`run`:** set it to `N` to switch a row off without deleting it.
- **Lists in one cell** are separated with `;`, e.g. `milk; eggs; bread`.
- **A blank expected cell** means "nothing", e.g. no todos shown, or the counter hidden.
- **`key`** is a Selenium `Keys` name: `Enter`, `Escape`, `Tab`…

How a sheet becomes tests ([`todomvc/tests/TodoDataTest.java`](src/test/java/io/github/mdrylewicz/todomvc/tests/TodoDataTest.java)):

```java
static Stream<Arguments> rows() {
  return TestData.rows("AddTodo");   // one argument per row, named after testName
}

@ParameterizedTest(name = "{0}")
@MethodSource("rows")
void addTodo(Map<String, String> row) {
  AllureUtils.parameters(row);       // shows the row's values in the Allure report
  todo.add(row.get("input"));
  Eventually.assertEquals(List.of(splitList(row.get("expectedTitles"))), todo::getTitles);
}
```

The reader in [`utility/Excel.java`](src/test/java/io/github/mdrylewicz/utility/Excel.java) is generic: `readSheet(resource, sheetName)` returns one map per row, so any app can use it.

---

## Reporting

### Allure

```bash
./mvnw clean test allure:report   # run all tests, then build the report
./mvnw allure:serve               # build and open the report in your browser
```

`allure:report` writes to `target/site/allure-maven-plugin/`. The plugin downloads its own Node.js runtime into `.allure/`, so only Java is needed.

What the Allure report shows:

- **Epics** per application and **features** per area (Login, Cart, Filtering…), with **severity** on critical paths, and JUnit tags (smoke, api…) as Allure tags
- **Readable titles** from `@DisplayName`, and data-driven rows named after their `testName`
- **Readable steps** from `@Step`, including setup done in `@BeforeEach`, e.g. *Log in as standard_user → Add to cart: [Sauce Labs Backpack, Sauce Labs Bike Light] → Open cart → Go to checkout → Complete order*
- **HTTP exchanges** (request and response) for every REST Assured call
- **Parameters** for each data-driven row, plus the browser
- **Screenshot, URL and page HTML** attached automatically to failed UI tests
- **Environment** info (OS, Java, Selenium version, browsers, Grid, CI)

Helpers for your own tests are in [`utility/AllureUtils.java`](src/test/java/io/github/mdrylewicz/utility/AllureUtils.java): `attachScreenshot()`, `attachJson()`, `attachText()`, `attachHtml()`, `parameters()`. Static labels use the Allure annotations directly, e.g. `@Feature("Login")`.

### JUnit XML

Written to `target/surefire-reports/<browser>/` for CI servers, with the tests' display names.

---

## Continuous integration

### GitHub Actions: quality gates

Two workflows split fast feedback from full coverage:

| Workflow | Runs on | Jobs | Purpose |
|---|---|---|---|
| [`ci.yml`](.github/workflows/ci.yml) | Every pull request and push to `main` | **Build and lint** → **Smoke tests** (`-Dgroups=smoke`) | Fast gate: blocks merging broken code |
| [`regression.yml`](.github/workflows/regression.yml) | Nightly at 03:00 UTC, or on demand | **Build and lint** → **Tests** × 3 browsers → **Merge reports** | Full suite, every app and browser |

```
Pull request:  Build and lint ──► Smoke tests                  (must pass to merge)

Nightly:       Build and lint ──► Tests (chrome)  ─┐
                              ├─► Tests (firefox) ─┼─► Merge reports ──► Allure
                              └─► Tests (edge)    ─┘
```

**How it scales:**
- **Browsers:** GitHub's Ubuntu runners come with Chrome, Firefox and Edge installed, and Selenium Manager matches the drivers to them, so the workflows need no browser setup.
- **Two levels of parallelism:** each browser runs on its own runner, and JUnit runs test classes in parallel on each runner's CPU cores (`junit-platform.properties`). Adding a browser is a one-line change to the matrix and a surefire execution.
- **Merged report:** each runner uploads its Allure results. The last job merges them into one Allure report, downloadable from the run's **Artifacts**. Each runner also uploads its JUnit XML.
- **No early stop:** `fail-fast: false` lets every runner finish, so one failure doesn't hide the others.
- **Retries:** in CI, failed tests are retried up to 2 times (`surefire.rerunFailingTestsCount` in the `ci` profile), so the report separates flaky tests from real failures.

**Branch protection.** The PR gate is enforced in GitHub, not just reported. In the repo, go to *Settings → Branches → Add branch ruleset* (or *Add rule*) for `main` and turn on:
- **Require a pull request before merging**
- **Require status checks to pass**, then select **Build and lint** and **Smoke tests**
- **Require branches to be up to date before merging**

With this on, GitHub disables the merge button until both checks pass.

### Jenkins

The [`Jenkinsfile`](Jenkinsfile) is a declarative pipeline that runs the browsers on the Selenium Grid from [`docker-compose.yml`](docker-compose.yml), so the Jenkins agent needs a JDK and Docker, but no browsers.

**Stages:** Build and lint → Start Selenium Grid → Test → publish JUnit + Allure, archive the Grid logs, stop the Grid.

**Build parameters:**

| Parameter | Options |
|---|---|
| `SUITE` | smoke, regression |
| `APP` | all, saucedemo, todomvc, shadymeadows, restfulbooker |
| `BROWSER` | all, chrome, firefox, edge (API tests run with Chrome) |
| `TEST` | Optional surefire `-Dtest` filter, e.g. `LoginTest#userCanLogOut` |
| `WORKERS` | Test classes run in parallel (default 4) |

**Build result:**
- **Unstable** (yellow): some tests failed. The reports are still published.
- **Failed** (red): the pipeline broke before producing results, e.g. compile, lint or configuration errors.

**Jenkins requirements:**
- **Agent:** Docker with the Compose plugin (`docker compose`).
- **Plugins:** JUnit, Allure, Workspace Cleanup, Timestamper, AnsiColor.
- **Tools:** under *Manage Jenkins → Tools*, add a JDK installation named `jdk21` (Java 21 or newer) and an Allure Commandline installation named `allure`.

---

## Extending the framework

**Add a page to an existing app**

1. Add a locator class in `<app>/page/`.
2. Add a methods class in `<app>/methods/` that extends `BaseMethods`, and annotate its actions with `@Step("…")`.
3. Add a field for it in the app's base class (e.g. `SauceDemoTest`) and create it in its `@BeforeEach`.
4. Use the field in any test class that extends the base class.

**Add a new application**

1. Create the package `<app>` with `page`, `methods` and `tests`.
2. Add a base class like `SauceDemoTest`: extend `BrowserTest` for a UI app, define `BASE_URL` with `AppConfig.baseUrl("<app>", "https://…")`, and add `@Epic` and `@Tag("<app>")`. Override `needsBiDi()` if its tests intercept network traffic.
3. Optionally, add an `APP` choice in the `Jenkinsfile`.

---

## Design decisions

- **Locators and actions in separate classes.** Page classes stay a simple map of the UI (`By` constants). Methods classes hold the behaviour. Tests read like a script of user intent.
- **Base class per app instead of `new LoginMethods(driver, …)` in every test.** The base class starts a fresh browser for each test and creates the methods objects. Tests only contain the scenario.
- **A fresh browser per test.** No cookies, local storage or open dialogs leak from one test into the next, and any test can run alone or in any order. It costs a second or so per test, which parallel classes make up for.
- **Explicit waits and retrying assertions, never `Thread.sleep` or implicit waits.** See [Waiting](#waiting-explicit-waits-and-retrying-assertions). Implicit waits mixed with explicit ones give unpredictable timeouts, so the implicit wait is zero.
- **Stable locators.** Test IDs (`data-test` / `data-testid`) where the app has them, then ids, labels and visible text. XPath only where a locator depends on data (the card of product X), built with [`XPath.hasText()`](src/test/java/io/github/mdrylewicz/utility/XPath.java), which handles quotes in the text. Shady Meadows' room cards have no test IDs, so they use their component class.
- **Getters return values; tests assert.** Methods classes expose what's on screen (`getCartBadgeText()`, `isCompleted(title)`), and tests decide what's right with `Eventually`, so the same getter serves positive and negative checks.
- **One surefire execution per browser.** The same tests run once per browser with separate JUnit reports, and CI can split browsers across runners by skipping executions. API tests are excluded from the Firefox and Edge runs, so they run once.
- **Local browsers or Grid with one switch.** `-Dgrid.url` swaps local drivers for `RemoteWebDriver`; nothing else changes, BiDi mocking included.
- **REST Assured for the API layer.** It's the standard Java API-testing library, and its Allure filter puts every request and response in the report with no extra code.
- **Mocking through WebDriver BiDi alongside real API checks.** The real check catches the UI and API disagreeing. The mocked one tests UI states that are hard to create on a shared server, like an empty room list. BiDi works in every browser, unlike the Chrome-only DevTools API.
- **Build checks as a CI gate.** Compiling with warnings as errors and checking formatting are the first job in both GitHub workflows and the first stage in Jenkins, so broken code fails before any browser starts.
- **Smoke on every PR, everything nightly.** Pull requests get feedback in minutes. The full cross-browser suite runs on a schedule, where its extra time doesn't block anyone.

---

## How this was built: AI-assisted development

I built this project with **Claude Code** (Anthropic's coding agent) as a pair programmer. It is a port of my [Playwright framework](https://github.com/mdrylewicz/PlaywrightTypeScriptAutomation), where I set the requirements and the architecture: the `page/` / `methods/` / `tests/` split, one folder per application, Excel-driven data, Allure reporting, Jenkins and the gated CI.

For this version, Claude translated that design to Selenium WebDriver and REST Assured (explicit waits and retrying assertions in place of Playwright's auto-waiting, WebDriver BiDi in place of `page.route()`, a Selenium Grid for Jenkins), ran the full suite locally in Chrome and Firefox and the smoke suite on the Grid in Chrome, Firefox and Edge. I reviewed the result.
