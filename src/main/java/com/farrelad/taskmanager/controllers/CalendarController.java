package com.farrelad.taskmanager.controllers;

import com.farrelad.taskmanager.helper.ModalHelper;
import com.farrelad.taskmanager.models.Project;
import com.farrelad.taskmanager.models.Task;
import com.farrelad.taskmanager.storage.AppData;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class CalendarController {
    private static final DateTimeFormatter MONTH_FMT = DateTimeFormatter.ofPattern("MMMM yyyy");
    private static final DateTimeFormatter DAY_FMT = DateTimeFormatter.ofPattern("EEE, MMM d");

    private record ScheduledTask(String projectName, Task task) {}

    @FXML private Label monthTitleLabel;
    @FXML private Button prevMonthBtn;
    @FXML private Button todayBtn;
    @FXML private Button nextMonthBtn;
    @FXML private GridPane calendarGrid;
    @FXML private Label selectedDateLabel;
    @FXML private VBox dayTasksBox;

    private YearMonth currentMonth = YearMonth.now();
    private LocalDate selectedDate = LocalDate.now();

    @FXML
    private void initialize() {
        prevMonthBtn.setOnAction(
                e -> {
                    currentMonth = currentMonth.minusMonths(1);
                    renderCalendar();
                });
        nextMonthBtn.setOnAction(
                e -> {
                    currentMonth = currentMonth.plusMonths(1);
                    renderCalendar();
                });
        todayBtn.setOnAction(
                e -> {
                    selectedDate = LocalDate.now();
                    currentMonth = YearMonth.from(selectedDate);
                    renderCalendar();
                });
        renderCalendar();
    }

    private void renderCalendar() {
        monthTitleLabel.setText(currentMonth.format(MONTH_FMT));
        calendarGrid.getChildren().clear();
        calendarGrid.getColumnConstraints().clear();
        calendarGrid.getRowConstraints().clear();

        for (int c = 0; c < 7; c++) {
            ColumnConstraints col = new ColumnConstraints();
            col.setPercentWidth(100.0 / 7.0);
            col.setHgrow(Priority.ALWAYS);
            calendarGrid.getColumnConstraints().add(col);
        }

        String[] dows = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
        for (int i = 0; i < dows.length; i++) {
            Label header = new Label(dows[i]);
            header.getStyleClass().add("mini-cal-dow");
            header.setMaxWidth(Double.MAX_VALUE);
            header.setAlignment(Pos.CENTER);
            calendarGrid.add(header, i, 0);
        }

        Map<LocalDate, List<ScheduledTask>> byDate = collectTasksByDate();
        LocalDate today = LocalDate.now();
        int firstCol = currentMonth.atDay(1).getDayOfWeek().getValue() % 7;
        int daysInMonth = currentMonth.lengthOfMonth();
        int totalRows = (int) Math.ceil((firstCol + daysInMonth) / 7.0);

        RowConstraints headerRow = new RowConstraints();
        headerRow.setMinHeight(24);
        calendarGrid.getRowConstraints().add(headerRow);
        for (int r = 0; r < totalRows; r++) {
            RowConstraints rc = new RowConstraints();
            rc.setVgrow(Priority.ALWAYS);
            rc.setMinHeight(78);
            calendarGrid.getRowConstraints().add(rc);
        }

        int col = firstCol;
        int row = 1;
        for (int day = 1; day <= daysInMonth; day++) {
            LocalDate date = currentMonth.atDay(day);
            VBox cell = createDayCell(date, today, byDate.getOrDefault(date, List.of()));
            calendarGrid.add(cell, col, row);
            col++;
            if (col == 7) {
                col = 0;
                row++;
            }
        }

        renderDayDetail(byDate.getOrDefault(selectedDate, List.of()));
    }

    private VBox createDayCell(LocalDate date, LocalDate today, List<ScheduledTask> tasks) {
        VBox cell = new VBox(4);
        cell.getStyleClass()
                .add(date.equals(selectedDate) ? "cal-day-cell-selected" : "cal-day-cell");

        Label dayLabel = new Label(String.valueOf(date.getDayOfMonth()));
        if (date.equals(today)) {
            dayLabel.getStyleClass().add("cal-day-num-today");
        } else {
            dayLabel.getStyleClass().add("modal-field-label");
        }
        cell.getChildren().add(dayLabel);

        int shown = 0;
        for (ScheduledTask item : tasks) {
            if (shown >= 2) {
                Label more = new Label("+" + (tasks.size() - 2) + " more");
                more.getStyleClass().add("card-meta");
                cell.getChildren().add(more);
                break;
            }
            Label chip = new Label(item.task().getName());
            chip.getStyleClass().add("cal-task-chip");
            chip.setMaxWidth(Double.MAX_VALUE);
            cell.getChildren().add(chip);
            shown++;
        }

        cell.setOnMouseClicked(
                e -> {
                    selectedDate = date;
                    renderCalendar();
                });
        return cell;
    }

    private void renderDayDetail(List<ScheduledTask> tasks) {
        selectedDateLabel.setText(selectedDate.format(DAY_FMT));
        dayTasksBox.getChildren().clear();

        if (tasks.isEmpty()) {
            Label empty = new Label("No tasks scheduled for this date.");
            empty.getStyleClass().add("empty-state-label");
            empty.setWrapText(true);
            dayTasksBox.getChildren().add(empty);
            return;
        }

        for (ScheduledTask item : tasks) {
            Label title = new Label(item.task().getName());
            title.getStyleClass().add("task-card-title");
            title.setWrapText(true);

            Label meta = new Label(item.projectName() + " · " + item.task().getStatus());
            meta.getStyleClass().add("card-meta");

            VBox card = new VBox(4, title, meta);
            card.getStyleClass().add("task-row-card");
            card.setOnMouseClicked(e -> openEditModal(item.projectName(), item.task()));
            dayTasksBox.getChildren().add(card);
        }
    }

    private void openEditModal(String projectName, Task task) {
        Stage owner =
                calendarGrid.getScene() != null
                                && calendarGrid.getScene().getWindow() instanceof Stage s
                        ? s
                        : null;
        ModalHelper.showTaskDialog(owner, "Edit Task", task)
                .ifPresent(
                        result -> {
                            if (result.deleted()) {
                                AppData.deleteTask(projectName, task);
                                renderCalendar();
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
                            renderCalendar();
                        });
    }

    private Map<LocalDate, List<ScheduledTask>> collectTasksByDate() {
        Map<LocalDate, List<ScheduledTask>> map = new HashMap<>();
        for (Map.Entry<String, Project> entry : AppData.getProjectsData().entrySet()) {
            for (Task task : entry.getValue().getTasks()) {
                String d = task.getDueDate();
                if (d == null || d.isBlank()) {
                    continue;
                }
                try {
                    LocalDate date = LocalDate.parse(d);
                    map.computeIfAbsent(date, k -> new ArrayList<>())
                            .add(new ScheduledTask(entry.getKey(), task));
                } catch (DateTimeParseException ignored) {
                    // Skip invalid dates
                }
            }
        }
        return map;
    }
}
