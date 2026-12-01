package io.github.mdrylewicz.saucedemo.methods;

import static io.github.mdrylewicz.saucedemo.page.CheckoutPage.BACK_HOME_BUTTON;
import static io.github.mdrylewicz.saucedemo.page.CheckoutPage.COMPLETE_HEADER;
import static io.github.mdrylewicz.saucedemo.page.CheckoutPage.CONTINUE_BUTTON;
import static io.github.mdrylewicz.saucedemo.page.CheckoutPage.ERROR_MESSAGE;
import static io.github.mdrylewicz.saucedemo.page.CheckoutPage.FINISH_BUTTON;
import static io.github.mdrylewicz.saucedemo.page.CheckoutPage.FIRST_NAME_INPUT;
import static io.github.mdrylewicz.saucedemo.page.CheckoutPage.ITEM_PRICES;
import static io.github.mdrylewicz.saucedemo.page.CheckoutPage.LAST_NAME_INPUT;
import static io.github.mdrylewicz.saucedemo.page.CheckoutPage.POSTAL_CODE_INPUT;
import static io.github.mdrylewicz.saucedemo.page.CheckoutPage.SUBTOTAL_LABEL;
import static io.github.mdrylewicz.saucedemo.page.CheckoutPage.TAX_LABEL;
import static io.github.mdrylewicz.saucedemo.page.CheckoutPage.TOTAL_LABEL;

import io.github.mdrylewicz.saucedemo.methods.TestData.Customer;
import io.github.mdrylewicz.utility.BaseMethods;
import io.qameta.allure.Step;
import java.util.List;
import org.openqa.selenium.WebDriver;

public class CheckoutMethods extends BaseMethods {
  public record OrderSummary(double subtotal, double tax, double total) {}

  public CheckoutMethods(WebDriver driver, String baseUrl) {
    super(driver, baseUrl);
  }

  /** Fills only the fields that are set, so tests can leave one out on purpose. */
  @Step("Fill in customer information {info}")
  public void fillInformation(Customer info) {
    if (info.firstName() != null) {
      type(FIRST_NAME_INPUT, info.firstName());
    }
    if (info.lastName() != null) {
      type(LAST_NAME_INPUT, info.lastName());
    }
    if (info.postalCode() != null) {
      type(POSTAL_CODE_INPUT, info.postalCode());
    }
  }

  public void fillInformation() {
    fillInformation(TestData.CUSTOMER);
  }

  @Step("Continue to overview")
  public void continueToOverview() {
    click(CONTINUE_BUTTON);
  }

  @Step("Finish order")
  public void finish() {
    click(FINISH_BUTTON);
  }

  @Step("Back home")
  public void backHome() {
    click(BACK_HOME_BUTTON);
  }

  /** Step one + step two: enter customer info and place the order. */
  @Step("Complete order")
  public void completeOrder() {
    fillInformation(TestData.CUSTOMER);
    continueToOverview();
    finish();
  }

  public String getErrorMessage() {
    return text(ERROR_MESSAGE);
  }

  public String getCompleteHeader() {
    return text(COMPLETE_HEADER);
  }

  @Step("Read item prices")
  public List<Double> getItemPrices() {
    visible(ITEM_PRICES);
    return texts(ITEM_PRICES).stream().map(TestData::parsePrice).toList();
  }

  @Step("Read order totals")
  public OrderSummary getSummary() {
    return new OrderSummary(
        TestData.parsePrice(text(SUBTOTAL_LABEL)),
        TestData.parsePrice(text(TAX_LABEL)),
        TestData.parsePrice(text(TOTAL_LABEL)));
  }
}
