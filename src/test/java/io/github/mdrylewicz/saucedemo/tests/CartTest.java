package io.github.mdrylewicz.saucedemo.tests;

import io.github.mdrylewicz.saucedemo.SauceDemoTest;
import io.github.mdrylewicz.saucedemo.methods.TestData.Products;
import io.github.mdrylewicz.saucedemo.page.CheckoutPage;
import io.github.mdrylewicz.saucedemo.page.InventoryPage;
import io.github.mdrylewicz.utility.Eventually;
import io.qameta.allure.Feature;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Cart")
@Feature("Cart")
class CartTest extends SauceDemoTest {
  @BeforeEach
  void twoProductsInCart() {
    login.loginAs();
    inventory.addToCart(Products.BACKPACK, Products.FLEECE_JACKET);
    header.openCart();
  }

  @Test
  @DisplayName("shows the products that were added")
  void showsTheProductsThatWereAdded() {
    Eventually.assertEquals("Your Cart", header::getTitle);
    Eventually.assertEquals(List.of(Products.BACKPACK, Products.FLEECE_JACKET), cart::getItemNames);
  }

  @Test
  @DisplayName("removing a product takes it out of the cart")
  void removingAProductTakesItOutOfTheCart() {
    cart.remove(Products.BACKPACK);
    Eventually.assertEquals(List.of(Products.FLEECE_JACKET), cart::getItemNames);
    Eventually.assertEquals("1", header::getCartBadgeText);
  }

  @Test
  @DisplayName("cart is kept after continuing shopping")
  void cartIsKeptAfterContinuingShopping() {
    cart.continueShopping();
    assertUrlEndsWith(InventoryPage.PATH);
    Eventually.assertEquals("2", header::getCartBadgeText);
  }

  @Test
  @DisplayName("checkout button goes to the information step")
  void checkoutButtonGoesToTheInformationStep() {
    cart.checkout();
    assertUrlEndsWith(CheckoutPage.INFO_PATH);
  }
}
