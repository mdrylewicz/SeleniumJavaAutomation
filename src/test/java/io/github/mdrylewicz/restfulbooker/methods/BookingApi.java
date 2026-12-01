package io.github.mdrylewicz.restfulbooker.methods;

import static io.restassured.RestAssured.given;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import java.util.List;
import java.util.Map;

/**
 * Client for https://restful-booker.herokuapp.com (API docs: /apidoc).
 *
 * <p>Methods return the raw REST Assured Response so tests can assert on status codes as well as
 * bodies.
 */
public class BookingApi {
  public record BookingDates(String checkin, String checkout) {}

  public record Booking(
      String firstname,
      String lastname,
      Double totalprice,
      Boolean depositpaid,
      BookingDates bookingdates,
      String additionalneeds) {}

  public record BookingId(int bookingid) {}

  private static final Gson GSON = new Gson();

  private final RequestSpecification spec;

  public BookingApi(RequestSpecification spec) {
    this.spec = spec;
  }

  @Step("GET /ping")
  public Response ping() {
    return given().spec(spec).get("/ping");
  }

  @Step("GET /booking {filter}")
  public Response getBookingIds(Map<String, String> filter) {
    return given().spec(spec).queryParams(filter).get("/booking");
  }

  public Response getBookingIds() {
    return getBookingIds(Map.of());
  }

  @Step("GET /booking/{id}")
  public Response getBooking(int id) {
    return given().spec(spec).get("/booking/{id}", id);
  }

  public static List<BookingId> bookingIds(Response response) {
    return GSON.fromJson(response.asString(), new TypeToken<List<BookingId>>() {}.getType());
  }

  public static Booking booking(Response response) {
    return GSON.fromJson(response.asString(), Booking.class);
  }
}
