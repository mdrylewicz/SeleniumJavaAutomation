package io.github.mdrylewicz.saucedemo.page;

import static io.github.mdrylewicz.utility.XPath.hasText;

import org.openqa.selenium.By;

public final class CartPage {
  private CartPage() {}

  public static final String PATH = "/cart.html";

  public static final By ITEMS = By.cssSelector("[data-test='inventory-item']");
  public static final By ITEM_NAMES = By.cssSelector("[data-test='inventory-item-name']");
  public static final By CHECKOUT_BUTTON = By.cssSelector("[data-test='checkout']");
  public static final By CONTINUE_SHOPPING_BUTTON =
      By.cssSelector("[data-test='continue-shopping']");

  public static By removeButton(String name) {
    return By.xpath(
        "//*[@data-test='inventory-item'][.//*[@data-test='inventory-item-name'][%s]]//button[normalize-space()='Remove']"
            .formatted(hasText(name)));
  }
}
