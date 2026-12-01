package io.github.mdrylewicz.todomvc;

import io.github.mdrylewicz.todomvc.methods.TodoMethods;
import io.github.mdrylewicz.utility.AppConfig;
import io.github.mdrylewicz.utility.BrowserTest;
import io.qameta.allure.Epic;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;

/** Base class of every TodoMVC test class. Each test starts with the app open and empty. */
@Epic("TodoMVC")
@Tag("todomvc")
public abstract class TodoMvcTest extends BrowserTest {
  /** Trailing slash matters: page paths like "#/active" resolve against it. */
  public static final String BASE_URL =
      AppConfig.baseUrl("todomvc", "https://demo.playwright.dev/todomvc/");

  protected TodoMethods todo;

  @BeforeEach
  void openTodoMvc() {
    todo = new TodoMethods(driver, BASE_URL);
    todo.open();
  }
}
