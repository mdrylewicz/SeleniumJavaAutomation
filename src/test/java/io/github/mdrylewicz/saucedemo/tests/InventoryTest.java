package io.github.mdrylewicz.saucedemo.tests;

import io.github.mdrylewicz.saucedemo.SauceDemoTest;
import io.github.mdrylewicz.saucedemo.methods.InventoryMethods.SortOption;
import io.github.mdrylewicz.saucedemo.methods.TestData.Products;
import io.github.mdrylewicz.utility.Eventually;
import io.qameta.allure.Feature;
import java.util.Comparator;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@DisplayName("Inventory")
@Feature("Inventory")
class InventoryTest extends SauceDemoTest {
  @BeforeEach
  void logIn() {
    login.loginAs();
  }

  /** The list is re-rendered after sorting, so poll until it is in the expected order. */
  private static <T extends Comparable<T>> void assertSorted(
      java.util.function.Supplier<List<T>> values, Comparator<T> order, String description) {
    Eventually.assertThat(
        values,
        list -> !list.isEmpty() && list.equals(list.stream().sorted(order).toList()),
        "sorted " + description);
  }

  @Test
  @DisplayName("shows all six products")
  void showsAllSixProducts() {
    Eventually.assertEquals(6, inventory::getProductCount);
  }

  @Test
  @DisplayName("products are sorted A to Z by default")
  void productsAreSortedAToZByDefault() {
    assertSorted(inventory::getProductNames, Comparator.naturalOrder(), "A to Z");
  }

  @Test
  @DisplayName("sort by name Z to A")
  void sortByNameZToA() {
    inventory.sortBy(SortOption.ZA);
    assertSorted(inventory::getProductNames, Comparator.reverseOrder(), "Z to A");
  }

  @Test
  @DisplayName("sort by price low to high")
  void sortByPriceLowToHigh() {
    inventory.sortBy(SortOption.LOHI);
    assertSorted(inventory::getProductPrices, Comparator.naturalOrder(), "low to high");
  }

  @Test
  @DisplayName("sort by price high to low")
  void sortByPriceHighToLow() {
    inventory.sortBy(SortOption.HILO);
    assertSorted(inventory::getProductPrices, Comparator.reverseOrder(), "high to low");
  }

  @Test
  @Tag("smoke")
  @DisplayName("adding products updates the cart badge")
  void addingProductsUpdatesTheCartBadge() {
    Eventually.assertFalse(header::isCartBadgeShown, "no cart badge");

    inventory.addToCart(Products.BACKPACK);
    Eventually.assertEquals("1", header::getCartBadgeText);

    inventory.addToCart(Products.BIKE_LIGHT, Products.ONESIE);
    Eventually.assertEquals("3", header::getCartBadgeText);
  }

  @Test
  @DisplayName("removing a product updates the cart badge")
  void removingAProductUpdatesTheCartBadge() {
    inventory.addToCart(Products.BACKPACK, Products.BIKE_LIGHT);
    inventory.removeFromCart(Products.BACKPACK);

    Eventually.assertEquals("1", header::getCartBadgeText);
    Eventually.assertTrue(
        () -> inventory.isAddToCartButtonShown(Products.BACKPACK), "Add to cart button shown");
  }
}
