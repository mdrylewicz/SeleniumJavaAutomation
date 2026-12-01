package io.github.mdrylewicz.utility;

import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.openqa.selenium.WebDriver;

/**
 * Attaches a screenshot, the URL and the page's HTML to the Allure report when a UI test fails.
 * Runs right after the test method, before the browser is quit in {@code @AfterEach}.
 */
public class ScreenshotOnFailure implements AfterTestExecutionCallback {
  @Override
  public void afterTestExecution(ExtensionContext context) {
    if (context.getExecutionException().isEmpty()) {
      return;
    }
    if (context.getRequiredTestInstance() instanceof BrowserTest test && test.driver() != null) {
      WebDriver driver = test.driver();
      try {
        AllureUtils.attachScreenshot(driver, "Screenshot on failure");
        AllureUtils.attachText("URL", driver.getCurrentUrl());
        AllureUtils.attachHtml("Page source", driver.getPageSource());
      } catch (RuntimeException error) {
        // A crashed browser shouldn't hide the real failure.
        AllureUtils.attachText("Screenshot failed", String.valueOf(error.getMessage()));
      }
    }
  }
}
