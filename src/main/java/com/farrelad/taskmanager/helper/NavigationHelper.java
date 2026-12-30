package com.farrelad.taskmanager.helper;

import com.farrelad.taskmanager.controllers.KanbanTaskController;
import com.farrelad.taskmanager.controllers.SidebarController;
import java.io.IOException;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.stage.Stage;

/** Manages desktop-style Back/Forward navigation history and view routing. */
public final class NavigationHelper {
    public static final String ROUTE_DASHBOARD = "dashboard";
    public static final String ROUTE_ALL_TASKS = "all-tasks";
    public static final String ROUTE_CALENDAR = "calendar";

    /** Represents a navigable view state in the history stack. */
    public record NavEntry(String route, String fxmlPath, String projectName) {}

    private static final Deque<NavEntry> BACK_STACK = new ArrayDeque<>();
    private static final Deque<NavEntry> FORWARD_STACK = new ArrayDeque<>();

    private static Stage mainStage;
    private static NavEntry currentEntry;
    private static Runnable onHistoryChanged;

    private NavigationHelper() {}

    /**
     * Initializes navigation on the primary stage with the initial entry and Alt+Arrow shortcuts.
     */
    public static void init(Stage stage, NavEntry initialEntry) {
        mainStage = stage;
        BACK_STACK.clear();
        FORWARD_STACK.clear();
        currentEntry = initialEntry;

        Scene scene = stage.getScene();
        if (scene != null) {
            scene.getAccelerators()
                    .put(
                            new KeyCodeCombination(KeyCode.LEFT, KeyCombination.ALT_DOWN),
                            NavigationHelper::goBack);
            scene.getAccelerators()
                    .put(
                            new KeyCodeCombination(KeyCode.RIGHT, KeyCombination.ALT_DOWN),
                            NavigationHelper::goForward);
        }
        notifyHistoryChanged();
    }

    /** Registers a listener invoked whenever back/forward availability changes. */
    public static void setOnHistoryChanged(Runnable listener) {
        onHistoryChanged = listener;
        notifyHistoryChanged();
    }

    public static boolean canGoBack() {
        return !BACK_STACK.isEmpty();
    }

    public static boolean canGoForward() {
        return !FORWARD_STACK.isEmpty();
    }

    public static void navigateToDashboard() {
        navigateTo(new NavEntry(ROUTE_DASHBOARD, "/views/Dashboard.fxml", null));
    }

    public static void navigateToAllTasks() {
        navigateTo(new NavEntry(ROUTE_ALL_TASKS, "/views/AllTasks.fxml", null));
    }

    public static void navigateToCalendar() {
        navigateTo(new NavEntry(ROUTE_CALENDAR, "/views/Calendar.fxml", null));
    }

    public static void navigateToKanban(String projectName) {
        navigateTo(new NavEntry(ROUTE_DASHBOARD, "/views/KanbanTask.fxml", projectName));
    }

    /** Navigates to a target entry, pushing the current entry onto the back stack. */
    public static void navigateTo(NavEntry target) {
        if (target == null || target.equals(currentEntry)) {
            return;
        }
        if (currentEntry != null) {
            BACK_STACK.push(currentEntry);
        }
        FORWARD_STACK.clear();
        currentEntry = target;
        render(target);
        notifyHistoryChanged();
    }

    /** Navigates back to the previous view if available. */
    public static void goBack() {
        if (BACK_STACK.isEmpty()) {
            return;
        }
        if (currentEntry != null) {
            FORWARD_STACK.push(currentEntry);
        }
        currentEntry = BACK_STACK.pop();
        render(currentEntry);
        notifyHistoryChanged();
    }

    /** Navigates forward to the next view if available. */
    public static void goForward() {
        if (FORWARD_STACK.isEmpty()) {
            return;
        }
        if (currentEntry != null) {
            BACK_STACK.push(currentEntry);
        }
        currentEntry = FORWARD_STACK.pop();
        render(currentEntry);
        notifyHistoryChanged();
    }

    private static void render(NavEntry entry) {
        SidebarController.setActiveRoute(entry.route());
        if (entry.projectName() != null) {
            KanbanTaskController.setData(entry.projectName());
        }
        Parent root;
        try {
            root =
                    FXMLLoader.load(
                            Objects.requireNonNull(
                                    NavigationHelper.class.getResource(entry.fxmlPath())));
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load view: " + entry.fxmlPath(), e);
        }
        WindowHelper.setShellContent(mainStage, root);
    }

    private static void notifyHistoryChanged() {
        if (onHistoryChanged != null) {
            onHistoryChanged.run();
        }
    }
}
