package io.github.mdrylewicz.saucedemo.methods;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Static test data for Sauce Demo. Accounts are the ones published on its login page. */
public final class TestData {
  private TestData() {}

  public static final String PASSWORD = "secret_sauce";

  public static final class Users {
    private Users() {}

    public static final String STANDARD = "standard_user";
    public static final String LOCKED_OUT = "locked_out_user";
    public static final String PROBLEM = "problem_user";
    public static final String PERFORMANCE_GLITCH = "performance_glitch_user";
    public static final String ERROR = "error_user";
    public static final String VISUAL = "visual_user";
  }

  public static final class Products {
    private Products() {}

    public static final String BACKPACK = "Sauce Labs Backpack";
    public static final String BIKE_LIGHT = "Sauce Labs Bike Light";
    public static final String BOLT_T_SHIRT = "Sauce Labs Bolt T-Shirt";
    public static final String FLEECE_JACKET = "Sauce Labs Fleece Jacket";
    public static final String ONESIE = "Sauce Labs Onesie";
    public static final String RED_T_SHIRT = "Test.allTheThings() T-Shirt (Red)";
  }

  /** Checkout details. A null field is left empty, to test the required-field errors. */
  public record Customer(String firstName, String lastName, String postalCode) {
    @Override
    public String toString() {
      return String.join(
          " ",
          java.util.stream.Stream.of(firstName, lastName, postalCode)
              .filter(java.util.Objects::nonNull)
              .toList());
    }
  }

  public static final Customer CUSTOMER = new Customer("Test", "User", "12345");

  private static final Pattern PRICE = Pattern.compile("\\$(\\d+(?:\\.\\d+)?)");

  /** "$29.99" or "Total: $32.39" -&gt; 29.99 / 32.39 */
  public static double parsePrice(String text) {
    Matcher match = PRICE.matcher(text == null ? "" : text);
    if (!match.find()) {
      throw new IllegalArgumentException("No price found in \"" + text + "\"");
    }
    return Double.parseDouble(match.group(1));
  }
}
