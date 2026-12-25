/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.client.controllers.components;

import com.iwish.client.utils.AlertHelper;
import java.util.Locale;
import java.util.function.Consumer;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.stage.Stage;

/**
 *
 * @author Hany
 */
public class EditListController implements ListDialog {
    private static final int MAX_LENGTH = 60;
    private static final String DELETE_TEXT = "Delete list";

    @FXML
    private Button closeButton;
    @FXML
    private TextField titleField;
    @FXML
    private Label protectionLabel;
    @FXML
    private Label errorLabel;
    @FXML
    private Button deleteButton;
    @FXML
    private Button cancelButton;
    @FXML
    private Button saveButton;
    
    private String originalTitle = "";
    private boolean canDelete = true;
    private boolean deleteArmed = false;
    private Consumer<String> onSave;
    private Runnable onDelete;
    
    public void setData(String title, int protectedWishes, double protectedTotal,
                        Consumer<String> onSave, Runnable onDelete) {
        this.originalTitle = title == null ? "" : title;
        this.onSave = onSave;
        this.onDelete = onDelete;
        titleField.setText(originalTitle);

        if (protectedWishes > 0) {
            String wishes = protectedWishes == 1 ? "wish has" : "wishes have";
            protectionLabel.setText(String.format(Locale.US,
                    "%d %s contributions (%.2f in total), so this list can't be deleted.",
                    protectedWishes, wishes, protectedTotal));
            canDelete = false;
        } else {
            protectionLabel.setText(
                    "No contributions yet. Deleting the list also deletes its wishes.");
            canDelete = true;
        }
        deleteButton.setDisable(!canDelete);

        Platform.runLater(() -> {
            titleField.requestFocus();
            titleField.selectAll();
        });
    }
    
    @Override
    public void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        if (!titleField.getStyleClass().contains("input-error")) {
            titleField.getStyleClass().add("input-error");
        }
    }

    private void clearError() {
        errorLabel.setVisible(false);
        titleField.getStyleClass().remove("input-error");
    }

    @Override
    public void setBusy(boolean busy) {
        titleField.setDisable(busy);
        saveButton.setDisable(busy);
        cancelButton.setDisable(busy);
        closeButton.setDisable(busy);
        deleteButton.setDisable(busy || !canDelete);
        if (!busy) {
            deleteArmed = false;
            deleteButton.setText(DELETE_TEXT);
        }
    }

    @Override
    public void close() {
        titleField.getScene().getWindow().hide();
    }
    
    @FXML
    private void initialize() {
        errorLabel.managedProperty().bind(errorLabel.visibleProperty());
        errorLabel.setVisible(false);

        titleField.setTextFormatter(new TextFormatter<String>(change ->
                change.getControlNewText().length() <= MAX_LENGTH ? change : null));
        titleField.textProperty().addListener((obs, oldText, newText) -> clearError());
        titleField.setOnAction(e -> handleSave());   
    }
    
    @FXML
    private void handleSave() {
        String name = titleField.getText() == null ? "" : titleField.getText().trim();
        if (name.isEmpty()) {
            showError("Please enter a list name.");
            return;
        }
        if (name.equals(originalTitle)) {
            close();   
            return;
        }
        onSave.accept(name);
    }
    
    @FXML
    private void handleDelete() {
        AlertHelper.delete(deleteButton.getScene().getWindow(),
                "Delete this list?", "This can't be undone.", onDelete);
    }
    
    @FXML
    private void handleClose() {
        close();
    }
}
