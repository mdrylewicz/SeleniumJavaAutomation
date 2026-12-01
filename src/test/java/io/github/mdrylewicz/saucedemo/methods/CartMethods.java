package io.github.mdrylewicz.saucedemo.methods;

import static io.github.mdrylewicz.saucedemo.page.CartPage.CHECKOUT_BUTTON;
import static io.github.mdrylewicz.saucedemo.page.CartPage.CONTINUE_SHOPPING_BUTTON;
import static io.github.mdrylewicz.saucedemo.page.CartPage.ITEM_NAMES;

import io.github.mdrylewicz.saucedemo.page.CartPage;
import io.github.mdrylewicz.utility.BaseMethods;
import io.qameta.allure.Step;
import java.util.List;
import org.openqa.selenium.WebDriver;

public class CartMethods extends BaseMethods {
  public CartMethods(WebDriver driver, String baseUrl) {
    super(driver, baseUrl);
  }

  @Step("Open cart page")
  public void open() {
    open(CartPage.PATH);
  }

  public List<String> getItemNames() {
    return texts(ITEM_NAMES);
  }

  @Step("Remove {name} from cart")
  public void remove(String name) {
    click(CartPage.removeButton(name));
  }

  @Step("Go to checkout")
  public void checkout() {
    click(CHECKOUT_BUTTON);
  }

  @Step("Continue shopping")
  public void continueShopping() {
    click(CONTINUE_SHOPPING_BUTTON);
  }
}
