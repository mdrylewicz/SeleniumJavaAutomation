package io.github.mdrylewicz.saucedemo.methods;

import static io.github.mdrylewicz.saucedemo.page.LoginPage.ERROR_MESSAGE;
import static io.github.mdrylewicz.saucedemo.page.LoginPage.LOGIN_BUTTON;
import static io.github.mdrylewicz.saucedemo.page.LoginPage.PASSWORD_INPUT;
import static io.github.mdrylewicz.saucedemo.page.LoginPage.USERNAME_INPUT;

import io.github.mdrylewicz.saucedemo.page.LoginPage;
import io.github.mdrylewicz.utility.BaseMethods;
import io.qameta.allure.Step;
import org.openqa.selenium.WebDriver;

public class LoginMethods extends BaseMethods {
  public LoginMethods(WebDriver driver, String baseUrl) {
    super(driver, baseUrl);
  }

  @Step("Open login page")
  public void open() {
    open(LoginPage.PATH);
  }

  @Step("Log in with username \"{username}\"")
  public void login(String username, String password) {
    type(USERNAME_INPUT, username);
    type(PASSWORD_INPUT, password);
    click(LOGIN_BUTTON);
  }

  /** Open the login page and sign in with one of the demo accounts. */
  @Step("Log in as {username}")
  public void loginAs(String username) {
    open();
    login(username, TestData.PASSWORD);
  }

  public void loginAs() {
    loginAs(TestData.Users.STANDARD);
  }

  public String getErrorMessage() {
    return text(ERROR_MESSAGE);
  }

  public boolean isLoginButtonShown() {
    return isDisplayed(LOGIN_BUTTON);
  }
}
