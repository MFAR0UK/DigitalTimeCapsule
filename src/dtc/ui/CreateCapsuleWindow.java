package dtc.ui;

import dtc.core.CapsuleManager;
import dtc.model.CapsuleDraft;
import dtc.model.CapsuleType;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * The window where the user creates a new capsule.
 *
 * The user writes the title, the type, and the content,
 * and picks the unlock date and time.
 * If the user picks a date only, with no time,
 * the unlock time is 12:00 AM, the start of that day.
 *
 * Before creating, we show a preview.
 * The user reads the preview and confirms,
 * because after creation the capsule can never be edited.
 */
public class CreateCapsuleWindow {

    private final CapsuleManager manager;
    private final Runnable afterCreate; // What to do after creating (refresh the list).

    public CreateCapsuleWindow(CapsuleManager manager, Runnable afterCreate) {
        this.manager = manager;
        this.afterCreate = afterCreate;
    }

    /** Build the window and show it. */
    public void show() {
        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL); // Block the main window until we close.
        stage.setTitle("Create New Capsule");

        Label title = new Label("Create New Capsule");
        title.setStyle(TimeCapsuleApp.TITLE_STYLE + "-fx-font-size: 28px;");
        Label subtitle = new Label("Write it today. It stays locked until its day.");
        subtitle.setStyle(TimeCapsuleApp.SUBTITLE_STYLE);

        TextField titleField = new TextField();
        titleField.setPromptText("Capsule title");
        titleField.setStyle(TimeCapsuleApp.FIELD_STYLE);

        // The type list. FREE_FORM means the user writes a custom type name.
        ComboBox<CapsuleType> typeBox = new ComboBox<>();
        typeBox.getItems().addAll(CapsuleType.values());
        typeBox.setValue(CapsuleType.FUTURE_SELF);
        typeBox.setStyle("-fx-background-color: #e8ddc3; -fx-background-radius: 12; -fx-font-size: 14px;");
        typeBox.setMaxWidth(Double.MAX_VALUE);
        typeBox.setConverter(new javafx.util.StringConverter<>() {
            @Override public String toString(CapsuleType type) {
                return type == null ? "" : type.getDisplayName();
            }
            @Override public CapsuleType fromString(String text) { return null; }
        });

        TextField customTypeField = new TextField();
        customTypeField.setPromptText("Custom type name (only for Free-form)");
        customTypeField.setStyle(TimeCapsuleApp.FIELD_STYLE);
        customTypeField.setDisable(true);
        // Enable the custom name field only when the type is Free-form.
        typeBox.setOnAction(event ->
                customTypeField.setDisable(typeBox.getValue() != CapsuleType.FREE_FORM));

        TextArea contentArea = new TextArea();
        contentArea.setPromptText("Write your message to the future");
        contentArea.setPrefRowCount(7);
        contentArea.setWrapText(true);
        contentArea.setStyle(TimeCapsuleApp.FIELD_STYLE
                + "-fx-control-inner-background: #1b2133;");

        DatePicker datePicker = new DatePicker();
        datePicker.setPromptText("Unlock date");
        datePicker.setStyle("-fx-background-color: #e8ddc3; -fx-background-radius: 12; -fx-font-size: 14px;");
        datePicker.setMaxWidth(Double.MAX_VALUE);

        // Optional time. Empty time means 12:00 AM (start of the day).
        TextField timeField = new TextField();
        timeField.setPromptText("Unlock time HH:mm (optional, empty = 12:00 AM)");
        timeField.setStyle(TimeCapsuleApp.FIELD_STYLE);

        Button cancelButton = new Button("Cancel");
        cancelButton.setStyle(TimeCapsuleApp.GHOST_BUTTON_STYLE);
        cancelButton.setOnAction(event -> stage.close());

        Button previewButton = new Button("Preview and Create");
        previewButton.setStyle(TimeCapsuleApp.GOLD_BUTTON_STYLE);
        HBox.setHgrow(previewButton, Priority.ALWAYS);
        previewButton.setMaxWidth(Double.MAX_VALUE);
        previewButton.setOnAction(event -> {
            // Step 1: read the fields and make a draft.
            CapsuleDraft draft = readDraft(titleField, typeBox, customTypeField,
                    contentArea, datePicker, timeField);
            if (draft == null) {
                return; // readDraft already showed the error.
            }

            // Step 2: check the draft with the core rules.
            String error = draft.validate(manager.now());
            if (error != null) {
                showError(error);
                return;
            }

            // Step 3: show the preview. The user must confirm,
            // because a created capsule can never be edited.
            Alert preview = new Alert(Alert.AlertType.CONFIRMATION);
            preview.setTitle("Preview");
            preview.setHeaderText("Check your capsule before creating it");
            preview.setContentText(draft.toPreviewText());
            TimeCapsuleApp.styleAlert(preview);
            preview.showAndWait().ifPresent(button -> {
                if (button.getButtonData().isDefaultButton()) {
                    // Step 4: the user confirmed, so create the capsule.
                    try {
                        manager.createCapsule(draft);
                        stage.close();
                        afterCreate.run(); // Refresh the main window.
                    } catch (RuntimeException e) {
                        showError(e.getMessage());
                    }
                }
            });
        });

        VBox root = new VBox(10,
                title, subtitle,
                fieldLabel("Title"), titleField,
                fieldLabel("Type"), typeBox, customTypeField,
                fieldLabel("Content"), contentArea,
                fieldLabel("Unlock date"), datePicker,
                fieldLabel("Unlock time"), timeField,
                new HBox(12, cancelButton, previewButton));
        root.setPadding(new Insets(28));
        root.setStyle(TimeCapsuleApp.ROOT_STYLE);

        ScrollPane scrollPane = new ScrollPane(root);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;"
                + "-fx-border-color: transparent;");

        stage.setScene(new Scene(scrollPane, 560, 760));
        stage.setMinWidth(480);
        stage.setMinHeight(620);
        stage.show();
    }

    /** A small gold label above one field. */
    private Label fieldLabel(String text) {
        Label label = new Label(text);
        label.setStyle(TimeCapsuleApp.LABEL_STYLE);
        return label;
    }

    /** Read all the fields and make a draft. Return null if a field is wrong. */
    private CapsuleDraft readDraft(TextField titleField, ComboBox<CapsuleType> typeBox,
                                   TextField customTypeField, TextArea contentArea,
                                   DatePicker datePicker, TextField timeField) {
        LocalDate date = datePicker.getValue();
        if (date == null) {
            showError("Please choose an unlock date.");
            return null;
        }

        // No time written: use 12:00 AM, the start of the day.
        LocalTime time = LocalTime.MIDNIGHT;
        String timeText = timeField.getText();
        if (timeText != null && !timeText.isBlank()) {
            try {
                time = LocalTime.parse(timeText.trim());
            } catch (RuntimeException e) {
                showError("Time must look like HH:mm, for example 14:30.");
                return null;
            }
        }

        return new CapsuleDraft(
                titleField.getText(),
                contentArea.getText(),
                typeBox.getValue(),
                customTypeField.getText(),
                LocalDateTime.of(date, time));
    }

    /** Show a simple error message to the user. */
    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        TimeCapsuleApp.styleAlert(alert);
        alert.showAndWait();
    }
}
