package com.iwish.client.controllers.components;

import com.iwish.client.utils.AlertHelper;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.Locale;
import java.util.function.BiConsumer;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;

/**
 *
 * @author Hany
 */
public class BirthdaySettingsController implements ListDialog {

    @FXML
    private Button closeButton;
    @FXML
    private ComboBox<Month> monthCombo;
    @FXML
    private TextField dayField;
    @FXML
    private Label errorLabel;
    @FXML
    private Button clearButton;
    @FXML
    private Button cancelButton;
    @FXML
    private Button saveButton;

    private BiConsumer<Integer, Integer> onSave;
    private Runnable onClear;
    private boolean hasBirthday = false;

    @FXML
    private void initialize() {
        errorLabel.managedProperty().bind(errorLabel.visibleProperty());
        errorLabel.setVisible(false);

        monthCombo.getItems().setAll(Month.values());
        monthCombo.setConverter(new StringConverter<Month>() {
            @Override
            public String toString(Month month) {
                return month == null ? "" : month.getDisplayName(TextStyle.FULL, Locale.US);
            }

            @Override
            public Month fromString(String text) {
                return null;  
            }
        });

        dayField.textProperty().addListener((obs, oldText, newText) -> clearError());
        monthCombo.valueProperty().addListener((obs, oldValue, newValue) -> clearError());
    }

    public void setData(Integer month, Integer day,
                        BiConsumer<Integer, Integer> onSave, Runnable onClear) {
        this.onSave = onSave;
        this.onClear = onClear;
        hasBirthday = month != null && day != null;
        if (hasBirthday) {
            monthCombo.setValue(Month.of(month));
            dayField.setText(String.valueOf(day));
        }
        clearButton.setDisable(!hasBirthday);
    }

    @FXML
    private void handleSave() {
        Month month = monthCombo.getValue();
        String text = dayField.getText() == null ? "" : dayField.getText().trim();
        if (month == null || !text.matches("\\d{1,2}")) {
            showError("Choose a month and enter a day.");
            return;
        }
        int day = Integer.parseInt(text);
        if (day < 1 || day > month.maxLength()) {
            showError("That day doesn't exist in this month.");
            return;
        }
        onSave.accept(month.getValue(), day);
    }

    @FXML
    private void handleClear() {
        AlertHelper.confirm(clearButton.getScene().getWindow(),
                "Clear your birthday?", "Your month and day will be removed.",
                "Clear", onClear);
    }

    @FXML
    private void handleClose() {
        close();
    }

    @Override
    public void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        if (!dayField.getStyleClass().contains("input-error")) {
            dayField.getStyleClass().add("input-error");
        }
    }

    private void clearError() {
        errorLabel.setVisible(false);
        dayField.getStyleClass().remove("input-error");
    }

    @Override
    public void setBusy(boolean busy) {
        monthCombo.setDisable(busy);
        dayField.setDisable(busy);
        saveButton.setDisable(busy);
        cancelButton.setDisable(busy);
        closeButton.setDisable(busy);
        clearButton.setDisable(busy || !hasBirthday);
    }

    @Override
    public void close() {
        dayField.getScene().getWindow().hide();
    }
}