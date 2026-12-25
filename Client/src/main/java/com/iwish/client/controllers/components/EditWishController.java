/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.client.controllers.components;

import com.iwish.client.utils.AlertHelper;
import com.iwish.client.utils.Money;
import java.util.List;
import java.util.function.BiConsumer;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

/**
 *
 * @author Hany
 */
public class EditWishController implements ListDialog {
    @FXML
    private Button closeButton;
    @FXML
    private TextField nameField;
    @FXML
    private Label errorLabel;
    @FXML
    private ComboBox<String> listCombo;
    @FXML
    private Label contributionsLabel;
    @FXML
    private Button removeButton;
    @FXML
    private Button cancelButton;
    @FXML
    private Button saveButton;

    private BiConsumer<String, String> onSave;
    private Runnable onRemove;
    private boolean canRemove = true;
    private boolean removeArmed = false;   // true after the first click on Remove

    @FXML
    private void initialize() {
        errorLabel.managedProperty().bind(errorLabel.visibleProperty());
        errorLabel.setVisible(false);
        nameField.textProperty().addListener((obs, oldText, newText) -> clearError());
    }

    public void setData(String name, List<String> lists, String currentList,
                        double contributed, BiConsumer<String, String> onSave,
                        Runnable onRemove) {
        this.onSave = onSave;
        this.onRemove = onRemove;
        nameField.setText(name);
        listCombo.getItems().setAll(lists);
        listCombo.setValue(currentList);

        canRemove = contributed <= 0;
        removeButton.setDisable(!canRemove);
        if (canRemove) {
            contributionsLabel.setText("No contributions yet ($0).");
        } else {
            contributionsLabel.setText(Money.format(contributed, null)
                    + " contributed. It can't be removed.");
        }
    }

    @FXML
    private void handleSave() {
        String name = nameField.getText() == null ? "" : nameField.getText().trim();
        if (name.isEmpty()) {
            showError("Please enter a wish name.");
            return;
        }
        onSave.accept(name, listCombo.getValue());
    }

    @FXML
    private void handleRemove() {
        AlertHelper.delete(removeButton.getScene().getWindow(),
                "Delete this wish?", "This can't be undone.", onRemove);
    }

    @FXML
    private void handleClose() {
        close();
    }

    @Override
    public void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        if (!nameField.getStyleClass().contains("input-error")) {
            nameField.getStyleClass().add("input-error");
        }
    }

    private void clearError() {
        errorLabel.setVisible(false);
        nameField.getStyleClass().remove("input-error");
    }

    @Override
    public void setBusy(boolean busy) {
        nameField.setDisable(busy);
        listCombo.setDisable(busy);
        saveButton.setDisable(busy);
        cancelButton.setDisable(busy);
        closeButton.setDisable(busy);
        removeButton.setDisable(busy || !canRemove);
        if (!busy) {
            removeArmed = false;
            removeButton.setText("Remove wish");
        }
    }

    @Override
    public void close() {
        nameField.getScene().getWindow().hide();
    }
}
