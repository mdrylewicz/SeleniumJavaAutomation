package io.github.mdrylewicz.saucedemo.tests;

import static io.github.mdrylewicz.saucedemo.methods.TestData.CUSTOMER;
import static org.junit.jupiter.api.Assertions.assertEquals;

import io.github.mdrylewicz.saucedemo.SauceDemoTest;
import io.github.mdrylewicz.saucedemo.methods.CheckoutMethods.OrderSummary;
import io.github.mdrylewicz.saucedemo.methods.TestData.Customer;
import io.github.mdrylewicz.saucedemo.methods.TestData.Products;
import io.github.mdrylewicz.saucedemo.page.CheckoutPage;
import io.github.mdrylewicz.saucedemo.page.InventoryPage;
import io.github.mdrylewicz.utility.Eventually;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@DisplayName("Checkout")
@Feature("Checkout")
class CheckoutTest extends SauceDemoTest {
  @BeforeEach
  void atCheckout() {
    login.loginAs();
    inventory.addToCart(Products.BACKPACK, Products.BIKE_LIGHT);
    header.openCart();
    cart.checkout();
  }

  @Test
  @Tag("smoke")
  @Severity(SeverityLevel.CRITICAL)
  @DisplayName("user can complete a purchase")
  void userCanCompleteAPurchase() {
    checkout.completeOrder();

    assertUrlEndsWith(CheckoutPage.COMPLETE_PATH);
    Eventually.assertEquals("Thank you for your order!", checkout::getCompleteHeader);
    Eventually.assertFalse(header::isCartBadgeShown, "no cart badge");
  }

  @Test
  @DisplayName("overview totals add up")
  void overviewTotalsAddUp() {
    checkout.fillInformation();
    checkout.continueToOverview();

    List<Double> prices = checkout.getItemPrices();
    OrderSummary summary = checkout.getSummary();

    assertEquals(prices.stream().mapToDouble(Double::doubleValue).sum(), summary.subtotal(), 0.005);
    assertEquals(summary.subtotal() + summary.tax(), summary.total(), 0.005);
  }

  @Test
  @DisplayName("first name is required")
  void firstNameIsRequired() {
    checkout.fillInformation(new Customer(null, CUSTOMER.lastName(), CUSTOMER.postalCode()));
    checkout.continueToOverview();
    Eventually.assertEquals("Error: First Name is required", checkout::getErrorMessage);
  }

  @Test
  @DisplayName("last name is required")
  void lastNameIsRequired() {
    checkout.fillInformation(new Customer(CUSTOMER.firstName(), null, CUSTOMER.postalCode()));
    checkout.continueToOverview();
    Eventually.assertEquals("Error: Last Name is required", checkout::getErrorMessage);
  }

  @Test
  @DisplayName("postal code is required")
  void postalCodeIsRequired() {
    checkout.fillInformation(new Customer(CUSTOMER.firstName(), CUSTOMER.lastName(), null));
    checkout.continueToOverview();
    Eventually.assertEquals("Error: Postal Code is required", checkout::getErrorMessage);
  }

  @Test
  @DisplayName("Back Home returns to the products page")
  void backHomeReturnsToTheProductsPage() {
    checkout.completeOrder();
    checkout.backHome();
    assertUrlEndsWith(InventoryPage.PATH);
  }
}
