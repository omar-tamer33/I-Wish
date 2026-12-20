/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.client.controllers.components;

import java.util.function.Consumer;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

/**
 *
 * @author Hany
 */
public class NewListController implements ListDialog{
    private static final int MAX_LENGTH = 60;

    @FXML
    private Button closeButton;
    @FXML
    private TextField titleField;
    @FXML
    private Label errorLabel;
    @FXML
    private Button cancelButton;
    @FXML
    private Button createButton;
    private Consumer<String> onCreate;
    
    @Override
    public void showError(String message){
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
        createButton.setDisable(busy);
        cancelButton.setDisable(busy);
        closeButton.setDisable(busy);
    }
    @Override
    public void close() {
        titleField.getScene().getWindow().hide();
    }
    
    public void setData(Consumer<String> onCreate) {
        this.onCreate = onCreate;
    }
}
