package io.github.mdrylewicz.saucedemo.methods;

import static io.github.mdrylewicz.saucedemo.page.HeaderPage.CART_BADGE;
import static io.github.mdrylewicz.saucedemo.page.HeaderPage.CART_LINK;
import static io.github.mdrylewicz.saucedemo.page.HeaderPage.LOGOUT_LINK;
import static io.github.mdrylewicz.saucedemo.page.HeaderPage.MENU_BUTTON;
import static io.github.mdrylewicz.saucedemo.page.HeaderPage.TITLE;

import io.github.mdrylewicz.utility.BaseMethods;
import io.qameta.allure.Step;
import org.openqa.selenium.WebDriver;

public class HeaderMethods extends BaseMethods {
  public HeaderMethods(WebDriver driver, String baseUrl) {
    super(driver, baseUrl);
  }

  @Step("Open cart")
  public void openCart() {
    click(CART_LINK);
  }

  @Step("Log out")
  public void logout() {
    click(MENU_BUTTON);
    click(LOGOUT_LINK);
  }

  public String getTitle() {
    return text(TITLE);
  }

  public boolean isCartBadgeShown() {
    return isDisplayed(CART_BADGE);
  }

  /** The number on the cart icon, or "" when the cart is empty (no badge). */
  public String getCartBadgeText() {
    return isCartBadgeShown() ? driver.findElement(CART_BADGE).getText() : "";
  }
}
