package io.github.mdrylewicz.todomvc.page;

import static io.github.mdrylewicz.utility.XPath.hasText;

import org.openqa.selenium.By;

public final class TodoPage {
  private TodoPage() {}

  /** The filter links at the bottom of the list. */
  public enum Filter {
    ALL("All"),
    ACTIVE("Active"),
    COMPLETED("Completed");

    public final String label;

    Filter(String label) {
      this.label = label;
    }

    public static Filter fromLabel(String label) {
      for (Filter filter : values()) {
        if (filter.label.equals(label)) {
          return filter;
        }
      }
      throw new IllegalArgumentException("Unknown filter: " + label);
    }

    @Override
    public String toString() {
      return label;
    }
  }

  /** Relative to the base URL https://demo.playwright.dev/todomvc/ */
  public static final String PATH = "#/";

  public static final By NEW_TODO_INPUT =
      By.cssSelector("input[placeholder='What needs to be done?']");
  public static final By ITEMS = By.cssSelector("[data-testid='todo-item']");
  public static final By ITEM_TITLES = By.cssSelector("[data-testid='todo-title']");
  public static final By ITEM_COUNT = By.cssSelector("[data-testid='todo-count']");
  public static final By CLEAR_COMPLETED_BUTTON =
      By.xpath("//button[normalize-space()='Clear completed']");

  /**
   * The "Mark all as complete" checkbox is invisible (styled through its label), and Selenium only
   * clicks visible elements, so click the label instead.
   */
  public static final By TOGGLE_ALL_LABEL = By.cssSelector("label[for='toggle-all']");

  /** The text box shown after double-clicking an item. */
  public static final By EDIT_INPUT = By.cssSelector("[data-testid='todo-item'] input.edit");

  /** XPath of the list item with the given title. */
  private static String itemXPath(String title) {
    return "//*[@data-testid='todo-item'][.//*[@data-testid='todo-title'][%s]]"
        .formatted(hasText(title));
  }

  public static By item(String title) {
    return By.xpath(itemXPath(title));
  }

  public static By itemTitle(String title) {
    return By.xpath(itemXPath(title) + "//*[@data-testid='todo-title']");
  }

  public static By itemCheckbox(String title) {
    return By.xpath(itemXPath(title) + "//input[@type='checkbox']");
  }

  public static By itemDeleteButton(String title) {
    return By.xpath(itemXPath(title) + "//button[contains(@class, 'destroy')]");
  }

  public static By filterLink(Filter filter) {
    return By.linkText(filter.label);
  }
}
