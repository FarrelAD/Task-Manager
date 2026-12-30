package com.farrelad.taskmanager.controllers;

import com.farrelad.taskmanager.helper.ModalHelper;
import com.farrelad.taskmanager.helper.NavigationHelper;
import com.farrelad.taskmanager.models.Task;
import com.farrelad.taskmanager.storage.AppData;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class KanbanTaskController {
    private static final String STATUS_TODO = "To Do";
    private static final String STATUS_IN_PROGRESS = "In Progress";
    private static final String STATUS_DONE = "Done";

    private static String projectName;

    private Task draggedTask;

    @FXML private Label projectTitleLabel;

    @FXML private Label breadcrumbProjectLabel;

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
        if (breadcrumbProjectLabel != null && projectName != null) {
            breadcrumbProjectLabel.setText(projectName);
        }
        setupColumnDropTarget(todoColumn, STATUS_TODO);
        setupColumnDropTarget(inProgressColumn, STATUS_IN_PROGRESS);
        setupColumnDropTarget(doneColumn, STATUS_DONE);
        updateTasksList();
    }

    @FXML
    private void handleBack() {
        if (NavigationHelper.canGoBack()) {
            NavigationHelper.goBack();
        } else {
            NavigationHelper.navigateToDashboard();
        }
    }

    @FXML
    private void handleBreadcrumbDashboard() {
        NavigationHelper.navigateToDashboard();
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
                            Task newTask =
                                    new Task(title.trim(), desc, result.status(), result.dueDate());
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
                                    result.status(),
                                    result.dueDate());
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
            HBox taskCard = createTaskCard(task);

            switch (task.getStatus()) {
                case STATUS_IN_PROGRESS -> {
                    inProgressColumn.getChildren().add(taskCard);
                    inProgressCount++;
                }
                case STATUS_DONE -> {
                    doneColumn.getChildren().add(taskCard);
                    doneCount++;
                }
                default -> {
                    todoColumn.getChildren().add(taskCard);
                    todoCount++;
                }
            }
        }

        todoCountLabel.setText(String.valueOf(todoCount));
        inProgressCountLabel.setText(String.valueOf(inProgressCount));
        doneCountLabel.setText(String.valueOf(doneCount));
    }

    private HBox createTaskCard(Task task) {
        Label titleLabel = new Label(task.getName());
        titleLabel.getStyleClass().add("task-card-title");
        titleLabel.setWrapText(true);
        HBox.setHgrow(titleLabel, Priority.ALWAYS);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.SOMETIMES);

        HBox card = new HBox(6, titleLabel, spacer);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPrefWidth(232);
        card.setMaxWidth(Double.MAX_VALUE);
        card.getStyleClass().add("task-card");

        addQuickMoveButtons(card, task);

        ContextMenu contextMenu = createTaskContextMenu(task);
        card.setOnContextMenuRequested(e -> contextMenu.show(card, e.getScreenX(), e.getScreenY()));

        card.setOnMouseClicked(
                e -> {
                    if (e.getButton() == MouseButton.PRIMARY) {
                        handleEditTask(task);
                    }
                });

        card.setOnDragDetected(
                e -> {
                    draggedTask = task;
                    Dragboard db = card.startDragAndDrop(TransferMode.MOVE);
                    ClipboardContent content = new ClipboardContent();
                    content.putString(task.getName());
                    db.setContent(content);
                    db.setDragView(card.snapshot(null, null));
                    e.consume();
                });

        card.setOnDragDone(
                e -> {
                    draggedTask = null;
                    e.consume();
                });

        return card;
    }

    private void addQuickMoveButtons(HBox card, Task task) {
        String status = task.getStatus();
        if (STATUS_IN_PROGRESS.equals(status)) {
            card.getChildren()
                    .add(createMoveButton("‹", () -> moveTaskToStatus(task, STATUS_TODO)));
            card.getChildren()
                    .add(createMoveButton("›", () -> moveTaskToStatus(task, STATUS_DONE)));
        } else if (STATUS_DONE.equals(status)) {
            card.getChildren()
                    .add(createMoveButton("‹", () -> moveTaskToStatus(task, STATUS_IN_PROGRESS)));
        } else {
            card.getChildren()
                    .add(createMoveButton("›", () -> moveTaskToStatus(task, STATUS_IN_PROGRESS)));
        }
    }

    private Button createMoveButton(String symbol, Runnable action) {
        Button button = new Button(symbol);
        button.getStyleClass().add("task-move-btn");
        button.setOnMouseClicked(MouseEvent::consume);
        button.setOnAction(e -> action.run());
        return button;
    }

    private ContextMenu createTaskContextMenu(Task task) {
        ContextMenu menu = new ContextMenu();
        String currentStatus = task.getStatus();

        if (!STATUS_TODO.equals(currentStatus)) {
            MenuItem toTodo = new MenuItem("Move to To-Do");
            toTodo.setOnAction(e -> moveTaskToStatus(task, STATUS_TODO));
            menu.getItems().add(toTodo);
        }
        if (!STATUS_IN_PROGRESS.equals(currentStatus)) {
            MenuItem toProgress = new MenuItem("Move to In Progress");
            toProgress.setOnAction(e -> moveTaskToStatus(task, STATUS_IN_PROGRESS));
            menu.getItems().add(toProgress);
        }
        if (!STATUS_DONE.equals(currentStatus)) {
            MenuItem toDone = new MenuItem("Move to Done");
            toDone.setOnAction(e -> moveTaskToStatus(task, STATUS_DONE));
            menu.getItems().add(toDone);
        }

        MenuItem editItem = new MenuItem("Edit");
        editItem.setOnAction(e -> handleEditTask(task));

        MenuItem deleteItem = new MenuItem("Delete");
        deleteItem.setOnAction(
                e -> {
                    AppData.deleteTask(projectName, task);
                    updateTasksList();
                });

        menu.getItems().addAll(editItem, deleteItem);
        return menu;
    }

    private void moveTaskToStatus(Task task, String targetStatus) {
        if (projectName == null || task == null || targetStatus.equals(task.getStatus())) {
            return;
        }
        AppData.updateTask(projectName, task, null, null, targetStatus);
        updateTasksList();
    }

    private void setupColumnDropTarget(VBox column, String targetStatus) {
        column.setOnDragOver(
                e -> {
                    if (draggedTask != null && !targetStatus.equals(draggedTask.getStatus())) {
                        e.acceptTransferModes(TransferMode.MOVE);
                    }
                    e.consume();
                });

        column.setOnDragEntered(
                e -> {
                    if (draggedTask != null && !targetStatus.equals(draggedTask.getStatus())) {
                        if (!column.getStyleClass().contains("kanban-column-drop-target")) {
                            column.getStyleClass().add("kanban-column-drop-target");
                        }
                    }
                    e.consume();
                });

        column.setOnDragExited(
                e -> {
                    column.getStyleClass().remove("kanban-column-drop-target");
                    e.consume();
                });

        column.setOnDragDropped(
                e -> {
                    boolean success = false;
                    if (draggedTask != null && !targetStatus.equals(draggedTask.getStatus())) {
                        moveTaskToStatus(draggedTask, targetStatus);
                        draggedTask = null;
                        success = true;
                    }
                    column.getStyleClass().remove("kanban-column-drop-target");
                    e.setDropCompleted(success);
                    e.consume();
                });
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
