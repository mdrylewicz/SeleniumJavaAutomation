package io.github.mdrylewicz.utility;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import io.qameta.allure.Allure;
import io.qameta.allure.AttachmentOptions;
import java.io.ByteArrayInputStream;
import java.util.Map;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

/**
 * Allure helpers shared by every application's tests.
 *
 * <p>Labels that are fixed for a class or test (epic, feature, severity) use the Allure annotations
 * directly, e.g. {@code @Feature("Login")}. These helpers cover what happens at run time.
 */
public final class AllureUtils {
  private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

  private AllureUtils() {}

  /** Attaches a screenshot of the browser window to the report. */
  public static void attachScreenshot(WebDriver driver, String name) {
    byte[] png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
    Allure.attachment(
        name,
        "image/png",
        new ByteArrayInputStream(png),
        AttachmentOptions.withFileExtension("png"));
  }

  public static void attachText(String name, String text) {
    Allure.attachment(name, "text/plain", text);
  }

  public static void attachHtml(String name, String html) {
    Allure.attachment(name, "text/html", html, AttachmentOptions.withFileExtension("html"));
  }

  public static void attachJson(String name, Object data) {
    Allure.attachment(
        name, "application/json", GSON.toJson(data), AttachmentOptions.withFileExtension("json"));
  }

  /** Shows each column of a data-driven row as a parameter on the test in the report. */
  public static void parameters(Map<String, String> row) {
    row.forEach(Allure::parameter);
  }
}
