package io.github.mdrylewicz.utility;

import io.qameta.allure.Allure;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.openqa.selenium.WebDriver;

/**
 * Base class of every UI test class. Starts a fresh browser for each test and quits it afterwards,
 * shows the browser as a parameter in the Allure report, and attaches a screenshot when a test
 * fails.
 */
@ExtendWith(ScreenshotOnFailure.class)
public abstract class BrowserTest {
  protected WebDriver driver;

  /** Superclass @BeforeEach methods run first, so the app base classes can use the driver. */
  @BeforeEach
  void startBrowser() {
    Allure.parameter("browser", DriverFactory.browserName());
    driver = DriverFactory.create(needsBiDi());
  }

  @AfterEach
  void quitBrowser() {
    if (driver != null) {
      driver.quit();
    }
  }

  /** Override to return true for apps whose tests intercept network traffic. */
  protected boolean needsBiDi() {
    return false;
  }

  /**
   * The current URL ends with this path, whatever the base URL. Retries like {@link Eventually}.
   */
  protected void assertUrlEndsWith(String path) {
    Eventually.assertThat(driver::getCurrentUrl, url -> url.endsWith(path), "URL ending " + path);
  }

  WebDriver driver() {
    return driver;
  }
}
