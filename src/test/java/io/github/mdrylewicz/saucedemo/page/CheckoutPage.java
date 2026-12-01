package io.github.mdrylewicz.saucedemo.page;

import org.openqa.selenium.By;

/** All three checkout steps: your information, overview, complete. */
public final class CheckoutPage {
  private CheckoutPage() {}

  public static final String INFO_PATH = "/checkout-step-one.html";
  public static final String OVERVIEW_PATH = "/checkout-step-two.html";
  public static final String COMPLETE_PATH = "/checkout-complete.html";

  // Step one: your information
  public static final By FIRST_NAME_INPUT = By.cssSelector("[data-test='firstName']");
  public static final By LAST_NAME_INPUT = By.cssSelector("[data-test='lastName']");
  public static final By POSTAL_CODE_INPUT = By.cssSelector("[data-test='postalCode']");
  public static final By CONTINUE_BUTTON = By.cssSelector("[data-test='continue']");
  public static final By CANCEL_BUTTON = By.cssSelector("[data-test='cancel']");
  public static final By ERROR_MESSAGE = By.cssSelector("[data-test='error']");

  // Step two: overview
  public static final By ITEM_NAMES = By.cssSelector("[data-test='inventory-item-name']");
  public static final By ITEM_PRICES = By.cssSelector("[data-test='inventory-item-price']");
  public static final By SUBTOTAL_LABEL = By.cssSelector("[data-test='subtotal-label']");
  public static final By TAX_LABEL = By.cssSelector("[data-test='tax-label']");
  public static final By TOTAL_LABEL = By.cssSelector("[data-test='total-label']");
  public static final By FINISH_BUTTON = By.cssSelector("[data-test='finish']");

  // Complete
  public static final By COMPLETE_HEADER = By.cssSelector("[data-test='complete-header']");
  public static final By BACK_HOME_BUTTON = By.cssSelector("[data-test='back-to-products']");
}
