package com.farrelad.taskmanager.helper;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.stage.Screen;

public class SceneHelper {
    private static final String THEME_STYLESHEET = "/styles/theme.css";

    public static Map<String, Double> getSceneDimension(double desiredSize) {
        // Get the screen size
        Rectangle2D screenBounds = Screen.getPrimary().getBounds();
        double screenWidth = screenBounds.getWidth();
        double screenHeight = screenBounds.getHeight();

        // Set scene dimensions to 80% of screen size
        double sceneWidth = screenWidth * desiredSize;
        double sceneHeight = screenHeight * desiredSize;

        Map<String, Double> dimensions = new HashMap<>();
        dimensions.put("width", sceneWidth);
        dimensions.put("height", sceneHeight);

        return dimensions;
    }

    /** Attaches the centralized monochrome theme stylesheet to the given scene. */
    public static void applyTheme(Scene scene) {
        String stylesheet =
                Objects.requireNonNull(SceneHelper.class.getResource(THEME_STYLESHEET))
                        .toExternalForm();
        if (!scene.getStylesheets().contains(stylesheet)) {
            scene.getStylesheets().add(stylesheet);
        }
    }

    /** Applies the monochrome theme stylesheet and dialog style class to a dialog. */
    public static void styleDialog(Dialog<?> dialog) {
        DialogPane pane = dialog.getDialogPane();
        String stylesheet =
                Objects.requireNonNull(SceneHelper.class.getResource(THEME_STYLESHEET))
                        .toExternalForm();
        if (!pane.getStylesheets().contains(stylesheet)) {
            pane.getStylesheets().add(stylesheet);
        }
        if (!pane.getStyleClass().contains("monochrome-dialog")) {
            pane.getStyleClass().add("monochrome-dialog");
        }
    }
}
