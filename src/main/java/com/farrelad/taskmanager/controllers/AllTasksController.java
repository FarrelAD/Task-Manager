package com.farrelad.taskmanager.controllers;

import com.farrelad.taskmanager.helper.ModalHelper;
import com.farrelad.taskmanager.helper.NavigationHelper;
import com.farrelad.taskmanager.models.Project;
import com.farrelad.taskmanager.models.Task;
import com.farrelad.taskmanager.storage.AppData;
import java.util.Locale;
import java.util.Map;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class AllTasksController {
    private static final String FILTER_ALL = "All";
    private static final String STATUS_TODO = "To Do";
    private static final String STATUS_IN_PROGRESS = "In Progress";
    private static final String STATUS_DONE = "Done";

    @FXML private TextField searchField;
    @FXML private Button filterAllBtn;
    @FXML private Button filterTodoBtn;
    @FXML private Button filterProgressBtn;
    @FXML private Button filterDoneBtn;
    @FXML private VBox tasksListBox;

    private String activeFilter = FILTER_ALL;

    @FXML
    private void initialize() {
        searchField.textProperty().addListener((obs, oldVal, newVal) -> refreshList());
        filterAllBtn.setOnAction(e -> setFilter(FILTER_ALL));
        filterTodoBtn.setOnAction(e -> setFilter(STATUS_TODO));
        filterProgressBtn.setOnAction(e -> setFilter(STATUS_IN_PROGRESS));
        filterDoneBtn.setOnAction(e -> setFilter(STATUS_DONE));
        refreshList();
    }

    private void setFilter(String filter) {
        activeFilter = filter;
        updateFilterStyles();
        refreshList();
    }

    private void updateFilterStyles() {
        setPillActive(filterAllBtn, FILTER_ALL.equals(activeFilter));
        setPillActive(filterTodoBtn, STATUS_TODO.equals(activeFilter));
        setPillActive(filterProgressBtn, STATUS_IN_PROGRESS.equals(activeFilter));
        setPillActive(filterDoneBtn, STATUS_DONE.equals(activeFilter));
    }

    private void setPillActive(Button btn, boolean active) {
        btn.getStyleClass().removeAll("filter-pill", "filter-pill-active");
        btn.getStyleClass().add(active ? "filter-pill-active" : "filter-pill");
    }

    private void refreshList() {
        tasksListBox.getChildren().clear();
        String query =
                searchField.getText() == null
                        ? ""
                        : searchField.getText().trim().toLowerCase(Locale.ROOT);

        int count = 0;
        for (Map.Entry<String, Project> entry : AppData.getProjectsData().entrySet()) {
            String projectName = entry.getKey();
            for (Task task : entry.getValue().getTasks()) {
                if (!FILTER_ALL.equals(activeFilter) && !activeFilter.equals(task.getStatus())) {
                    continue;
                }
                if (!query.isEmpty()
                        && !task.getName().toLowerCase(Locale.ROOT).contains(query)
                        && !projectName.toLowerCase(Locale.ROOT).contains(query)) {
                    continue;
                }
                tasksListBox.getChildren().add(createTaskRow(projectName, task));
                count++;
            }
        }

        if (count == 0) {
            Label empty = new Label("No matching tasks found.");
            empty.getStyleClass().add("empty-state-label");
            tasksListBox.getChildren().add(empty);
        }
    }

    private HBox createTaskRow(String projectName, Task task) {
        Label titleLabel = new Label(task.getName());
        titleLabel.getStyleClass().add("task-card-title");

        Label projectBadge = new Label(projectName);
        projectBadge.getStyleClass().add("project-link-badge");
        projectBadge.setOnMouseClicked(
                e -> {
                    e.consume();
                    NavigationHelper.navigateToKanban(projectName);
                });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox row = new HBox(12, titleLabel, projectBadge, spacer);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("task-row-card");

        if (task.getDueDate() != null && !task.getDueDate().isBlank()) {
            Label dateLabel = new Label(task.getDueDate());
            dateLabel.getStyleClass().add("card-meta");
            row.getChildren().add(dateLabel);
        }

        Label statusBadge = new Label(task.getStatus());
        statusBadge
                .getStyleClass()
                .add(
                        STATUS_DONE.equals(task.getStatus())
                                ? "status-badge-dark"
                                : "status-badge-light");
        row.getChildren().add(statusBadge);

        row.setOnMouseClicked(e -> openEditModal(projectName, task));
        return row;
    }

    private void openEditModal(String projectName, Task task) {
        Stage owner =
                tasksListBox.getScene() != null
                                && tasksListBox.getScene().getWindow() instanceof Stage s
                        ? s
                        : null;
        ModalHelper.showTaskDialog(owner, "Edit Task", task)
                .ifPresent(
                        result -> {
                            if (result.deleted()) {
                                AppData.deleteTask(projectName, task);
                                refreshList();
                                return;
                            }
                            if (result.name() == null || result.name().isBlank()) {
                                ModalHelper.showError(
                                        owner, "Invalid Task", "Task title cannot be empty.");
                                return;
                            }
                            AppData.updateTask(
                                    projectName,
                                    task,
                                    result.name(),
                                    result.description(),
                                    result.status(),
                                    result.dueDate());
                            refreshList();
                        });
    }
}
