package io.github.mdrylewicz.saucedemo.methods;

import static io.github.mdrylewicz.saucedemo.page.InventoryPage.ITEMS;
import static io.github.mdrylewicz.saucedemo.page.InventoryPage.ITEM_NAMES;
import static io.github.mdrylewicz.saucedemo.page.InventoryPage.ITEM_PRICES;
import static io.github.mdrylewicz.saucedemo.page.InventoryPage.SORT_DROPDOWN;

import io.github.mdrylewicz.saucedemo.page.InventoryPage;
import io.github.mdrylewicz.utility.BaseMethods;
import io.qameta.allure.Step;
import java.util.List;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.Select;

public class InventoryMethods extends BaseMethods {
  /** Values of the sort dropdown. */
  public enum SortOption {
    AZ("az"),
    ZA("za"),
    LOHI("lohi"),
    HILO("hilo");

    final String value;

    SortOption(String value) {
      this.value = value;
    }
  }

  public InventoryMethods(WebDriver driver, String baseUrl) {
    super(driver, baseUrl);
  }

  @Step("Open inventory page")
  public void open() {
    open(InventoryPage.PATH);
  }

  @Step("Add to cart: {names}")
  public void addToCart(String... names) {
    for (String name : names) {
      click(InventoryPage.addToCartButton(name));
    }
  }

  @Step("Remove from cart: {names}")
  public void removeFromCart(String... names) {
    for (String name : names) {
      click(InventoryPage.removeButton(name));
    }
  }

  @Step("Sort products by {option}")
  public void sortBy(SortOption option) {
    new Select(visible(SORT_DROPDOWN)).selectByValue(option.value);
  }

  public int getProductCount() {
    return count(ITEMS);
  }

  public List<String> getProductNames() {
    return texts(ITEM_NAMES);
  }

  public List<Double> getProductPrices() {
    return texts(ITEM_PRICES).stream().map(TestData::parsePrice).toList();
  }

  @Step("Read price of {name}")
  public double getPrice(String name) {
    return TestData.parsePrice(text(InventoryPage.itemPrice(name)));
  }

  public boolean isAddToCartButtonShown(String name) {
    return isDisplayed(InventoryPage.addToCartButton(name));
  }
}
