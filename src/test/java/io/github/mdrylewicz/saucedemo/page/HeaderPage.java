package io.github.mdrylewicz.saucedemo.page;

import org.openqa.selenium.By;

/** Header and side menu, shown on every page after login. */
public final class HeaderPage {
  private HeaderPage() {}

  public static final By TITLE = By.cssSelector("[data-test='title']");
  public static final By CART_LINK = By.cssSelector("[data-test='shopping-cart-link']");
  public static final By CART_BADGE = By.cssSelector("[data-test='shopping-cart-badge']");
  public static final By MENU_BUTTON = By.id("react-burger-menu-btn");
  public static final By LOGOUT_LINK = By.cssSelector("[data-test='logout-sidebar-link']");
  public static final By RESET_APP_STATE_LINK = By.cssSelector("[data-test='reset-sidebar-link']");
}
