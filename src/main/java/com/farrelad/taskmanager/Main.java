package com.farrelad.taskmanager;

import com.farrelad.taskmanager.controllers.DashboardController;
import com.farrelad.taskmanager.controllers.SidebarController;
import com.farrelad.taskmanager.helper.SceneHelper;
import java.io.IOException;
import java.util.Map;
import java.util.Objects;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

public class Main extends Application {
    @Override
    public void start(Stage primaryStage) throws IOException {
        primaryStage.setTitle("Task Manager");

        FXMLLoader dashboardLoader =
                new FXMLLoader(getClass().getResource("/views/Dashboard.fxml"));
        Parent root = dashboardLoader.load();

        SidebarController.setMainStage(primaryStage);
        DashboardController.setMainStage(primaryStage);

        Map<String, Double> sceneDimension = SceneHelper.getSceneDimension(0.8);
        Scene scene = new Scene(root, sceneDimension.get("width"), sceneDimension.get("height"));
        SceneHelper.applyTheme(scene);

        primaryStage
                .getIcons()
                .add(
                        new Image(
                                Objects.requireNonNull(
                                        getClass().getResourceAsStream("/img/task-icon.png"))));
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
