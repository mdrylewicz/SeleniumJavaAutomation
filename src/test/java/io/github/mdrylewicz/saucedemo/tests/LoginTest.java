package io.github.mdrylewicz.saucedemo.tests;

import static io.github.mdrylewicz.saucedemo.methods.TestData.PASSWORD;

import io.github.mdrylewicz.saucedemo.SauceDemoTest;
import io.github.mdrylewicz.saucedemo.methods.TestData.Users;
import io.github.mdrylewicz.saucedemo.page.InventoryPage;
import io.github.mdrylewicz.saucedemo.page.LoginPage;
import io.github.mdrylewicz.utility.Eventually;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@DisplayName("Login")
@Feature("Login")
class LoginTest extends SauceDemoTest {
  @BeforeEach
  void openLoginPage() {
    login.open();
  }

  @Test
  @Tag("smoke")
  @Severity(SeverityLevel.CRITICAL)
  @DisplayName("standard user can log in")
  void standardUserCanLogIn() {
    login.login(Users.STANDARD, PASSWORD);
    assertUrlEndsWith(InventoryPage.PATH);
    Eventually.assertEquals("Products", header::getTitle);
  }

  @Test
  @DisplayName("locked out user sees an error")
  void lockedOutUserSeesAnError() {
    login.login(Users.LOCKED_OUT, PASSWORD);
    Eventually.assertEquals(
        "Epic sadface: Sorry, this user has been locked out.", login::getErrorMessage);
  }

  @Test
  @DisplayName("wrong password shows an error")
  void wrongPasswordShowsAnError() {
    login.login(Users.STANDARD, "wrong_password");
    Eventually.assertEquals(
        "Epic sadface: Username and password do not match any user in this service",
        login::getErrorMessage);
  }

  @Test
  @DisplayName("username is required")
  void usernameIsRequired() {
    login.login("", PASSWORD);
    Eventually.assertEquals("Epic sadface: Username is required", login::getErrorMessage);
  }

  @Test
  @DisplayName("password is required")
  void passwordIsRequired() {
    login.login(Users.STANDARD, "");
    Eventually.assertEquals("Epic sadface: Password is required", login::getErrorMessage);
  }

  @Test
  @DisplayName("inventory page is not reachable without logging in")
  void inventoryPageIsNotReachableWithoutLoggingIn() {
    inventory.open();
    String expected = "You can only access '/inventory.html' when you are logged in.";
    Eventually.assertThat(
        login::getErrorMessage, message -> message.contains(expected), "containing " + expected);
  }

  @Test
  @DisplayName("user can log out")
  void userCanLogOut() {
    login.login(Users.STANDARD, PASSWORD);
    header.logout();
    assertUrlEndsWith(LoginPage.PATH);
    Eventually.assertTrue(login::isLoginButtonShown, "login button shown");
  }
}
