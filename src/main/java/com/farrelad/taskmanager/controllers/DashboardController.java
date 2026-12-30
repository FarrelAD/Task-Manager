package com.farrelad.taskmanager.controllers;

import com.farrelad.taskmanager.helper.ModalHelper;
import com.farrelad.taskmanager.helper.NavigationHelper;
import com.farrelad.taskmanager.models.Project;
import com.farrelad.taskmanager.models.Task;
import com.farrelad.taskmanager.storage.AppData;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class DashboardController {
    private static Stage mainStage;

    private static final int MAX_COLUMNS = 2;
    private static final double PROGRESS_BAR_WIDTH = 180.0;
    private static final double MINI_BAR_WIDTH = 210.0;

    @FXML private GridPane projectsGrid;
    @FXML private TextField searchField;
    @FXML private Label summaryTitleLabel;
    @FXML private Label summarySubLabel;
    @FXML private Label summaryRateLabel;
    @FXML private Label miniCalHeaderLabel;
    @FXML private GridPane miniCalendarGrid;
    @FXML private VBox breakdownBox;

    @FXML
    private void initialize() {
        if (searchField != null) {
            searchField.textProperty().addListener((obs, oldVal, newVal) -> updateProjectsList());
        }
        refreshAll();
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
                                refreshAll();
                            } else {
                                showErrorAlert(
                                        "Cannot Create Project",
                                        "Project name cannot be empty or duplicate.");
                            }
                        });
    }

    private void refreshAll() {
        updateProjectsList();
        updateSummaryAndBreakdown();
        updateMiniCalendar();
    }

    public void updateProjectsList() {
        projectsGrid.getChildren().clear();

        String query =
                searchField == null || searchField.getText() == null
                        ? ""
                        : searchField.getText().trim().toLowerCase(Locale.ROOT);

        Map<String, Project> projects = AppData.getProjectsData();
        int row = 0;
        int col = 0;
        int shown = 0;

        for (Map.Entry<String, Project> entry : projects.entrySet()) {
            String projectName = entry.getKey();
            if (!query.isEmpty() && !projectName.toLowerCase(Locale.ROOT).contains(query)) {
                continue;
            }
            VBox layout = createProjectCard(projectName, entry.getValue());
            projectsGrid.add(layout, col, row);
            shown++;

            col++;
            if (col == MAX_COLUMNS) {
                col = 0;
                row++;
            }
        }

        if (shown == 0) {
            String msg =
                    projects.isEmpty()
                            ? "No projects yet. Click '+ New Project' to create your first project."
                            : "No projects match '" + searchField.getText().trim() + "'.";
            Label emptyLabel = new Label(msg);
            emptyLabel.getStyleClass().add("empty-state-label");
            projectsGrid.add(emptyLabel, 0, 0);
        }
    }

    private void updateSummaryAndBreakdown() {
        int todo = 0;
        int inProgress = 0;
        int done = 0;

        for (Project project : AppData.getProjectsData().values()) {
            for (Task task : project.getTasks()) {
                switch (task.getStatus()) {
                    case "In Progress" -> inProgress++;
                    case "Done" -> done++;
                    default -> todo++;
                }
            }
        }

        int total = todo + inProgress + done;
        int active = todo + inProgress;
        int pct = total == 0 ? 0 : Math.round(done * 100.0f / total);

        summaryTitleLabel.setText(
                active == 1 ? "1 active task remaining" : active + " active tasks remaining");
        summarySubLabel.setText(
                total == 0
                        ? "Create a project to organize your tasks."
                        : done
                                + " completed · "
                                + inProgress
                                + " in progress · "
                                + todo
                                + " to do");
        summaryRateLabel.setText(pct + "%");

        breakdownBox.getChildren().clear();
        breakdownBox
                .getChildren()
                .addAll(
                        createBreakdownRow("To Do", todo, total),
                        createBreakdownRow("In Progress", inProgress, total),
                        createBreakdownRow("Done", done, total));
    }

    private VBox createBreakdownRow(String labelText, int count, int total) {
        Label nameLabel = new Label(labelText);
        nameLabel.getStyleClass().add("card-meta");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label countLabel = new Label(String.valueOf(count));
        countLabel.getStyleClass().add("modal-field-label");

        HBox top = new HBox(nameLabel, spacer, countLabel);
        Pane track = createProgressBar(count, total, MINI_BAR_WIDTH);
        return new VBox(5, top, track);
    }

    private void updateMiniCalendar() {
        miniCalendarGrid.getChildren().clear();
        LocalDate today = LocalDate.now();
        YearMonth ym = YearMonth.from(today);
        miniCalHeaderLabel.setText(ym.format(DateTimeFormatter.ofPattern("MMMM yyyy")));

        Set<LocalDate> scheduledDates = new HashSet<>();
        for (Project project : AppData.getProjectsData().values()) {
            for (Task task : project.getTasks()) {
                String d = task.getDueDate();
                if (d != null && !d.isBlank()) {
                    try {
                        scheduledDates.add(LocalDate.parse(d));
                    } catch (DateTimeParseException ignored) {
                        // Ignore malformed dates
                    }
                }
            }
        }

        String[] dows = {"S", "M", "T", "W", "T", "F", "S"};
        for (int i = 0; i < dows.length; i++) {
            Label dow = new Label(dows[i]);
            dow.getStyleClass().add("mini-cal-dow");
            dow.setMinWidth(28);
            dow.setAlignment(Pos.CENTER);
            miniCalendarGrid.add(dow, i, 0);
        }

        int firstCol = ym.atDay(1).getDayOfWeek().getValue() % 7;
        int daysInMonth = ym.lengthOfMonth();
        int col = firstCol;
        int row = 1;

        for (int day = 1; day <= daysInMonth; day++) {
            LocalDate date = ym.atDay(day);
            Label cell = new Label(String.valueOf(day));
            cell.getStyleClass().add("mini-cal-day");
            if (date.equals(today)) {
                cell.getStyleClass().add("mini-cal-today");
            } else if (scheduledDates.contains(date)) {
                cell.getStyleClass().add("mini-cal-has-task");
            }
            miniCalendarGrid.add(cell, col, row);
            col++;
            if (col == 7) {
                col = 0;
                row++;
            }
        }
    }

    private VBox createProjectCard(String projectName, Project project) {
        VBox layout = new VBox(10);
        layout.setPrefWidth(250);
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

        Pane progressTrack = createProgressBar((int) doneTasks, totalTasks, PROGRESS_BAR_WIDTH);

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

    private Pane createProgressBar(int value, int total, double width) {
        Pane track = new Pane();
        track.setPrefWidth(width);
        track.setMaxWidth(width);
        track.getStyleClass().add("progress-track");

        Region fill = new Region();
        double fillWidth = total == 0 ? 0.0 : (width * value / total);
        fill.setPrefWidth(fillWidth);
        fill.getStyleClass().add("progress-fill");
        track.getChildren().add(fill);
        return track;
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
                                refreshAll();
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
            refreshAll();
        }
    }

    public void showTasks(String projectName) {
        NavigationHelper.navigateToKanban(projectName);
    }

    private void showErrorAlert(String title, String message) {
        ModalHelper.showError(mainStage, title, message);
    }
}
