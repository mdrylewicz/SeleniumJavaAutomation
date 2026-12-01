package io.github.mdrylewicz.shadymeadows.methods;

import static io.restassured.RestAssured.given;

import com.google.gson.Gson;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import java.util.List;

/** Public, read-only room endpoint of the Restful Booker Platform. */
public class RoomApi {
  public record Room(
      int roomid,
      String roomName,
      String type,
      boolean accessible,
      int roomPrice,
      List<String> features,
      String description,
      String image) {}

  /** The JSON body: {"rooms": [...]} */
  public record RoomList(List<Room> rooms) {}

  static final Gson GSON = new Gson();

  private final RequestSpecification spec;

  public RoomApi(RequestSpecification spec) {
    this.spec = spec;
  }

  @Step("GET /api/room")
  public List<Room> getRooms() {
    Response response = given().spec(spec).get("/api/room");
    if (response.statusCode() != 200) {
      throw new AssertionError(
          "GET /api/room failed: " + response.statusCode() + " " + response.asString());
    }
    return GSON.fromJson(response.asString(), RoomList.class).rooms();
  }
}
