package io.github.mdrylewicz.saucedemo.page;

import org.openqa.selenium.By;

/** Locators for the login page. Sauce Demo tags its elements with data-test="...". */
public final class LoginPage {
  private LoginPage() {}

  public static final String PATH = "/";

  public static final By USERNAME_INPUT = By.cssSelector("[data-test='username']");
  public static final By PASSWORD_INPUT = By.cssSelector("[data-test='password']");
  public static final By LOGIN_BUTTON = By.cssSelector("[data-test='login-button']");
  public static final By ERROR_MESSAGE = By.cssSelector("[data-test='error']");
}
