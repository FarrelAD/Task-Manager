package com.farrelad.taskmanager.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.testfx.api.FxAssert.verifyThat;
import static org.testfx.matcher.base.NodeMatchers.isVisible;
import static org.testfx.matcher.control.LabeledMatchers.hasText;

import com.farrelad.taskmanager.models.Task;
import com.farrelad.taskmanager.storage.AppData;
import java.time.LocalDate;
import javafx.scene.control.Button;
import org.junit.jupiter.api.Test;

class TaskManagerUiTest extends UiTestBase {

    @Test
    void emptyDashboardShowsEmptyStateAndDisabledHistory() {
        verifyThat("#summaryRateLabel", hasText("0%"));
        verifyThat("#summaryTitleLabel", hasText("0 active tasks remaining"));
        verifyThat(".empty-state-label", isVisible());

        Button backBtn = lookup(".nav-history-btn").nth(0).queryButton();
        Button forwardBtn = lookup(".nav-history-btn").nth(1).queryButton();
        assertTrue(backBtn.isDisabled());
        assertTrue(forwardBtn.isDisabled());

        captureScreenshot("01-empty-dashboard.png");
    }

    @Test
    void blankAndDuplicateProjectShowsValidationErrorModal() {
        clickOn("#searchField");
        clickOn("#newProjectButton");
        waitForNode("Save");
        clickOn("Save");

        waitForNode(".modal-title-error");
        verifyThat(".modal-title-error", hasText("Cannot Create Project"));
        captureScreenshot("02-project-validation-error.png");
        clickOn("OK");

        clickOn("#newProjectButton");
        waitForNode("Save");
        clickOn(".text-field").write("Alpha");
        clickOn("Save");
        waitForNode("Alpha");
        verifyThat("Alpha", isVisible());

        clickOn("#newProjectButton");
        waitForNode("Save");
        clickOn(".text-field").write("Alpha");
        clickOn("Save");
        waitForNode(".modal-title-error");
        verifyThat(".modal-title-error", hasText("Cannot Create Project"));
        clickOn("OK");
    }

    @Test
    void projectCreationAndLiveSearchFiltersCards() {
        clickOn("#newProjectButton");
        waitForNode("Save");
        clickOn(".text-field").write("Backend API");
        clickOn("Save");
        waitForNode("Backend API");

        clickOn("#newProjectButton");
        waitForNode("Save");
        clickOn(".text-field").write("Mobile App");
        clickOn("Save");
        waitForNode("Mobile App");

        clickOn("#searchField");
        write("Backend");
        verifyThat("Backend API", isVisible());
        assertTrue(lookup("Mobile App").tryQuery().isEmpty());

        captureScreenshot("03-dashboard-projects-search.png");
    }

    @Test
    void kanbanBlankTaskValidationAndQuickMoveTransitions() {
        clickOn("#newProjectButton");
        waitForNode("Save");
        clickOn(".text-field").write("Sprint Board");
        clickOn("Save");

        waitForNode("Sprint Board");
        clickOn("Sprint Board");
        verifyThat("#breadcrumbProjectLabel", hasText("Sprint Board"));

        clickOn("#newTaskButton");
        waitForNode("Save");
        clickOn("Save");
        waitForNode(".modal-title-error");
        verifyThat(".modal-title-error", hasText("Invalid Task"));
        clickOn("OK");

        clickOn("#newTaskButton");
        waitForNode("Save");
        clickOn(".text-field").write("Build UI Tests");
        clickOn("Save");

        verifyThat("#todoCountLabel", hasText("1"));
        verifyThat("#inProgressCountLabel", hasText("0"));
        verifyThat("#doneCountLabel", hasText("0"));

        clickOn(".task-move-btn");
        verifyThat("#todoCountLabel", hasText("0"));
        verifyThat("#inProgressCountLabel", hasText("1"));

        clickOn(lookup(".task-move-btn").nth(1).queryButton());
        verifyThat("#inProgressCountLabel", hasText("0"));
        verifyThat("#doneCountLabel", hasText("1"));

        captureScreenshot("04-kanban-quick-move.png");
    }

    @Test
    void allTasksFilterCrossLinkAndBackNavigation() {
        AppData.createNewProject("Core");
        AppData.createNewTask("Core", new Task("Write Docs", "README", "Done"));
        AppData.createNewTask("Core", new Task("Fix Lint", "Checkstyle", "To Do"));

        clickOn("#allTasksButton");
        verifyThat("Write Docs", isVisible());
        verifyThat("Fix Lint", isVisible());

        clickOn("#filterDoneBtn");
        verifyThat("Write Docs", isVisible());
        assertTrue(lookup("Fix Lint").tryQuery().isEmpty());

        captureScreenshot("05-all-tasks-filtered.png");

        clickOn(".project-link-badge");
        verifyThat("#breadcrumbProjectLabel", hasText("Core"));

        clickOn("#backButton");
        verifyThat("#filterAllBtn", isVisible());
    }

    @Test
    void calendarDisplaysScheduledTaskOnSelectedDate() {
        String today = LocalDate.now().toString();
        AppData.createNewProject("Schedule");
        AppData.createNewTask(
                "Schedule", new Task("Release Review", "Final check", "To Do", today));

        clickOn("#calendarButton");
        verifyThat("Release Review", isVisible());

        assertEquals(1, lookup(".cal-task-chip").queryAll().size());
        captureScreenshot("06-calendar-scheduled-task.png");
    }
}
