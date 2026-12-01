package io.github.mdrylewicz.shadymeadows.methods;

import static io.github.mdrylewicz.shadymeadows.page.HomePage.ROOMS_SECTION;
import static io.github.mdrylewicz.shadymeadows.page.HomePage.ROOM_CARDS;

import io.github.mdrylewicz.shadymeadows.methods.RoomApi.Room;
import io.github.mdrylewicz.shadymeadows.methods.RoomApi.RoomList;
import io.github.mdrylewicz.shadymeadows.page.HomePage;
import io.github.mdrylewicz.utility.BaseMethods;
import io.qameta.allure.Step;
import java.util.List;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.bidi.module.Network;
import org.openqa.selenium.bidi.network.AddInterceptParameters;
import org.openqa.selenium.bidi.network.BytesValue;
import org.openqa.selenium.bidi.network.Header;
import org.openqa.selenium.bidi.network.InterceptPhase;
import org.openqa.selenium.bidi.network.ProvideResponseParameters;
import org.openqa.selenium.bidi.network.UrlPattern;

public class HomeMethods extends BaseMethods {
  public HomeMethods(WebDriver driver, String baseUrl) {
    super(driver, baseUrl);
  }

  @Step("Open home page")
  public void open() {
    open(HomePage.PATH);
  }

  /**
   * Serves the given rooms instead of the real API response, so the UI can be tested with exact,
   * known data and without changing anything on the server. Call before open().
   *
   * <p>Uses WebDriver BiDi (the W3C successor of the Chrome DevTools Protocol), so it works in
   * Chrome, Edge and Firefox. The driver must be started with BiDi on (see
   * ShadyMeadowsTest#needsBiDi). The interception ends when the browser is quit.
   */
  @Step("Mock room API with {rooms}")
  public void mockRooms(List<Room> rooms) {
    String body = RoomApi.GSON.toJson(new RoomList(rooms));
    Network network = new Network(driver);
    String intercept =
        network.addIntercept(
            new AddInterceptParameters(InterceptPhase.BEFORE_REQUEST_SENT)
                .urlPattern(new UrlPattern().pathname(HomePage.ROOMS_ENDPOINT)));
    network.onBeforeRequestSent(event -> {
      if (!event.isBlocked() || !event.getIntercepts().contains(intercept)) {
        return;
      }
      network.provideResponse(
          new ProvideResponseParameters(event.getRequest().getRequestId())
              .statusCode(200)
              .reasonPhrase("OK")
              .headers(List.of(new Header("Content-Type", string("application/json"))))
              .body(string(body)));
    });
  }

  private static BytesValue string(String value) {
    return new BytesValue(BytesValue.Type.STRING, value);
  }

  public boolean isRoomsSectionShown() {
    return isDisplayed(ROOMS_SECTION);
  }

  public int getRoomCardCount() {
    return count(ROOM_CARDS);
  }

  public boolean isRoomCardShown(String type) {
    return isDisplayed(HomePage.roomCard(type));
  }

  /** All visible text of a room card: name, description, features and price. */
  public String getRoomCardText(String type) {
    return text(HomePage.roomCard(type));
  }
}
