package com.farrelad.taskmanager.controllers;

import com.farrelad.taskmanager.helper.SceneHelper;
import com.farrelad.taskmanager.models.Project;
import com.farrelad.taskmanager.storage.AppData;
import java.io.IOException;
import java.util.Map;
import java.util.Objects;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class DashboardController {
    private static Stage mainStage;

    private static final int MAX_COLUMNS = 3;

    @FXML private GridPane projectsGrid;

    @FXML
    private void initialize() {
        updateProjectsList();
    }

    public static void setMainStage(Stage stage) {
        mainStage = stage;
    }

    @FXML
    private void handleNewProject() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("New Project");
        dialog.setHeaderText("Create a new project");
        dialog.setContentText("Project name:");

        dialog.showAndWait()
                .ifPresent(
                        name -> {
                            if (AppData.createNewProject(name)) {
                                updateProjectsList();
                            } else {
                                showErrorAlert(
                                        "Cannot Create Project",
                                        "Project name cannot be empty or duplicate.");
                            }
                        });
    }

    public void updateProjectsList() {
        projectsGrid.getChildren().clear();

        Map<String, Project> projects = AppData.getProjectsData();
        if (projects.isEmpty()) {
            Label emptyLabel =
                    new Label(
                            "No projects yet. Click '+ New Project' to create your first project.");
            emptyLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #7F8C8D;");
            projectsGrid.add(emptyLabel, 0, 0);
            return;
        }

        int row = 0;
        int col = 0;

        for (Map.Entry<String, Project> entry : projects.entrySet()) {
            String projectName = entry.getKey();
            VBox layout = createProjectCard(projectName, entry.getValue());
            projectsGrid.add(layout, col, row);

            col++;
            if (col == MAX_COLUMNS) {
                col = 0;
                row++;
            }
        }
    }

    private VBox createProjectCard(String projectName, Project project) {
        VBox layout = new VBox(10);
        Label label = new Label(projectName);
        Label taskCountLabel = new Label(project.getTasks().size() + " task(s)");

        layout.setStyle(
                """
            -fx-background-color: #FFFFFF;
            -fx-padding: 20px;
            -fx-alignment: CENTER;
            -fx-effect: dropshadow(gaussian, #888888, 5, 0.5, 2, 2);
            -fx-cursor: hand;
        """);

        label.setStyle("-fx-font-weight: bold; -fx-font-size: 18px;");
        taskCountLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #7F8C8D;");

        ContextMenu contextMenu = createProjectContextMenu(projectName);
        layout.setOnContextMenuRequested(
                e -> contextMenu.show(layout, e.getScreenX(), e.getScreenY()));

        layout.getChildren().addAll(label, taskCountLabel);
        layout.setOnMouseClicked(
                e -> {
                    if (e.getButton() == javafx.scene.input.MouseButton.PRIMARY) {
                        showTasks(projectName);
                    }
                });
        return layout;
    }

    private ContextMenu createProjectContextMenu(String projectName) {
        MenuItem renameItem = new MenuItem("Rename");
        renameItem.setOnAction(e -> handleRenameProject(projectName));

        MenuItem deleteItem = new MenuItem("Delete");
        deleteItem.setOnAction(e -> handleDeleteProject(projectName));

        return new ContextMenu(renameItem, deleteItem);
    }

    private void handleRenameProject(String oldName) {
        TextInputDialog dialog = new TextInputDialog(oldName);
        dialog.setTitle("Rename Project");
        dialog.setHeaderText("Rename project '" + oldName + "'");
        dialog.setContentText("New name:");

        dialog.showAndWait()
                .ifPresent(
                        newName -> {
                            if (AppData.updateProject(oldName, newName)) {
                                updateProjectsList();
                            } else {
                                showErrorAlert(
                                        "Cannot Rename Project",
                                        "Project name cannot be empty or duplicate.");
                            }
                        });
    }

    private void handleDeleteProject(String projectName) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete Project");
        confirm.setHeaderText("Delete '" + projectName + "'?");
        confirm.setContentText("This will permanently remove the project and all its tasks.");

        confirm.showAndWait()
                .filter(response -> response == ButtonType.OK)
                .ifPresent(
                        response -> {
                            AppData.deleteProject(projectName);
                            updateProjectsList();
                        });
    }

    public void showTasks(String projectName) {
        KanbanTaskController.setData(projectName);
        Parent root;
        try {
            root =
                    FXMLLoader.load(
                            Objects.requireNonNull(
                                    getClass().getResource("/views/KanbanTask.fxml")));
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load Kanban task view", e);
        }

        Map<String, Double> sceneDimension = SceneHelper.getSceneDimension(0.8);
        Scene scene = new Scene(root, sceneDimension.get("width"), sceneDimension.get("height"));
        mainStage.setScene(scene);
    }

    private void showErrorAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
