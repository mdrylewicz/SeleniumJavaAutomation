package io.github.mdrylewicz.utility;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.junit.platform.launcher.TestExecutionListener;
import org.junit.platform.launcher.TestPlan;
import org.openqa.selenium.BuildInfo;

/**
 * Fills the Environment section of the Allure report (OS, Java, Selenium, browser, grid, CI).
 * Registered in META-INF/services, so JUnit runs it once per test run.
 */
public class AllureEnvironment implements TestExecutionListener {
  @Override
  public void testPlanExecutionStarted(TestPlan testPlan) {
    Path dir = Paths.get(System.getProperty("allure.results.directory", "allure-results"));
    String properties =
        """
        OS=%s %s
        Java=%s
        Selenium=%s
        Browser=%s
        Grid=%s
        CI=%s
        """
            .formatted(
                System.getProperty("os.name"),
                System.getProperty("os.version"),
                System.getProperty("java.version"),
                new BuildInfo().getReleaseLabel(),
                DriverFactory.browserName(),
                DriverFactory.gridUrl().isEmpty()
                    ? "none (local browsers)"
                    : DriverFactory.gridUrl(),
                System.getenv("CI") != null);
    try {
      Files.createDirectories(dir);
      // One file per browser run: the last one wins, so name all browsers that ran.
      Path file = dir.resolve("environment.properties");
      if (Files.exists(file)) {
        String existing = Files.readString(file);
        String browsers = existing.replaceAll("(?s).*Browser=([^\\n]*).*", "$1");
        if (!browsers.contains(DriverFactory.browserName())) {
          properties =
              properties.replace(
                  "Browser=" + DriverFactory.browserName(),
                  "Browser=" + browsers + ", " + DriverFactory.browserName());
        }
      }
      Files.writeString(file, properties);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }
}
