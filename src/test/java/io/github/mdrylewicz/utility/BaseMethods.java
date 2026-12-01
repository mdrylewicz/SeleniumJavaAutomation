package io.github.mdrylewicz.utility;

import java.net.URI;
import java.time.Duration;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.Platform;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Base class of every methods class: the WebDriver calls with explicit waits, so the methods
 * classes read like steps and never need Thread.sleep.
 *
 * <p>Every action waits for its element first (visible, or clickable for clicks), up to {@link
 * #TIMEOUT}.
 */
public abstract class BaseMethods {
  public static final Duration TIMEOUT = Duration.ofSeconds(Long.getLong("timeout.seconds", 10));

  protected final WebDriver driver;
  protected final String baseUrl;
  protected final WebDriverWait wait;

  /**
   * @param baseUrl the app's address; {@link #open(String)} resolves paths against it
   */
  protected BaseMethods(WebDriver driver, String baseUrl) {
    this.driver = driver;
    this.baseUrl = baseUrl;
    this.wait = new WebDriverWait(driver, TIMEOUT);
    wait.ignoring(StaleElementReferenceException.class);
  }

  /** Opens a path relative to the base URL, e.g. "/inventory.html" or "#/active". */
  protected void open(String path) {
    driver.get(URI.create(baseUrl).resolve(path).toString());
  }

  protected WebElement visible(By locator) {
    return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
  }

  protected void click(By locator) {
    wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
  }

  /** Replaces the field's text, like a user would: select everything, then type over it. */
  protected void type(By locator, String text) {
    replaceText(visible(locator), text);
  }

  protected void replaceText(WebElement field, String text) {
    Keys modifier = Platform.getCurrent().is(Platform.MAC) ? Keys.COMMAND : Keys.CONTROL;
    field.sendKeys(Keys.chord(modifier, "a"), Keys.BACK_SPACE);
    field.sendKeys(text);
  }

  protected void doubleClick(By locator) {
    new Actions(driver).doubleClick(visible(locator)).perform();
  }

  protected void hover(By locator) {
    new Actions(driver).moveToElement(visible(locator)).perform();
  }

  /** The element's visible text (waits until it's visible). */
  protected String text(By locator) {
    return visible(locator).getText();
  }

  /**
   * The visible text of every matching element, in page order; empty if there are none. Doesn't
   * wait: use it inside {@link Eventually} or after a wait.
   */
  protected List<String> texts(By locator) {
    return driver.findElements(locator).stream().map(WebElement::getText).toList();
  }

  /** True if the element exists and is visible right now. Doesn't wait. */
  protected boolean isDisplayed(By locator) {
    List<WebElement> elements = driver.findElements(locator);
    try {
      return !elements.isEmpty() && elements.get(0).isDisplayed();
    } catch (StaleElementReferenceException e) {
      return false;
    }
  }

  protected int count(By locator) {
    return driver.findElements(locator).size();
  }
}
