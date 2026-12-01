package io.github.mdrylewicz.todomvc.tests;

import static io.github.mdrylewicz.todomvc.methods.TestData.TODOS;
import static io.github.mdrylewicz.todomvc.methods.TestData.todo;

import io.github.mdrylewicz.todomvc.TodoMvcTest;
import io.github.mdrylewicz.todomvc.page.TodoPage.Filter;
import io.github.mdrylewicz.utility.Eventually;
import io.qameta.allure.Feature;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@DisplayName("TodoMVC")
class TodoTest extends TodoMvcTest {
  private String[] allTodos() {
    return TODOS.toArray(String[]::new);
  }

  @Nested
  @DisplayName("Adding todos")
  @Feature("Adding todos")
  class AddingTodos {
    @Test
    @Tag("smoke")
    @DisplayName("adds a single todo")
    void addsASingleTodo() {
      todo.add(todo(0));
      Eventually.assertEquals(List.of(todo(0)), todo::getTitles);
      Eventually.assertEquals("", todo::getNewTodoText);
    }

    @Test
    @DisplayName("adds several todos in order")
    void addsSeveralTodosInOrder() {
      todo.add(allTodos());
      Eventually.assertEquals(TODOS, todo::getTitles);
    }
  }

  @Nested
  @DisplayName("Completing todos")
  @Feature("Completing todos")
  class CompletingTodos {
    @BeforeEach
    void addTodos() {
      todo.add(allTodos());
    }

    @Test
    @Tag("smoke")
    @DisplayName("marks a todo as completed")
    void marksATodoAsCompleted() {
      todo.complete(todo(0));
      Eventually.assertTrue(() -> todo.isCompleted(todo(0)), "first todo completed");
      Eventually.assertFalse(() -> todo.isCompleted(todo(1)), "second todo not completed");
    }

    @Test
    @DisplayName("un-marks a completed todo")
    void unmarksACompletedTodo() {
      todo.complete(todo(0));
      todo.uncomplete(todo(0));
      Eventually.assertFalse(() -> todo.isCompleted(todo(0)), "first todo not completed");
    }

    @Test
    @DisplayName("\"Mark all as complete\" completes every todo")
    void markAllAsCompleteCompletesEveryTodo() {
      todo.completeAll();
      Eventually.assertEquals(TODOS.size(), todo::getItemCount);
      Eventually.assertTrue(todo::areAllCompleted, "every todo completed");
    }

    @Test
    @DisplayName("item counter shows how many are left")
    void itemCounterShowsHowManyAreLeft() {
      Eventually.assertEquals("3 items left", todo::getItemCountText);
      todo.complete(todo(0), todo(1));
      Eventually.assertEquals("1 item left", todo::getItemCountText);
    }

    @Test
    @DisplayName("\"Clear completed\" removes completed todos")
    void clearCompletedRemovesCompletedTodos() {
      todo.complete(todo(1));
      todo.clearCompleted();
      Eventually.assertEquals(List.of(todo(0), todo(2)), todo::getTitles);
      Eventually.assertFalse(todo::isClearCompletedShown, "no Clear completed button");
    }
  }

  @Nested
  @DisplayName("Editing and deleting")
  @Feature("Editing and deleting")
  class EditingAndDeleting {
    @Test
    @DisplayName("deletes a todo")
    void deletesATodo() {
      todo.add(allTodos());
      todo.delete(todo(0));
      Eventually.assertEquals(List.of(todo(1), todo(2)), todo::getTitles);
    }
  }

  @Nested
  @DisplayName("Filtering")
  @Feature("Filtering")
  class Filtering {
    @Test
    @DisplayName("browser Back returns to the previous filter")
    void browserBackReturnsToThePreviousFilter() {
      todo.add(allTodos());
      todo.complete(todo(1));
      todo.filter(Filter.ACTIVE);
      todo.filter(Filter.COMPLETED);
      todo.goBack();
      Eventually.assertEquals(List.of(todo(0), todo(2)), todo::getTitles);
    }
  }

  @Nested
  @DisplayName("Persistence")
  @Feature("Persistence")
  class Persistence {
    @Test
    @DisplayName("todos and their state survive a reload")
    void todosAndTheirStateSurviveAReload() {
      todo.add(todo(0), todo(1));
      todo.complete(todo(0));
      todo.reload();
      Eventually.assertEquals(List.of(todo(0), todo(1)), todo::getTitles);
      Eventually.assertTrue(() -> todo.isChecked(todo(0)), "first todo checked");
    }
  }
}
