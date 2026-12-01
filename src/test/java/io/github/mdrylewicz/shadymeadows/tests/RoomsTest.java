package io.github.mdrylewicz.shadymeadows.tests;

import static io.github.mdrylewicz.shadymeadows.methods.TestData.MOCK_ROOM;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.mdrylewicz.shadymeadows.ShadyMeadowsTest;
import io.github.mdrylewicz.shadymeadows.methods.RoomApi.Room;
import io.github.mdrylewicz.utility.AllureUtils;
import io.github.mdrylewicz.utility.Eventually;
import io.qameta.allure.Feature;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@DisplayName("Rooms")
@Feature("Rooms")
class RoomsTest extends ShadyMeadowsTest {

  /** The room's card is shown, with its price, every feature, and any extra text given. */
  private void assertCardShows(Room room, String... extraText) {
    Eventually.assertTrue(() -> home.isRoomCardShown(room.type()), room.type() + " card shown");
    String card = home.getRoomCardText(room.type());

    List<String> expected = new ArrayList<>(room.features());
    expected.add("£" + room.roomPrice());
    expected.addAll(List.of(extraText));
    for (String text : expected) {
      assertTrue(
          card.contains(text),
          () -> "%s card should contain \"%s\" but was:%n%s".formatted(room.type(), text, card));
    }
  }

  @Test
  @Tag("smoke")
  @Tag("api-to-ui")
  @DisplayName("every room from the API is shown on the home page")
  void everyRoomFromTheApiIsShownOnTheHomePage() {
    List<Room> rooms = roomApi.getRooms();
    AllureUtils.attachJson("Rooms from API", rooms);
    assertFalse(rooms.isEmpty(), "the API returned no rooms");

    home.open();

    Eventually.assertEquals(rooms.size(), home::getRoomCardCount);
    for (Room room : rooms) {
      assertCardShows(room);
    }
  }

  @Test
  @Tag("mocked")
  @DisplayName("shows the rooms the API serves (mocked response)")
  void showsTheRoomsTheApiServes() {
    home.mockRooms(List.of(MOCK_ROOM));
    home.open();

    Eventually.assertEquals(1, home::getRoomCardCount);
    assertCardShows(MOCK_ROOM, MOCK_ROOM.description());
  }

  @Test
  @Tag("mocked")
  @DisplayName("shows no room cards when the API returns none (mocked response)")
  void showsNoRoomCardsWhenTheApiReturnsNone() {
    home.mockRooms(List.of());
    home.open();

    Eventually.assertTrue(home::isRoomsSectionShown, "rooms section shown");
    Eventually.assertEquals(0, home::getRoomCardCount);
  }
}
