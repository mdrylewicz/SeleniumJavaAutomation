package io.github.mdrylewicz.saucedemo;

import io.github.mdrylewicz.saucedemo.methods.CartMethods;
import io.github.mdrylewicz.saucedemo.methods.CheckoutMethods;
import io.github.mdrylewicz.saucedemo.methods.HeaderMethods;
import io.github.mdrylewicz.saucedemo.methods.InventoryMethods;
import io.github.mdrylewicz.saucedemo.methods.LoginMethods;
import io.github.mdrylewicz.utility.AppConfig;
import io.github.mdrylewicz.utility.BrowserTest;
import io.qameta.allure.Epic;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;

/**
 * Base class of every Sauce Demo test class: the app's base URL, and the methods classes, created
 * fresh for each test. Register each new methods class here.
 */
@Epic("Sauce Demo")
@Tag("saucedemo")
public abstract class SauceDemoTest extends BrowserTest {
  public static final String BASE_URL = AppConfig.baseUrl("saucedemo", "https://www.saucedemo.com");

  protected LoginMethods login;
  protected HeaderMethods header;
  protected InventoryMethods inventory;
  protected CartMethods cart;
  protected CheckoutMethods checkout;

  @BeforeEach
  void createMethods() {
    login = new LoginMethods(driver, BASE_URL);
    header = new HeaderMethods(driver, BASE_URL);
    inventory = new InventoryMethods(driver, BASE_URL);
    cart = new CartMethods(driver, BASE_URL);
    checkout = new CheckoutMethods(driver, BASE_URL);
  }
}
