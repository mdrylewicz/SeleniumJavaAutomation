package io.github.mdrylewicz.shadymeadows.methods;

import io.github.mdrylewicz.shadymeadows.methods.RoomApi.Room;
import java.util.List;

public final class TestData {
  private TestData() {}

  /** A room that doesn't exist on the real site, used with HomeMethods.mockRooms(). */
  public static final Room MOCK_ROOM =
      new Room(
          9001,
          "901",
          "Penthouse",
          true,
          999,
          List.of("WiFi", "Views"),
          "Mocked room served by WebDriver BiDi network interception.",
          "/images/room1.jpg");
}
