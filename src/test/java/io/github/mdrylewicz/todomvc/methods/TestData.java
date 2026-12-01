package io.github.mdrylewicz.todomvc.methods;

import io.github.mdrylewicz.utility.Excel;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

/**
 * Static inputs for the TodoMVC tests. They live in src/test/resources/todomvc/todo-data.xlsx, one
 * sheet per scenario.
 */
public final class TestData {
  private TestData() {}

  public static final String DATA_FILE = "todomvc/todo-data.xlsx";

  /** Default todo list (sheet "Todos", column "title"). */
  public static final List<String> TODOS =
      Excel.readSheet(DATA_FILE, "Todos").stream().map(row -> row.get("title")).toList();

  public static String todo(int index) {
    return TODOS.get(index);
  }

  /** One test argument per row of the sheet, named after its testName column. */
  public static Stream<Arguments> rows(String sheet) {
    return Excel.rows(DATA_FILE, sheet);
  }
}
