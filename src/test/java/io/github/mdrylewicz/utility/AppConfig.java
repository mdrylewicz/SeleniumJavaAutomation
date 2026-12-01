package io.github.mdrylewicz.utility;

/** Per-app settings that can be changed without touching code. */
public final class AppConfig {
  private AppConfig() {}

  /**
   * BASE_URL_&lt;APP&gt; overrides an app's URL, e.g.
   * BASE_URL_SAUCEDEMO=https://staging.example.com
   */
  public static String baseUrl(String app, String defaultUrl) {
    String override = System.getenv("BASE_URL_" + app.toUpperCase());
    return override == null || override.isBlank() ? defaultUrl : override;
  }
}
