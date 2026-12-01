package io.github.mdrylewicz.restfulbooker.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.github.mdrylewicz.restfulbooker.RestfulBookerTest;
import io.github.mdrylewicz.restfulbooker.methods.BookingApi;
import io.github.mdrylewicz.restfulbooker.methods.BookingApi.Booking;
import io.github.mdrylewicz.restfulbooker.methods.BookingApi.BookingId;
import io.github.mdrylewicz.utility.AllureUtils;
import io.qameta.allure.Feature;
import io.restassured.response.Response;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Read-only API tests against the public Restful Booker API. They don't create or change data, so
 * they're safe to run against a shared environment.
 */
@DisplayName("Booking API (read-only)")
@Feature("Bookings")
class BookingApiTest extends RestfulBookerTest {
  private static final Pattern ISO_DATE = Pattern.compile("\\d{4}-\\d{2}-\\d{2}");

  private int firstBookingId() {
    return BookingApi.bookingIds(bookingApi.getBookingIds()).get(0).bookingid();
  }

  @Test
  @Tag("smoke")
  @DisplayName("health check responds")
  void healthCheckResponds() {
    assertEquals(201, bookingApi.ping().statusCode());
  }

  @Test
  @Tag("smoke")
  @DisplayName("lists booking ids")
  void listsBookingIds() {
    Response response = bookingApi.getBookingIds();
    assertEquals(200, response.statusCode());
    assertTrue(response.contentType().contains("application/json"));

    List<JsonElement> items = JsonParser.parseString(response.asString()).getAsJsonArray().asList();
    assertFalse(items.isEmpty());
    for (JsonElement item : items) {
      JsonObject object = item.getAsJsonObject();
      assertEquals(1, object.size(), () -> "unexpected fields in " + object);
      assertTrue(object.get("bookingid").getAsJsonPrimitive().isNumber());
    }
  }

  @Test
  @DisplayName("a booking has the documented shape")
  void aBookingHasTheDocumentedShape() {
    int id = firstBookingId();

    Response response = bookingApi.getBooking(id);
    assertEquals(200, response.statusCode());
    Booking booking = BookingApi.booking(response);
    AllureUtils.attachJson("Booking " + id, booking);

    assertNotNull(booking.firstname());
    assertNotNull(booking.lastname());
    assertNotNull(booking.totalprice());
    assertNotNull(booking.depositpaid());
    assertTrue(ISO_DATE.matcher(booking.bookingdates().checkin()).matches());
    assertTrue(ISO_DATE.matcher(booking.bookingdates().checkout()).matches());
  }

  @Test
  @DisplayName("filtering by name returns the matching booking")
  void filteringByNameReturnsTheMatchingBooking() {
    int id = firstBookingId();
    Booking booking = BookingApi.booking(bookingApi.getBooking(id));

    Response response =
        bookingApi.getBookingIds(
            Map.of("firstname", booking.firstname(), "lastname", booking.lastname()));
    assertEquals(200, response.statusCode());
    assertTrue(BookingApi.bookingIds(response).contains(new BookingId(id)));
  }

  @Test
  @DisplayName("an unknown booking returns 404")
  void anUnknownBookingReturns404() {
    assertEquals(404, bookingApi.getBooking(999_999_999).statusCode());
  }
}
