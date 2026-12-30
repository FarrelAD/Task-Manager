package com.farrelad.taskmanager.helper;

import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Cursor;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.stage.Screen;
import javafx.stage.Stage;

/** Provides a custom flat monochrome window shell with drag, maximize, and resize support. */
public final class WindowHelper {
    private static final double RESIZE_MARGIN = 6.0;
    private static final double MIN_WIDTH = 760.0;
    private static final double MIN_HEIGHT = 500.0;

    private WindowHelper() {}

    /** Wraps the initial view in a borderless shell with a custom flat title bar. */
    public static Scene createShellScene(
            Stage stage, Parent content, String title, double width, double height) {
        BorderPane shell = new BorderPane();
        shell.getStyleClass().add("window-shell");
        shell.setTop(createTitleBar(stage, title));
        shell.setCenter(content);

        Scene scene = new Scene(shell, width, height);
        SceneHelper.applyTheme(scene);
        enableEdgeResize(stage, shell);
        return scene;
    }

    /** Swaps the center content inside the existing window shell without recreating the chrome. */
    public static void setShellContent(Stage stage, Parent content) {
        if (stage.getScene() != null && stage.getScene().getRoot() instanceof BorderPane shell) {
            shell.setCenter(content);
        }
    }

    private static HBox createTitleBar(Stage stage, String title) {
        Button backBtn = new Button("←");
        backBtn.getStyleClass().add("nav-history-btn");
        backBtn.setOnAction(e -> NavigationHelper.goBack());

        Button forwardBtn = new Button("→");
        forwardBtn.getStyleClass().add("nav-history-btn");
        forwardBtn.setOnAction(e -> NavigationHelper.goForward());

        NavigationHelper.setOnHistoryChanged(
                () -> {
                    backBtn.setDisable(!NavigationHelper.canGoBack());
                    forwardBtn.setDisable(!NavigationHelper.canGoForward());
                });

        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("title-bar-text");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button minimizeBtn = new Button("—");
        minimizeBtn.getStyleClass().add("window-btn");
        minimizeBtn.setOnAction(e -> stage.setIconified(true));

        Button maximizeBtn = new Button("□");
        maximizeBtn.getStyleClass().add("window-btn");
        maximizeBtn.setOnAction(e -> toggleMaximize(stage, maximizeBtn));

        Button closeBtn = new Button("×");
        closeBtn.getStyleClass().addAll("window-btn", "window-close-btn");
        closeBtn.setOnAction(e -> stage.close());

        HBox titleBar =
                new HBox(
                        6,
                        backBtn,
                        forwardBtn,
                        titleLabel,
                        spacer,
                        minimizeBtn,
                        maximizeBtn,
                        closeBtn);
        titleBar.setAlignment(Pos.CENTER_LEFT);
        titleBar.getStyleClass().add("title-bar");

        enableDragAndDoubleClick(stage, titleBar, maximizeBtn);
        return titleBar;
    }

    private static void enableDragAndDoubleClick(Stage stage, HBox titleBar, Button maximizeBtn) {
        final double[] dragOffset = new double[2];

        titleBar.setOnMousePressed(
                e -> {
                    dragOffset[0] = e.getScreenX() - stage.getX();
                    dragOffset[1] = e.getScreenY() - stage.getY();
                });

        titleBar.setOnMouseDragged(
                e -> {
                    if (!isMaximized(stage)) {
                        stage.setX(e.getScreenX() - dragOffset[0]);
                        stage.setY(e.getScreenY() - dragOffset[1]);
                    }
                });

        titleBar.setOnMouseClicked(
                e -> {
                    if (e.getClickCount() == 2) {
                        toggleMaximize(stage, maximizeBtn);
                    }
                });
    }

    private static void toggleMaximize(Stage stage, Button maximizeBtn) {
        Rectangle2D visualBounds = Screen.getPrimary().getVisualBounds();
        if (isMaximized(stage)) {
            Object saved = stage.getProperties().get("restoreBounds");
            if (saved instanceof double[] bounds && bounds.length == 4) {
                stage.setX(bounds[0]);
                stage.setY(bounds[1]);
                stage.setWidth(bounds[2]);
                stage.setHeight(bounds[3]);
            }
            stage.getProperties().put("maximized", Boolean.FALSE);
            maximizeBtn.setText("□");
        } else {
            stage.getProperties()
                    .put(
                            "restoreBounds",
                            new double[] {
                                stage.getX(), stage.getY(), stage.getWidth(), stage.getHeight()
                            });
            stage.setX(visualBounds.getMinX());
            stage.setY(visualBounds.getMinY());
            stage.setWidth(visualBounds.getWidth());
            stage.setHeight(visualBounds.getHeight());
            stage.getProperties().put("maximized", Boolean.TRUE);
            maximizeBtn.setText("❐");
        }
    }

    private static boolean isMaximized(Stage stage) {
        return Boolean.TRUE.equals(stage.getProperties().get("maximized"));
    }

    private static void enableEdgeResize(Stage stage, BorderPane shell) {
        final double[] start = new double[4];

        shell.addEventFilter(
                MouseEvent.MOUSE_MOVED,
                e -> {
                    if (isMaximized(stage)) {
                        shell.setCursor(Cursor.DEFAULT);
                        return;
                    }
                    shell.setCursor(resolveResizeCursor(e, shell));
                });

        shell.addEventFilter(
                MouseEvent.MOUSE_PRESSED,
                e -> {
                    start[0] = e.getScreenX();
                    start[1] = e.getScreenY();
                    start[2] = stage.getWidth();
                    start[3] = stage.getHeight();
                });

        shell.addEventFilter(
                MouseEvent.MOUSE_DRAGGED,
                e -> {
                    Cursor cursor = shell.getCursor();
                    if (cursor == null || cursor == Cursor.DEFAULT || isMaximized(stage)) {
                        return;
                    }
                    double dx = e.getScreenX() - start[0];
                    double dy = e.getScreenY() - start[1];

                    if (cursor == Cursor.E_RESIZE || cursor == Cursor.SE_RESIZE) {
                        stage.setWidth(Math.max(MIN_WIDTH, start[2] + dx));
                    }
                    if (cursor == Cursor.S_RESIZE || cursor == Cursor.SE_RESIZE) {
                        stage.setHeight(Math.max(MIN_HEIGHT, start[3] + dy));
                    }
                });
    }

    private static Cursor resolveResizeCursor(MouseEvent e, BorderPane shell) {
        boolean right = e.getX() >= shell.getWidth() - RESIZE_MARGIN;
        boolean bottom = e.getY() >= shell.getHeight() - RESIZE_MARGIN;
        if (right && bottom) {
            return Cursor.SE_RESIZE;
        }
        if (right) {
            return Cursor.E_RESIZE;
        }
        if (bottom) {
            return Cursor.S_RESIZE;
        }
        return Cursor.DEFAULT;
    }
}
