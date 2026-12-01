package io.github.mdrylewicz.utility;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.params.provider.Arguments;

/** Reads test data from .xlsx workbooks on the test classpath, one map per row. */
public final class Excel {
  private static final Pattern SKIP = Pattern.compile("(?i)n|no|false|0");

  private Excel() {}

  /**
   * Reads one sheet into a list of rows. The first row is the header; its cells become the keys.
   *
   * <ul>
   *   <li>Every value is returned as a string, as shown in Excel; empty cells are "".
   *   <li>Fully empty rows are skipped.
   *   <li>If the sheet has a {@code run} column, rows where it is N / No / false / 0 are skipped,
   *       so you can switch cases off without deleting them.
   * </ul>
   *
   * @param resource classpath path, e.g. "todomvc/todo-data.xlsx" (from src/test/resources)
   */
  public static List<Map<String, String>> readSheet(String resource, String sheetName) {
    try (InputStream in = Excel.class.getClassLoader().getResourceAsStream(resource)) {
      if (in == null) {
        throw new IllegalArgumentException("Excel file not found on the classpath: " + resource);
      }
      try (Workbook workbook = new XSSFWorkbook(in)) {
        Sheet sheet = workbook.getSheet(sheetName);
        if (sheet == null) {
          List<String> names = new ArrayList<>();
          workbook.sheetIterator().forEachRemaining(s -> names.add(s.getSheetName()));
          throw new IllegalArgumentException(
              "Sheet \"%s\" not found in %s. Sheets: %s"
                  .formatted(sheetName, resource, String.join(", ", names)));
        }
        return read(sheet);
      }
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  /**
   * One JUnit argument per row, named after its {@code testName} column, for
   * {@code @ParameterizedTest(name = "{0}") @MethodSource(...)}.
   */
  public static Stream<Arguments> rows(String resource, String sheetName) {
    return readSheet(resource, sheetName).stream()
        .map(row -> Arguments.of(Named.of(row.get("testName"), row)));
  }

  /** Splits a list cell like "milk; eggs; bread" into ["milk", "eggs", "bread"]. */
  public static String[] splitList(String cell) {
    return Arrays.stream(cell.split(";"))
        .map(String::trim)
        .filter(s -> !s.isEmpty())
        .toArray(String[]::new);
  }

  private static List<Map<String, String>> read(Sheet sheet) {
    DataFormatter formatter = new DataFormatter();
    Row headerRow = sheet.getRow(sheet.getFirstRowNum());
    if (headerRow == null) {
      return List.of();
    }
    List<String> header = new ArrayList<>();
    for (int c = 0; c < headerRow.getLastCellNum(); c++) {
      header.add(formatter.formatCellValue(headerRow.getCell(c)).trim());
    }

    List<Map<String, String>> rows = new ArrayList<>();
    for (int r = sheet.getFirstRowNum() + 1; r <= sheet.getLastRowNum(); r++) {
      Row row = sheet.getRow(r);
      if (row == null) {
        continue;
      }
      Map<String, String> values = new LinkedHashMap<>();
      boolean empty = true;
      for (int c = 0; c < header.size(); c++) {
        if (header.get(c).isEmpty()) {
          continue;
        }
        Cell cell = row.getCell(c);
        String value = cell == null ? "" : formatter.formatCellValue(cell);
        empty &= value.isEmpty();
        values.put(header.get(c), value);
      }
      if (empty) {
        continue;
      }
      String run = values.get("run");
      if (run != null && SKIP.matcher(run.trim()).matches()) {
        continue;
      }
      rows.add(values);
    }
    return rows;
  }
}
