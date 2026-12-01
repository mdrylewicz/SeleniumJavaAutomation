package io.github.mdrylewicz.utility;

import java.net.MalformedURLException;
import java.net.URI;
import java.time.Duration;
import java.util.Map;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.chromium.ChromiumOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.AbstractDriverOptions;
import org.openqa.selenium.remote.Augmenter;
import org.openqa.selenium.remote.RemoteWebDriver;

/**
 * Starts the browser for one test.
 *
 * <p>System properties (set per surefire execution in pom.xml, or with -D):
 *
 * <ul>
 *   <li>{@code browser}: chrome (default), firefox or edge.
 *   <li>{@code headed}: show the browser window; headless by default.
 *   <li>{@code grid.url}: run the browser on a Selenium Grid, e.g. http://localhost:4444 (see
 *       docker-compose.yml). Empty: start a local browser. Selenium Manager downloads the driver,
 *       and the browser too if it isn't installed.
 * </ul>
 */
public final class DriverFactory {
  private static final Dimension WINDOW = new Dimension(1280, 720);

  private DriverFactory() {}

  public static String browserName() {
    return System.getProperty("browser", "chrome");
  }

  public static String gridUrl() {
    return System.getProperty("grid.url", "").trim();
  }

  /**
   * @param bidi turn on WebDriver BiDi, needed for network interception (see
   *     shadymeadows.methods.HomeMethods#mockRooms)
   */
  public static WebDriver create(boolean bidi) {
    AbstractDriverOptions<?> options = options(browserName(), !Boolean.getBoolean("headed"));
    if (bidi) {
      options.setCapability("webSocketUrl", true);
    }

    WebDriver driver;
    if (gridUrl().isEmpty()) {
      driver =
          switch (options) {
            case ChromeOptions chrome -> new ChromeDriver(chrome);
            case EdgeOptions edge -> new EdgeDriver(edge);
            case FirefoxOptions firefox -> new FirefoxDriver(firefox);
            default -> throw new IllegalStateException("Unexpected options " + options);
          };
    } else {
      try {
        driver = new RemoteWebDriver(URI.create(gridUrl()).toURL(), options);
      } catch (MalformedURLException e) {
        throw new IllegalArgumentException("Invalid grid.url: " + gridUrl(), e);
      }
      // A RemoteWebDriver only gets the BiDi API after augmenting it.
      if (bidi) {
        driver = new Augmenter().augment(driver);
      }
    }

    // Explicit waits only (see BaseMethods and Eventually): an implicit wait would slow down
    // every check that an element is absent.
    driver.manage().timeouts().implicitlyWait(Duration.ZERO);
    driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
    driver.manage().window().setSize(WINDOW);
    return driver;
  }

  private static AbstractDriverOptions<?> options(String browser, boolean headless) {
    return switch (browser) {
      case "chrome" -> chromium(new ChromeOptions(), headless);
      case "edge" -> {
        EdgeOptions edge = chromium(new EdgeOptions(), headless);
        // On GitHub's Ubuntu runners Edge exits at startup ("Chrome instance exited") when it
        // tries to set up its sandbox. Turn the sandbox off in CI only (CI is set by GitHub
        // Actions and Jenkins).
        if (System.getenv("CI") != null) {
          edge.addArguments("--no-sandbox");
        }
        yield edge;
      }
      case "firefox" -> {
        FirefoxOptions firefox = new FirefoxOptions();
        if (headless) {
          firefox.addArguments("-headless");
        }
        yield firefox;
      }
      default ->
          throw new IllegalArgumentException(
              "Unknown browser \"" + browser + "\"; use chrome, firefox or edge");
    };
  }

  private static <T extends ChromiumOptions<T>> T chromium(T options, boolean headless) {
    if (headless) {
      options.addArguments("--headless=new");
    }
    options.addArguments("--window-size=1280,720");
    // Chrome warns that "secret_sauce" was found in a data breach and shows a dialog over the page;
    // turn the password manager off.
    options.setExperimentalOption(
        "prefs",
        Map.of(
            "credentials_enable_service", false,
            "profile.password_manager_enabled", false,
            "profile.password_manager_leak_detection", false));
    return options;
  }
}
