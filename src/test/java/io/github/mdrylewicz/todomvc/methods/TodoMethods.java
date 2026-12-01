package io.github.mdrylewicz.todomvc.methods;

import static io.github.mdrylewicz.todomvc.page.TodoPage.CLEAR_COMPLETED_BUTTON;
import static io.github.mdrylewicz.todomvc.page.TodoPage.EDIT_INPUT;
import static io.github.mdrylewicz.todomvc.page.TodoPage.ITEMS;
import static io.github.mdrylewicz.todomvc.page.TodoPage.ITEM_COUNT;
import static io.github.mdrylewicz.todomvc.page.TodoPage.ITEM_TITLES;
import static io.github.mdrylewicz.todomvc.page.TodoPage.NEW_TODO_INPUT;
import static io.github.mdrylewicz.todomvc.page.TodoPage.TOGGLE_ALL_LABEL;

import io.github.mdrylewicz.todomvc.page.TodoPage;
import io.github.mdrylewicz.todomvc.page.TodoPage.Filter;
import io.github.mdrylewicz.utility.BaseMethods;
import io.qameta.allure.Step;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class TodoMethods extends BaseMethods {
  public TodoMethods(WebDriver driver, String baseUrl) {
    super(driver, baseUrl);
  }

  @Step("Open TodoMVC")
  public void open() {
    open(TodoPage.PATH);
  }

  @Step("Add todo: {titles}")
  public void add(String... titles) {
    for (String title : titles) {
      WebElement input = visible(NEW_TODO_INPUT);
      input.sendKeys(title);
      input.sendKeys(Keys.ENTER);
    }
  }

  @Step("Complete todo: {titles}")
  public void complete(String... titles) {
    for (String title : titles) {
      setChecked(title, true);
    }
  }

  @Step("Un-complete todo: {titles}")
  public void uncomplete(String... titles) {
    for (String title : titles) {
      setChecked(title, false);
    }
  }

  private void setChecked(String title, boolean checked) {
    WebElement checkbox =
        wait.until(ExpectedConditions.presenceOfElementLocated(TodoPage.itemCheckbox(title)));
    if (checkbox.isSelected() != checked) {
      checkbox.click();
    }
  }

  @Step("Mark all as complete")
  public void completeAll() {
    click(TOGGLE_ALL_LABEL);
  }

  /** The delete button only appears while the mouse is over the item. */
  @Step("Delete todo \"{title}\"")
  public void delete(String title) {
    hover(TodoPage.item(title));
    click(TodoPage.itemDeleteButton(title));
  }

  /** Double-click to edit, type the new text, then confirm with Enter (or cancel with Escape). */
  @Step("Edit todo \"{title}\" to \"{newTitle}\" and press {confirmKey}")
  public void edit(String title, String newTitle, String confirmKey) {
    doubleClick(TodoPage.itemTitle(title));
    WebElement input = visible(EDIT_INPUT);
    replaceText(input, newTitle);
    input.sendKeys(Keys.valueOf(confirmKey.toUpperCase(Locale.ROOT)));
  }

  @Step("Filter: {filter}")
  public void filter(Filter filter) {
    click(TodoPage.filterLink(filter));
  }

  @Step("Clear completed")
  public void clearCompleted() {
    click(CLEAR_COMPLETED_BUTTON);
  }

  @Step("Go back in browser history")
  public void goBack() {
    driver.navigate().back();
  }

  @Step("Reload the page")
  public void reload() {
    driver.navigate().refresh();
  }

  /** Titles of the todos shown, in order. */
  public List<String> getTitles() {
    return texts(ITEM_TITLES);
  }

  public int getItemCount() {
    return count(ITEMS);
  }

  /** "2 items left", or "" when the counter is hidden (empty list). */
  public String getItemCountText() {
    return isDisplayed(ITEM_COUNT) ? driver.findElement(ITEM_COUNT).getText() : "";
  }

  public boolean isCompleted(String title) {
    String classes = driver.findElement(TodoPage.item(title)).getDomAttribute("class");
    return classes != null && Arrays.asList(classes.split("\\s+")).contains("completed");
  }

  /** True when every todo is shown as completed. */
  public boolean areAllCompleted() {
    List<String> titles = getTitles();
    return !titles.isEmpty() && titles.stream().allMatch(this::isCompleted);
  }

  public boolean isChecked(String title) {
    return driver.findElement(TodoPage.itemCheckbox(title)).isSelected();
  }

  public boolean isClearCompletedShown() {
    return isDisplayed(CLEAR_COMPLETED_BUTTON);
  }

  /** What's typed in the "What needs to be done?" box. */
  public String getNewTodoText() {
    return visible(NEW_TODO_INPUT).getDomProperty("value");
  }

  public String getCurrentUrl() {
    return driver.getCurrentUrl();
  }
}
