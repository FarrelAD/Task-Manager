package com.farrelad.taskmanager.controllers;

import com.farrelad.taskmanager.helper.ModalHelper;
import com.farrelad.taskmanager.helper.WindowHelper;
import com.farrelad.taskmanager.models.Project;
import com.farrelad.taskmanager.storage.AppData;
import java.io.IOException;
import java.util.Map;
import java.util.Objects;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class DashboardController {
    private static Stage mainStage;

    private static final int MAX_COLUMNS = 3;
    private static final double PROGRESS_BAR_WIDTH = 180.0;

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
        ModalHelper.showTextInput(mainStage, "New Project", "Project name", "")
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
            emptyLabel.getStyleClass().add("empty-state-label");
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
        layout.setPrefWidth(240);
        layout.setAlignment(Pos.CENTER_LEFT);
        layout.getStyleClass().add("project-card");

        int totalTasks = project.getTasks().size();
        long doneTasks =
                project.getTasks().stream().filter(task -> "Done".equals(task.getStatus())).count();

        Label label = new Label(projectName);
        label.getStyleClass().add("card-title");

        String metaText =
                totalTasks == 0 ? "0 tasks" : doneTasks + " / " + totalTasks + " tasks done";
        Label taskCountLabel = new Label(metaText);
        taskCountLabel.getStyleClass().add("card-meta");

        Pane progressTrack = new Pane();
        progressTrack.setPrefWidth(PROGRESS_BAR_WIDTH);
        progressTrack.setMaxWidth(PROGRESS_BAR_WIDTH);
        progressTrack.getStyleClass().add("progress-track");

        Region progressFill = new Region();
        double fillWidth = totalTasks == 0 ? 0.0 : (PROGRESS_BAR_WIDTH * doneTasks / totalTasks);
        progressFill.setPrefWidth(fillWidth);
        progressFill.getStyleClass().add("progress-fill");
        progressTrack.getChildren().add(progressFill);

        ContextMenu contextMenu = createProjectContextMenu(projectName);
        layout.setOnContextMenuRequested(
                e -> contextMenu.show(layout, e.getScreenX(), e.getScreenY()));

        layout.getChildren().addAll(label, taskCountLabel, progressTrack);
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
        ModalHelper.showTextInput(mainStage, "Rename Project", "New project name", oldName)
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
        boolean confirmed =
                ModalHelper.showConfirm(
                        mainStage,
                        "Delete Project",
                        "Delete '"
                                + projectName
                                + "'? This will permanently remove the project and all its tasks.",
                        "Delete");
        if (confirmed) {
            AppData.deleteProject(projectName);
            updateProjectsList();
        }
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

        WindowHelper.setShellContent(mainStage, root);
    }

    private void showErrorAlert(String title, String message) {
        ModalHelper.showError(mainStage, title, message);
    }
}
