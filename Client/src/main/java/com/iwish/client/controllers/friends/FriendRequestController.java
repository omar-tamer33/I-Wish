/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.iwish.client.controllers.friends;

import com.iwish.client.services.FriendService;
import com.iwish.client.utils.AlertHelper;
import com.iwish.shared.dto.FriendRequestActionResponse;
import dto.response.CancelFriendRequestResponse;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * FXML Controller class
 *
 * @author OMAR
 */
public class FriendRequestController implements Initializable {

    @FXML
    private Button acceptBtn;

    @FXML
    private Button declineBtn;

    private final FriendService friendService = new FriendService();

    private int requestId;
    private Runnable onCancelled;
    private Runnable onAccepted;
    private Runnable onDeclined;

    public void setOutgoingRequest(int requestId, String email, Runnable onCancelled) {
        this.requestId = requestId;
        this.onCancelled = onCancelled;

        HBox buttonContainer = (HBox) acceptBtn.getParent();
        HBox card = (HBox) buttonContainer.getParent();
        VBox details = (VBox) card.getChildren().get(0);

        Label nameLabel = (Label) details.getChildren().get(0);
        Label emailLabel = (Label) details.getChildren().get(1);

        nameLabel.setText("Outgoing request");
        emailLabel.setText(email);

        acceptBtn.setText("Pending");
        acceptBtn.setDisable(true);
        acceptBtn.setPrefWidth(85);
        acceptBtn.setMinWidth(85);

        acceptBtn.getStyleClass().remove("accept-btn");

        if (!acceptBtn.getStyleClass().contains("pending-badge")) {
            acceptBtn.getStyleClass().add("pending-badge");
        }

        declineBtn.setText("Cancel");
        declineBtn.setDisable(false);
        declineBtn.setOnAction(event -> cancelRequest());
    }

    public void setIncomingRequest(int requestId, String fullName, String email, Runnable onAccepted, Runnable onDeclined) {
        this.requestId = requestId;
        this.onAccepted = onAccepted;
        this.onDeclined = onDeclined;

        HBox buttonContainer = (HBox) acceptBtn.getParent();
        HBox card = (HBox) buttonContainer.getParent();
        VBox details = (VBox) card.getChildren().get(0);
        Label nameLabel = (Label) details.getChildren().get(0);
        Label emailLabel = (Label) details.getChildren().get(1);
        nameLabel.setText(fullName);
        emailLabel.setText(email);

        acceptBtn.setText("Accept");
        acceptBtn.setDisable(false);
        acceptBtn.getStyleClass().remove("pending-badge");

        if (!acceptBtn.getStyleClass().contains("accept-btn")) {
            acceptBtn.getStyleClass().add("accept-btn");
        }

        declineBtn.setText("Decline");
        declineBtn.setDisable(false);
        acceptBtn.setOnAction(event -> acceptRequest());
        declineBtn.setOnAction(event -> declineRequest());
    }

    private void cancelRequest() {
        declineBtn.setDisable(true);

        Task<CancelFriendRequestResponse> task = new Task<>() {
            @Override
            protected CancelFriendRequestResponse call() throws Exception {
                return friendService.cancelOutgoingRequest(requestId);
            }
        };

        task.setOnSucceeded(event -> {
            CancelFriendRequestResponse response = task.getValue();

            if (response.isSuccess()) {
                if (onCancelled != null) {
                    onCancelled.run();
                }
            } else {
                declineBtn.setDisable(false);
                showWarning("Cancel Request", response.getMessage());
            }
        });

        task.setOnFailed(event -> {
            declineBtn.setDisable(false);
            showError("Connection Error", "Could not cancel friend request.");
            task.getException().printStackTrace();
        });

        new Thread(task).start();
    }

    private void acceptRequest() {

        acceptBtn.setDisable(true);
        declineBtn.setDisable(true);

        Task<FriendRequestActionResponse> task = new Task<>() {
            @Override
            protected FriendRequestActionResponse call() throws Exception {
                return friendService.acceptIncomingRequest(requestId);
            }
        };

        task.setOnSucceeded(event -> {
            FriendRequestActionResponse response = task.getValue();

            if (response.isSuccess()) {
                if (onAccepted != null) {
                    onAccepted.run();
                }
            } else {
                acceptBtn.setDisable(false);
                declineBtn.setDisable(false);
                showWarning("Accept Request", response.getMessage());
            }
        });

        task.setOnFailed(event -> {
            acceptBtn.setDisable(false);
            declineBtn.setDisable(false);
            showError("Connection Error", "Could not accept friend request.");
            task.getException().printStackTrace();
        });

        new Thread(task).start();
    }

    private void declineRequest() {

        acceptBtn.setDisable(true);
        declineBtn.setDisable(true);

        Task<FriendRequestActionResponse> task = new Task<>() {
            @Override
            protected FriendRequestActionResponse call() throws Exception {
                return friendService.declineIncomingRequest(requestId);
            }
        };

        task.setOnSucceeded(event -> {
            FriendRequestActionResponse response = task.getValue();

            if (response.isSuccess()) {
                if (onDeclined != null) {
                    onDeclined.run();
                }
            } else {
                acceptBtn.setDisable(false);
                declineBtn.setDisable(false);
                showWarning("Decline Request", response.getMessage());
            }
        });

        task.setOnFailed(event -> {
            acceptBtn.setDisable(false);
            declineBtn.setDisable(false);
            showError("Connection Error", "Could not decline friend request.");
            task.getException().printStackTrace();
        });

        new Thread(task).start();
    }

    private void showWarning(String title, String message) {
        if (declineBtn.getScene() != null) {
            AlertHelper.warning(declineBtn.getScene().getWindow(), title, message);
        }
    }

    private void showError(String title, String message) {
        if (declineBtn.getScene() != null) {
            AlertHelper.error(declineBtn.getScene().getWindow(), title, message);
        }
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
    }
}