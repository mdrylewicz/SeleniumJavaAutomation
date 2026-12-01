package io.github.mdrylewicz.shadymeadows.page;

import static io.github.mdrylewicz.utility.XPath.hasText;

import org.openqa.selenium.By;

/** Locators for the Shady Meadows B&amp;B home page. */
public final class HomePage {
  private HomePage() {}

  public static final String PATH = "/";

  /** The browser loads the room list from this endpoint after the page opens. */
  public static final String ROOMS_ENDPOINT = "/ui-api/room";

  public static final By ROOMS_SECTION = By.id("rooms");

  /** The site has no test IDs on room cards; the component class is the most stable hook. */
  public static final By ROOM_CARDS = By.cssSelector(".room-card");

  /** The room card whose title (a heading) is the given room type, e.g. "Double". */
  public static By roomCard(String type) {
    return By.xpath(
        ("//*[contains(concat(' ', normalize-space(@class), ' '), ' room-card ')]"
                + "[.//*[self::h1 or self::h2 or self::h3 or self::h4 or self::h5 or self::h6][%s]]")
            .formatted(hasText(type)));
  }
}
