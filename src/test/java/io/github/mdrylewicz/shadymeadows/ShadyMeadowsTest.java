package io.github.mdrylewicz.shadymeadows;

import io.github.mdrylewicz.shadymeadows.methods.HomeMethods;
import io.github.mdrylewicz.shadymeadows.methods.RoomApi;
import io.github.mdrylewicz.utility.Api;
import io.github.mdrylewicz.utility.AppConfig;
import io.github.mdrylewicz.utility.BrowserTest;
import io.qameta.allure.Epic;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;

/**
 * Base class of the Shady Meadows B&amp;B (Restful Booker Platform) tests: the UI is checked
 * against its public API.
 */
@Epic("Shady Meadows B&B")
@Tag("shadymeadows")
public abstract class ShadyMeadowsTest extends BrowserTest {
  public static final String BASE_URL =
      AppConfig.baseUrl("shadymeadows", "https://automationintesting.online");

  protected HomeMethods home;
  protected RoomApi roomApi;

  @BeforeEach
  void createMethods() {
    home = new HomeMethods(driver, BASE_URL);
    roomApi = new RoomApi(Api.spec(BASE_URL));
  }

  /** The mocked tests intercept the browser's API calls, which needs WebDriver BiDi. */
  @Override
  protected boolean needsBiDi() {
    return true;
  }
}
