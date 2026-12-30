package com.farrelad.taskmanager.controllers;

import com.farrelad.taskmanager.helper.SceneHelper;
import com.farrelad.taskmanager.storage.AppData;
import java.io.IOException;
import java.util.Map;
import java.util.Objects;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Cursor;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class SidebarController {

    private static Stage mainStage;

    @FXML private Label appTitle;

    @FXML private Button dashboardButton;

    @FXML private Button calendarButton;

    @FXML private Button settingsButton;

    @FXML private Button accountButton;

    @FXML
    public void initialize() {
        dashboardButton.setOnMouseEntered(e -> dashboardButton.setCursor(Cursor.HAND));
        calendarButton.setOnMouseEntered(e -> calendarButton.setCursor(Cursor.HAND));
        settingsButton.setOnMouseEntered(e -> settingsButton.setCursor(Cursor.HAND));
        accountButton.setOnMouseEntered(e -> accountButton.setCursor(Cursor.HAND));

        dashboardButton.setOnAction(e -> showDashboard());
        calendarButton.setOnAction(e -> showCalendar());
        settingsButton.setOnAction(e -> showSettings());
        accountButton.setOnAction(e -> showAccount());
    }

    public static void setMainStage(Stage stage) {
        mainStage = stage;
    }

    private void showDashboard() {
        Parent root;
        try {
            root =
                    FXMLLoader.load(
                            Objects.requireNonNull(
                                    getClass().getResource("/views/Dashboard.fxml")));
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load dashboard view", e);
        }

        Map<String, Double> sceneDimension = SceneHelper.getSceneDimension(0.8);
        Scene scene = new Scene(root, sceneDimension.get("width"), sceneDimension.get("height"));

        mainStage.setScene(scene);
    }

    private void showCalendar() {
        showInfoAlert("Calendar", "Calendar view is not implemented yet.");
    }

    private void showSettings() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Settings - Change PIN");
        dialog.setHeaderText("Update your 6-digit login PIN");

        PasswordField currentPinField = new PasswordField();
        currentPinField.setPromptText("Current 6-digit PIN");
        PasswordField newPinField = new PasswordField();
        newPinField.setPromptText("New 6-digit PIN");
        PasswordField confirmPinField = new PasswordField();
        confirmPinField.setPromptText("Confirm new 6-digit PIN");

        VBox content = new VBox(10, currentPinField, newPinField, confirmPinField);
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.showAndWait()
                .filter(response -> response == ButtonType.OK)
                .ifPresent(
                        response -> {
                            String current = currentPinField.getText();
                            String next = newPinField.getText();
                            String confirm = confirmPinField.getText();

                            if (!AppData.verifyPin(current)) {
                                showErrorAlert("Invalid PIN", "Current PIN is incorrect.");
                            } else if (!next.equals(confirm)) {
                                showErrorAlert(
                                        "Mismatch", "New PIN and confirmation do not match.");
                            } else if (!AppData.configurePin(next)) {
                                showErrorAlert(
                                        "Invalid Format", "PIN must be exactly 6 numeric digits.");
                            } else {
                                showInfoAlert("PIN Updated", "Your login PIN has been updated.");
                            }
                        });
    }

    private void showAccount() {
        showInfoAlert("Account", "Account management is not implemented yet.");
    }

    private void showInfoAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showErrorAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
