package io.github.mdrylewicz.restfulbooker;

import io.github.mdrylewicz.restfulbooker.methods.BookingApi;
import io.github.mdrylewicz.utility.Api;
import io.github.mdrylewicz.utility.AppConfig;
import io.qameta.allure.Epic;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;

/**
 * Base class of the Restful Booker tests. A pure REST API, tested with REST Assured: no browser is
 * started, and the tests run once (tag "api" is excluded from the Firefox and Edge runs in
 * pom.xml).
 */
@Epic("Restful Booker API")
@Tag("restfulbooker")
@Tag("api")
public abstract class RestfulBookerTest {
  public static final String BASE_URL =
      AppConfig.baseUrl("restfulbooker", "https://restful-booker.herokuapp.com");

  protected BookingApi bookingApi;

  @BeforeEach
  void createApiClient() {
    bookingApi = new BookingApi(Api.spec(BASE_URL, Map.of("Accept", "application/json")));
  }
}
