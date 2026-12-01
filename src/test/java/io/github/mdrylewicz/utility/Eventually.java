package io.github.mdrylewicz.utility;

import java.time.Duration;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.function.Supplier;
import org.openqa.selenium.WebDriverException;
import org.opentest4j.AssertionFailedError;

/**
 * Assertions that retry until they pass or time out, like Playwright's {@code expect()}.
 *
 * <p>After a click the page may need a moment to update (a React re-render, a request), so a plain
 * {@code assertEquals} on what's on screen would be flaky. These poll the value every 100 ms, up to
 * {@link BaseMethods#TIMEOUT}, and fail with the last value seen:
 *
 * <pre>{@code
 * Eventually.assertEquals("3", header::getCartBadgeText);
 * }</pre>
 */
public final class Eventually {
  private static final Duration POLL = Duration.ofMillis(100);

  private Eventually() {}

  public static <T> void assertEquals(T expected, Supplier<T> actual) {
    assertThat(actual, value -> Objects.equals(expected, value), show(expected), expected);
  }

  public static void assertTrue(Supplier<Boolean> condition, String description) {
    assertThat(condition, Boolean.TRUE::equals, description, true);
  }

  public static void assertFalse(Supplier<Boolean> condition, String description) {
    assertThat(condition, Boolean.FALSE::equals, description, false);
  }

  /**
   * Passes as soon as {@code actual} returns a value that matches {@code condition}.
   *
   * @param description what is expected, for the failure message, e.g. "URL ending /cart.html"
   */
  public static <T> void assertThat(
      Supplier<T> actual, Predicate<? super T> condition, String description) {
    assertThat(actual, condition, description, null);
  }

  private static <T> void assertThat(
      Supplier<T> actual, Predicate<? super T> condition, String description, Object expected) {
    long deadline = System.nanoTime() + BaseMethods.TIMEOUT.toNanos();
    T last = null;
    RuntimeException lastError = null;
    while (true) {
      try {
        last = actual.get();
        lastError = null;
        if (condition.test(last)) {
          return;
        }
      } catch (WebDriverException e) {
        // The element isn't there yet, or was re-rendered while we read it: try again.
        lastError = e;
      }
      if (System.nanoTime() > deadline) {
        break;
      }
      try {
        Thread.sleep(POLL);
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        throw new AssertionError("Interrupted while waiting for: " + description, e);
      }
    }

    String message =
        "Expected %s within %ss".formatted(description, BaseMethods.TIMEOUT.toSeconds());
    if (lastError != null) {
      throw new AssertionFailedError(message + ", but reading the value failed", lastError);
    }
    message += ", but was " + show(last);
    // With expected and actual set, IDEs show a diff.
    throw expected == null
        ? new AssertionFailedError(message)
        : new AssertionFailedError(message, expected, last);
  }

  /** Strings in quotes, so "" and " x " are visible in the message. */
  private static String show(Object value) {
    return value instanceof String text ? "\"" + text + "\"" : String.valueOf(value);
  }
}
