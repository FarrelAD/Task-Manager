package com.farrelad.taskmanager.controllers;

import com.farrelad.taskmanager.helper.NavigationHelper;
import javafx.fxml.FXML;
import javafx.scene.Cursor;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class SidebarController {
    private static String activeRoute = NavigationHelper.ROUTE_DASHBOARD;

    @FXML private Label appTitle;

    @FXML private Button dashboardButton;

    @FXML private Button allTasksButton;

    @FXML private Button calendarButton;

    @FXML
    public void initialize() {
        dashboardButton.setOnMouseEntered(e -> dashboardButton.setCursor(Cursor.HAND));
        allTasksButton.setOnMouseEntered(e -> allTasksButton.setCursor(Cursor.HAND));
        calendarButton.setOnMouseEntered(e -> calendarButton.setCursor(Cursor.HAND));

        dashboardButton.setOnAction(e -> NavigationHelper.navigateToDashboard());
        allTasksButton.setOnAction(e -> NavigationHelper.navigateToAllTasks());
        calendarButton.setOnAction(e -> NavigationHelper.navigateToCalendar());

        updateActiveStyles();
    }

    public static void setMainStage(Stage stage) {
        // Retained for Main startup compatibility; routing is managed by NavigationHelper.
    }

    public static void setActiveRoute(String route) {
        activeRoute = route;
    }

    private void updateActiveStyles() {
        setButtonActive(dashboardButton, NavigationHelper.ROUTE_DASHBOARD.equals(activeRoute));
        setButtonActive(allTasksButton, NavigationHelper.ROUTE_ALL_TASKS.equals(activeRoute));
        setButtonActive(calendarButton, NavigationHelper.ROUTE_CALENDAR.equals(activeRoute));
    }

    private void setButtonActive(Button button, boolean active) {
        button.getStyleClass().removeAll("nav-btn", "nav-btn-active");
        button.getStyleClass().add(active ? "nav-btn-active" : "nav-btn");
    }
}
