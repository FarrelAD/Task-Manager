package com.farrelad.taskmanager;

import com.farrelad.taskmanager.controllers.DashboardController;
import com.farrelad.taskmanager.controllers.SidebarController;
import com.farrelad.taskmanager.helper.NavigationHelper;
import com.farrelad.taskmanager.helper.SceneHelper;
import com.farrelad.taskmanager.helper.WindowHelper;
import java.io.IOException;
import java.util.Map;
import java.util.Objects;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

public class Main extends Application {
    @Override
    public void start(Stage primaryStage) throws IOException {
        if (primaryStage.getStyle() != StageStyle.UNDECORATED) {
            primaryStage.initStyle(StageStyle.UNDECORATED);
        }
        primaryStage.setTitle("Task Manager");

        FXMLLoader dashboardLoader =
                new FXMLLoader(getClass().getResource("/views/Dashboard.fxml"));
        Parent root = dashboardLoader.load();

        SidebarController.setMainStage(primaryStage);
        DashboardController.setMainStage(primaryStage);

        Map<String, Double> sceneDimension = SceneHelper.getSceneDimension(0.8);
        Scene scene =
                WindowHelper.createShellScene(
                        primaryStage,
                        root,
                        "TaskUP — Task Manager",
                        sceneDimension.get("width"),
                        sceneDimension.get("height"));

        primaryStage
                .getIcons()
                .add(
                        new Image(
                                Objects.requireNonNull(
                                        getClass().getResourceAsStream("/img/task-icon.png"))));
        primaryStage.setScene(scene);
        NavigationHelper.init(
                primaryStage,
                new NavigationHelper.NavEntry(
                        NavigationHelper.ROUTE_DASHBOARD, "/views/Dashboard.fxml", null));
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
