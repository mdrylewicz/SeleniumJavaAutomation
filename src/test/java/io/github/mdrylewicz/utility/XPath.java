package io.github.mdrylewicz.utility;

/** Helpers for building XPath locators from test data. */
public final class XPath {
  private XPath() {}

  /**
   * The text as an XPath string literal. XPath 1.0 has no escape character, so text with both quote
   * types is built with concat(), e.g. {@code concat('it', "'", 's "quoted"')}.
   */
  public static String literal(String text) {
    if (!text.contains("'")) {
      return "'" + text + "'";
    }
    if (!text.contains("\"")) {
      return "\"" + text + "\"";
    }
    return "concat('" + text.replace("'", "', \"'\", '") + "')";
  }

  /**
   * Matches an element whose whole text, with whitespace normalized, is exactly this, e.g. {@code
   * //div[%s]}.
   */
  public static String hasText(String text) {
    return "normalize-space()=" + literal(text.strip().replaceAll("\\s+", " "));
  }
}
