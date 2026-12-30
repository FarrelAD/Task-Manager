package com.farrelad.taskmanager.controllers;

import com.farrelad.taskmanager.helper.SceneHelper;
import com.farrelad.taskmanager.models.Task;
import com.farrelad.taskmanager.storage.AppData;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class KanbanTaskController {
    private static final String STATUS_TODO = "To Do";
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
        Dialog<ButtonType> dialog = new Dialog<>();
        SceneHelper.styleDialog(dialog);
        dialog.setTitle("New Task");
        dialog.setHeaderText("Add a task to '" + projectName + "'");

        TextField nameField = new TextField();
        nameField.setPromptText("Task title");
        TextArea descriptionField = new TextArea();
        descriptionField.setPromptText("Task description (optional)");
        descriptionField.setPrefRowCount(3);
        ComboBox<String> statusBox = new ComboBox<>();
        statusBox.getItems().addAll(STATUS_TODO, STATUS_IN_PROGRESS, STATUS_DONE);
        statusBox.setValue(STATUS_TODO);

        VBox content =
                new VBox(
                        10,
                        new Label("Title:"),
                        nameField,
                        new Label("Description:"),
                        descriptionField,
                        new Label("Status:"),
                        statusBox);
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.showAndWait()
                .filter(response -> response == ButtonType.OK)
                .ifPresent(
                        response -> {
                            String title = nameField.getText();
                            if (title == null || title.isBlank()) {
                                showErrorAlert("Invalid Task", "Task title cannot be empty.");
                                return;
                            }
                            Task newTask =
                                    new Task(
                                            title.trim(),
                                            descriptionField.getText().trim(),
                                            statusBox.getValue());
                            AppData.createNewTask(projectName, newTask);
                            updateTasksList();
                        });
    }

    private void handleEditTask(Task task) {
        Dialog<ButtonType> dialog = new Dialog<>();
        SceneHelper.styleDialog(dialog);
        dialog.setTitle("Edit Task");
        dialog.setHeaderText("Update or delete task");

        TextField nameField = new TextField(task.getName());
        TextArea descriptionField = new TextArea(task.getDescription());
        descriptionField.setPrefRowCount(3);
        ComboBox<String> statusBox = new ComboBox<>();
        statusBox.getItems().addAll(STATUS_TODO, STATUS_IN_PROGRESS, STATUS_DONE);
        statusBox.setValue(task.getStatus());

        VBox content =
                new VBox(
                        10,
                        new Label("Title:"),
                        nameField,
                        new Label("Description:"),
                        descriptionField,
                        new Label("Status:"),
                        statusBox);
        dialog.getDialogPane().setContent(content);

        ButtonType deleteType = new ButtonType("Delete", ButtonBar.ButtonData.LEFT);
        dialog.getDialogPane()
                .getButtonTypes()
                .addAll(deleteType, ButtonType.OK, ButtonType.CANCEL);

        dialog.showAndWait()
                .ifPresent(
                        response -> {
                            if (response == deleteType) {
                                AppData.deleteTask(projectName, task);
                                updateTasksList();
                            } else if (response == ButtonType.OK) {
                                String title = nameField.getText();
                                if (title == null || title.isBlank()) {
                                    showErrorAlert("Invalid Task", "Task title cannot be empty.");
                                    return;
                                }
                                AppData.updateTask(
                                        projectName,
                                        task,
                                        title,
                                        descriptionField.getText(),
                                        statusBox.getValue());
                                updateTasksList();
                            }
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

    private void showErrorAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        SceneHelper.styleDialog(alert);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
