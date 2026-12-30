package com.farrelad.taskmanager.controllers;

import com.farrelad.taskmanager.helper.ModalHelper;
import com.farrelad.taskmanager.models.Task;
import com.farrelad.taskmanager.storage.AppData;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class KanbanTaskController {
    private static final String STATUS_IN_PROGRESS = "In Progress";
    private static final String STATUS_DONE = "Done";

    private static String projectName;

    @FXML private Label projectTitleLabel;

    @FXML private VBox todoColumn;

    @FXML private VBox inProgressColumn;

    @FXML private VBox doneColumn;

    @FXML private Label todoCountLabel;

    @FXML private Label inProgressCountLabel;

    @FXML private Label doneCountLabel;

    @FXML
    private void initialize() {
        if (projectTitleLabel != null && projectName != null) {
            projectTitleLabel.setText(projectName);
        }
        updateTasksList();
    }

    public static void setData(String project) {
        projectName = project;
    }

    @FXML
    private void handleNewTask() {
        if (projectName == null) {
            return;
        }
        Stage owner = getOwnerStage();
        ModalHelper.showTaskDialog(owner, "New Task", null)
                .ifPresent(
                        result -> {
                            String title = result.name();
                            if (title == null || title.isBlank()) {
                                showErrorAlert("Invalid Task", "Task title cannot be empty.");
                                return;
                            }
                            String desc =
                                    result.description() == null ? "" : result.description().trim();
                            Task newTask = new Task(title.trim(), desc, result.status());
                            AppData.createNewTask(projectName, newTask);
                            updateTasksList();
                        });
    }

    private void handleEditTask(Task task) {
        Stage owner = getOwnerStage();
        ModalHelper.showTaskDialog(owner, "Edit Task", task)
                .ifPresent(
                        result -> {
                            if (result.deleted()) {
                                AppData.deleteTask(projectName, task);
                                updateTasksList();
                                return;
                            }
                            String title = result.name();
                            if (title == null || title.isBlank()) {
                                showErrorAlert("Invalid Task", "Task title cannot be empty.");
                                return;
                            }
                            AppData.updateTask(
                                    projectName,
                                    task,
                                    title,
                                    result.description(),
                                    result.status());
                            updateTasksList();
                        });
    }

    private void updateTasksList() {
        clearColumnTasks(todoColumn);
        clearColumnTasks(inProgressColumn);
        clearColumnTasks(doneColumn);

        int todoCount = 0;
        int inProgressCount = 0;
        int doneCount = 0;

        for (Task task : AppData.getTasksData(projectName)) {
            Button taskButton = new Button(task.getName());
            taskButton.setPrefWidth(232);
            taskButton.setMaxWidth(Double.MAX_VALUE);
            taskButton.getStyleClass().add("task-card");
            taskButton.setOnAction(e -> handleEditTask(task));

            switch (task.getStatus()) {
                case STATUS_IN_PROGRESS -> {
                    inProgressColumn.getChildren().add(taskButton);
                    inProgressCount++;
                }
                case STATUS_DONE -> {
                    doneColumn.getChildren().add(taskButton);
                    doneCount++;
                }
                default -> {
                    todoColumn.getChildren().add(taskButton);
                    todoCount++;
                }
            }
        }

        todoCountLabel.setText(String.valueOf(todoCount));
        inProgressCountLabel.setText(String.valueOf(inProgressCount));
        doneCountLabel.setText(String.valueOf(doneCount));
    }

    private void clearColumnTasks(VBox column) {
        if (column.getChildren().size() > 1) {
            column.getChildren().subList(1, column.getChildren().size()).clear();
        }
    }

    private Stage getOwnerStage() {
        if (projectTitleLabel != null
                && projectTitleLabel.getScene() != null
                && projectTitleLabel.getScene().getWindow() instanceof Stage stage) {
            return stage;
        }
        return null;
    }

    private void showErrorAlert(String title, String message) {
        ModalHelper.showError(getOwnerStage(), title, message);
    }
}
