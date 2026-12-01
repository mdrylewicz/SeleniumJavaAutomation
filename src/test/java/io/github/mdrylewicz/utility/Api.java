package io.github.mdrylewicz.utility;

import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.specification.RequestSpecification;
import java.util.Map;

/** REST Assured setup shared by the API clients. */
public final class Api {
  private Api() {}

  /**
   * A request spec for one API: base URL, default headers, and the Allure filter, which attaches
   * every request and response to the report.
   */
  public static RequestSpecification spec(String baseUrl, Map<String, String> headers) {
    return new RequestSpecBuilder()
        .setBaseUri(baseUrl)
        .addHeaders(headers)
        .addFilter(new AllureRestAssured())
        .build();
  }

  public static RequestSpecification spec(String baseUrl) {
    return spec(baseUrl, Map.of());
  }
}
