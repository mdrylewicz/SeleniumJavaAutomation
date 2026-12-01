package io.github.mdrylewicz.saucedemo.page;

import static io.github.mdrylewicz.utility.XPath.hasText;

import org.openqa.selenium.By;

public final class InventoryPage {
  private InventoryPage() {}

  public static final String PATH = "/inventory.html";

  public static final By ITEMS = By.cssSelector("[data-test='inventory-item']");
  public static final By ITEM_NAMES = By.cssSelector("[data-test='inventory-item-name']");
  public static final By ITEM_PRICES = By.cssSelector("[data-test='inventory-item-price']");
  public static final By SORT_DROPDOWN = By.cssSelector("[data-test='product-sort-container']");

  /** XPath of the product card with the given name. */
  private static String item(String name) {
    return "//*[@data-test='inventory-item'][.//*[@data-test='inventory-item-name'][%s]]"
        .formatted(hasText(name));
  }

  public static By itemPrice(String name) {
    return By.xpath(item(name) + "//*[@data-test='inventory-item-price']");
  }

  public static By addToCartButton(String name) {
    return By.xpath(item(name) + "//button[normalize-space()='Add to cart']");
  }

  public static By removeButton(String name) {
    return By.xpath(item(name) + "//button[normalize-space()='Remove']");
  }
}
