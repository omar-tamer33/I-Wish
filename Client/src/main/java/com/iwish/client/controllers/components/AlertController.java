/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.client.controllers.components;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;

/**
 *
 * @author Hany
 */
public class AlertController {
    public enum Type {
        SUCCESS, ERROR, WARNING, CONFIRM, DELETE
    }
    @FXML
    private Label iconLabel;
    @FXML
    private Label titleLabel;
    @FXML
    private Label messageLabel;
    @FXML
    private Button closeButton;
    @FXML
    private Button cancelButton;
    @FXML
    private Button okButton;
    private Runnable onConfirm;
    
    private void setIcon(String symbol, String styleClass) {
        iconLabel.setText(symbol);
        iconLabel.getStyleClass().add(styleClass);
    }
    public void setData(Type type, String title, String message,
                        String okText, Runnable onConfirm) {
        this.onConfirm = onConfirm;
        titleLabel.setText(title);
        messageLabel.setText(message);
        okButton.setText(okText);

        if (type == Type.SUCCESS) {
            setIcon("✓", "status-funded");
        } else if (type == Type.ERROR) {
            setIcon("✕", "status-declined");
        } else if (type == Type.WARNING) {
            setIcon("!", "status-pending");
        } else if (type == Type.CONFIRM) {
            setIcon("?", "status-new");
        } else {
            setIcon("!", "status-declined");
            okButton.getStyleClass().remove("primary-button");
            okButton.getStyleClass().add("danger-button");
        }
        boolean hasChoice = type == Type.CONFIRM || type == Type.DELETE;
        cancelButton.setVisible(hasChoice);
        cancelButton.setManaged(hasChoice);
    }
    
    @FXML
    private void handleOk() {
        close();
        if (onConfirm != null) {
            onConfirm.run();
        }
    }

    @FXML
    private void handleClose() {
        close();
    }

    private void close() {
        Stage stage = (Stage) okButton.getScene().getWindow();
        stage.close();
    }
}
