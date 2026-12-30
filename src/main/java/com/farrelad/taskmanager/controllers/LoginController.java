package com.farrelad.taskmanager.controllers;

import com.farrelad.taskmanager.helper.SceneHelper;
import com.farrelad.taskmanager.storage.AppData;
import java.io.IOException;
import java.util.Map;
import java.util.Objects;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

public class LoginController {
    private static Stage loginStage;
    private static Stage mainStage;

    @FXML private Label titleLabel;
    @FXML private Label subtitleLabel;
    @FXML private PasswordField pinField1;
    @FXML private PasswordField pinField2;
    @FXML private PasswordField pinField3;
    @FXML private PasswordField pinField4;
    @FXML private PasswordField pinField5;
    @FXML private PasswordField pinField6;
    @FXML private Label validationLabel;
    @FXML private Button submitButton;

    private boolean isSetupMode;

    @FXML
    private void initialize() {
        isSetupMode = !AppData.hasConfiguredPin();
        if (isSetupMode) {
            titleLabel.setText("Welcome!");
            subtitleLabel.setText("Create a 6-Digit PIN");
            submitButton.setText("Set PIN");
        } else {
            titleLabel.setText("Welcome back!");
            subtitleLabel.setText("Enter 6-Digit PIN");
            submitButton.setText("Verify");
        }

        PasswordField[] pinFields = {
            pinField1, pinField2, pinField3, pinField4, pinField5, pinField6
        };
        for (int i = 0; i < pinFields.length; i++) {
            final int index = i;
            pinFields[i].setOnKeyTyped(event -> handlePinFieldFocus(pinFields, index));
            pinFields[i].setOnKeyPressed(
                    event -> {
                        if (event.getCode() == KeyCode.BACK_SPACE
                                && pinFields[index].getText().isEmpty()
                                && index > 0) {
                            pinFields[index - 1].requestFocus();
                        } else if (event.getCode() == KeyCode.ENTER) {
                            verifyPin(pinFields);
                        }
                    });
        }

        submitButton.setOnMouseEntered(
                e ->
                        submitButton.setStyle(
                                "-fx-background-color: #45a049; -fx-text-fill: white; -fx-background-radius: 5;"));
        submitButton.setOnMouseExited(
                e ->
                        submitButton.setStyle(
                                "-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-background-radius: 5;"));
        submitButton.setOnMousePressed(
                e ->
                        submitButton.setStyle(
                                "-fx-background-color: #388E3C; -fx-text-fill: white; -fx-background-radius: 5;"));
        submitButton.setOnMouseReleased(
                e ->
                        submitButton.setStyle(
                                "-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-background-radius: 5;"));

        submitButton.setOnAction(event -> verifyPin(pinFields));
    }

    public void setLoginStage(Stage stage) {
        loginStage = stage;
    }

    private void setMainStage(Stage stage) {
        mainStage = stage;
    }

    public Stage getMainStage() {
        return mainStage;
    }

    private void handlePinFieldFocus(PasswordField[] pinFields, int index) {
        PasswordField currentField = pinFields[index];
        String text = currentField.getText();
        if (text.length() > 1) {
            currentField.setText(text.substring(0, 1));
        }
        if (currentField.getText().length() == 1 && index < pinFields.length - 1) {
            pinFields[index + 1].requestFocus();
        }
    }

    public void verifyPin(PasswordField[] pinFields) {
        StringBuilder pinInput = new StringBuilder();
        for (PasswordField pf : pinFields) {
            pinInput.append(pf.getText());
        }
        String pin = pinInput.toString();

        if (isSetupMode) {
            if (!AppData.configurePin(pin)) {
                showError("Please enter a valid 6-digit numeric PIN.", pinFields);
                return;
            }
            validationLabel.setText("PIN configured!");
            validationLabel.setTextFill(Color.GREEN);
            openDashboard();
            return;
        }

        if (AppData.verifyPin(pin)) {
            validationLabel.setText("Access granted!");
            validationLabel.setTextFill(Color.GREEN);
            openDashboard();
        } else {
            showError("Incorrect PIN. Please try again.", pinFields);
        }
    }

    private void showError(String message, PasswordField[] pinFields) {
        validationLabel.setText(message);
        validationLabel.setTextFill(Color.RED);
        for (PasswordField pf : pinFields) {
            pf.clear();
        }
        pinFields[0].requestFocus();
    }

    private void openDashboard() {
        loginStage.close();

        FXMLLoader dashboardLoader =
                new FXMLLoader(getClass().getResource("/views/Dashboard.fxml"));
        FXMLLoader sidebarLoader =
                new FXMLLoader(getClass().getResource("/components/Sidebar.fxml"));
        Parent dashboardRoot;
        try {
            dashboardRoot = dashboardLoader.load();
            sidebarLoader.load();
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load dashboard view", e);
        }

        setMainStage(new Stage());
        SidebarController.setMainStage(getMainStage());
        DashboardController.setMainStage(getMainStage());

        Map<String, Double> sceneDimension = SceneHelper.getSceneDimension(0.8);
        Scene scene =
                new Scene(dashboardRoot, sceneDimension.get("width"), sceneDimension.get("height"));

        mainStage
                .getIcons()
                .add(
                        new Image(
                                Objects.requireNonNull(
                                        getClass().getResourceAsStream("/img/task-icon.png"))));
        mainStage.setScene(scene);
        mainStage.show();
    }
}
