package com.farrelad.taskmanager.helper;

import com.farrelad.taskmanager.models.Task;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

/** Custom flat monochrome modal dialogs replacing native OS-decorated JavaFX alerts and dialogs. */
public final class ModalHelper {
    private static final double DEFAULT_MODAL_WIDTH = 400.0;

    /** Result returned by the task editor modal. */
    public record TaskDialogResult(
            boolean deleted, String name, String description, String status, String dueDate) {}

    private ModalHelper() {}

    /** Shows an informational flat modal dialog. */
    public static void showInfo(Stage owner, String title, String message) {
        showMessageModal(owner, title, message, false);
    }

    /** Shows an error flat modal dialog with muted dark-red title accent. */
    public static void showError(Stage owner, String title, String message) {
        showMessageModal(owner, title, message, true);
    }

    /** Shows a confirmation modal and returns true if the user confirms. */
    public static boolean showConfirm(
            Stage owner, String title, String message, String confirmLabel) {
        AtomicBoolean confirmed = new AtomicBoolean(false);
        Stage modal = createModalStage(owner);

        Button cancelBtn = createSecondaryButton("Cancel", modal::close);
        Button confirmBtn =
                createPrimaryButton(
                        confirmLabel,
                        () -> {
                            confirmed.set(true);
                            modal.close();
                        });

        Label body = new Label(message);
        body.getStyleClass().add("modal-message");

        HBox actions = createActionBar(cancelBtn, confirmBtn);
        VBox card = createModalCard(modal, title, false, body, actions);
        showAndWait(modal, card, DEFAULT_MODAL_WIDTH);
        return confirmed.get();
    }

    /** Shows a single-line text input modal and returns the entered text if submitted. */
    public static Optional<String> showTextInput(
            Stage owner, String title, String prompt, String initialValue) {
        AtomicReference<String> result = new AtomicReference<>();
        Stage modal = createModalStage(owner);

        Label promptLabel = new Label(prompt);
        promptLabel.getStyleClass().add("modal-field-label");

        TextField input = new TextField(initialValue == null ? "" : initialValue);
        input.setOnKeyPressed(
                e -> {
                    if (e.getCode() == KeyCode.ENTER) {
                        result.set(input.getText());
                        modal.close();
                    } else if (e.getCode() == KeyCode.ESCAPE) {
                        modal.close();
                    }
                });

        Button cancelBtn = createSecondaryButton("Cancel", modal::close);
        Button saveBtn =
                createPrimaryButton(
                        "Save",
                        () -> {
                            result.set(input.getText());
                            modal.close();
                        });

        HBox actions = createActionBar(cancelBtn, saveBtn);
        VBox card = createModalCard(modal, title, false, new VBox(8, promptLabel, input), actions);
        javafx.application.Platform.runLater(input::requestFocus);
        showAndWait(modal, card, DEFAULT_MODAL_WIDTH);
        return Optional.ofNullable(result.get());
    }

    /** Shows a custom flat modal for creating or editing a task. */
    public static Optional<TaskDialogResult> showTaskDialog(
            Stage owner, String title, Task existingTask) {
        AtomicReference<TaskDialogResult> result = new AtomicReference<>();
        Stage modal = createModalStage(owner);

        TextField nameField = new TextField(existingTask == null ? "" : existingTask.getName());
        nameField.setPromptText("Task title");

        TextArea descriptionField =
                new TextArea(existingTask == null ? "" : existingTask.getDescription());
        descriptionField.setPromptText("Task description (optional)");
        descriptionField.setPrefRowCount(3);
        descriptionField.setWrapText(true);

        ComboBox<String> statusBox = new ComboBox<>();
        statusBox.getItems().addAll("To Do", "In Progress", "Done");
        statusBox.setValue(existingTask == null ? "To Do" : existingTask.getStatus());
        statusBox.setMaxWidth(Double.MAX_VALUE);

        DatePicker dueDatePicker = new DatePicker();
        dueDatePicker.setPromptText("Optional due date");
        dueDatePicker.setMaxWidth(Double.MAX_VALUE);
        if (existingTask != null
                && existingTask.getDueDate() != null
                && !existingTask.getDueDate().isBlank()) {
            try {
                dueDatePicker.setValue(LocalDate.parse(existingTask.getDueDate()));
            } catch (DateTimeParseException ignored) {
                dueDatePicker.setValue(null);
            }
        }
        Button clearDateBtn = createSecondaryButton("Clear", () -> dueDatePicker.setValue(null));
        HBox dateRow = new HBox(8, dueDatePicker, clearDateBtn);
        HBox.setHgrow(dueDatePicker, Priority.ALWAYS);

        VBox form =
                new VBox(
                        8,
                        fieldLabel("Title"),
                        nameField,
                        fieldLabel("Description"),
                        descriptionField,
                        fieldLabel("Status"),
                        statusBox,
                        fieldLabel("Due Date (Optional)"),
                        dateRow);

        Button cancelBtn = createSecondaryButton("Cancel", modal::close);
        Button saveBtn =
                createPrimaryButton(
                        "Save",
                        () -> {
                            String dueDate =
                                    dueDatePicker.getValue() == null
                                            ? ""
                                            : dueDatePicker.getValue().toString();
                            result.set(
                                    new TaskDialogResult(
                                            false,
                                            nameField.getText(),
                                            descriptionField.getText(),
                                            statusBox.getValue(),
                                            dueDate));
                            modal.close();
                        });

        HBox actions = new HBox(10);
        actions.setAlignment(Pos.CENTER_RIGHT);
        if (existingTask != null) {
            Button deleteBtn = new Button("Delete");
            deleteBtn.getStyleClass().add("btn-danger-outline");
            deleteBtn.setOnAction(
                    e -> {
                        result.set(new TaskDialogResult(true, null, null, null, null));
                        modal.close();
                    });
            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);
            actions.getChildren().addAll(deleteBtn, spacer, cancelBtn, saveBtn);
        } else {
            actions.getChildren().addAll(cancelBtn, saveBtn);
        }

        VBox card = createModalCard(modal, title, false, form, actions);
        showAndWait(modal, card, 440.0);
        return Optional.ofNullable(result.get());
    }

    private static void showMessageModal(
            Stage owner, String title, String message, boolean isError) {
        Stage modal = createModalStage(owner);
        Label body = new Label(message);
        body.getStyleClass().add("modal-message");
        Button okBtn = createPrimaryButton("OK", modal::close);
        HBox actions = createActionBar(okBtn);
        VBox card = createModalCard(modal, title, isError, body, actions);
        showAndWait(modal, card, DEFAULT_MODAL_WIDTH);
    }

    private static Stage createModalStage(Stage owner) {
        Stage modal = new Stage(StageStyle.TRANSPARENT);
        modal.initModality(Modality.APPLICATION_MODAL);
        if (owner != null) {
            modal.initOwner(owner);
        }
        return modal;
    }

    private static VBox createModalCard(
            Stage modal, String title, boolean isError, javafx.scene.Node body, HBox actions) {
        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add(isError ? "modal-title-error" : "modal-title");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button closeBtn = new Button("×");
        closeBtn.getStyleClass().add("modal-close-btn");
        closeBtn.setOnAction(e -> modal.close());

        HBox header = new HBox(10, titleLabel, spacer, closeBtn);
        header.setAlignment(Pos.CENTER_LEFT);

        VBox card = new VBox(16, header, body, actions);
        card.getStyleClass().add("modal-card");
        enableCardDrag(modal, header);
        return card;
    }

    private static void enableCardDrag(Stage modal, HBox header) {
        final double[] offset = new double[2];
        header.setOnMousePressed(
                e -> {
                    offset[0] = e.getScreenX() - modal.getX();
                    offset[1] = e.getScreenY() - modal.getY();
                });
        header.setOnMouseDragged(
                e -> {
                    modal.setX(e.getScreenX() - offset[0]);
                    modal.setY(e.getScreenY() - offset[1]);
                });
    }

    private static void showAndWait(Stage modal, VBox card, double width) {
        card.setPrefWidth(width);
        card.setMaxWidth(width);
        Scene scene = new Scene(card);
        scene.setFill(Color.TRANSPARENT);
        SceneHelper.applyTheme(scene);
        modal.setScene(scene);
        modal.sizeToScene();
        modal.showAndWait();
    }

    private static Label fieldLabel(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("modal-field-label");
        return label;
    }

    private static Button createPrimaryButton(String text, Runnable action) {
        Button button = new Button(text);
        button.getStyleClass().add("btn-primary");
        button.setOnAction(e -> action.run());
        return button;
    }

    private static Button createSecondaryButton(String text, Runnable action) {
        Button button = new Button(text);
        button.getStyleClass().add("btn-secondary");
        button.setOnAction(e -> action.run());
        return button;
    }

    private static HBox createActionBar(Button... buttons) {
        HBox bar = new HBox(10, buttons);
        bar.setAlignment(Pos.CENTER_RIGHT);
        return bar;
    }
}
