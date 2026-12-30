package com.farrelad.taskmanager.helper;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.stage.Screen;

public class SceneHelper {
    private static final List<String> THEME_STYLESHEETS =
            List.of(
                    "/styles/tokens.css",
                    "/styles/controls.css",
                    "/styles/shell.css",
                    "/styles/modals.css",
                    "/styles/dashboard.css",
                    "/styles/views.css");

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

    /** Attaches all modular monochrome theme stylesheets in dependency order. */
    public static void applyTheme(Scene scene) {
        for (String path : THEME_STYLESHEETS) {
            String stylesheet =
                    Objects.requireNonNull(SceneHelper.class.getResource(path)).toExternalForm();
            if (!scene.getStylesheets().contains(stylesheet)) {
                scene.getStylesheets().add(stylesheet);
            }
        }
    }
}
