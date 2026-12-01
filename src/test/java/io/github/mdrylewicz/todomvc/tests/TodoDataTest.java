package io.github.mdrylewicz.todomvc.tests;

import static io.github.mdrylewicz.utility.Excel.splitList;

import io.github.mdrylewicz.todomvc.TodoMvcTest;
import io.github.mdrylewicz.todomvc.methods.TestData;
import io.github.mdrylewicz.todomvc.page.TodoPage.Filter;
import io.github.mdrylewicz.utility.AllureUtils;
import io.github.mdrylewicz.utility.Eventually;
import io.qameta.allure.Feature;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Data-driven tests: every row in src/test/resources/todomvc/todo-data.xlsx becomes one test. Add,
 * change or switch off rows (run = N) in Excel; no code change needed.
 */
@DisplayName("TodoMVC data-driven")
@Tag("data-driven")
class TodoDataTest extends TodoMvcTest {

  @Nested
  @DisplayName("Add todo (AddTodo sheet)")
  @Feature("Adding todos")
  class AddTodo {
    static Stream<Arguments> rows() {
      return TestData.rows("AddTodo");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("rows")
    void addTodo(Map<String, String> row) {
      AllureUtils.parameters(row);

      todo.add(row.get("input"));

      Eventually.assertEquals(List.of(splitList(row.get("expectedTitles"))), todo::getTitles);
      // An empty expectedCount means the counter is hidden (nothing was added).
      Eventually.assertEquals(row.get("expectedCount"), todo::getItemCountText);
    }
  }

  @Nested
  @DisplayName("Edit todo (EditTodo sheet)")
  @Feature("Editing and deleting")
  class EditTodo {
    static Stream<Arguments> rows() {
      return TestData.rows("EditTodo");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("rows")
    void editTodo(Map<String, String> row) {
      AllureUtils.parameters(row);

      todo.add(row.get("original"));
      todo.edit(row.get("original"), row.get("newText"), row.get("key"));

      String expected = row.get("expectedTitle");
      Eventually.assertEquals(expected.isEmpty() ? List.of() : List.of(expected), todo::getTitles);
    }
  }

  @Nested
  @DisplayName("Filter todos (Filters sheet)")
  @Feature("Filtering")
  class FilterTodos {
    static Stream<Arguments> rows() {
      return TestData.rows("Filters");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("rows")
    void filterTodos(Map<String, String> row) {
      AllureUtils.parameters(row);
      Filter filter = Filter.fromLabel(row.get("filter"));

      todo.add(splitList(row.get("todos")));
      todo.complete(splitList(row.get("completed")));
      todo.filter(filter);

      String fragment = filter == Filter.ALL ? "" : filter.label.toLowerCase();
      assertUrlEndsWith("#/" + fragment);
      Eventually.assertEquals(List.of(splitList(row.get("expectedVisible"))), todo::getTitles);
      Eventually.assertEquals(row.get("expectedCount"), todo::getItemCountText);
    }
  }
}
