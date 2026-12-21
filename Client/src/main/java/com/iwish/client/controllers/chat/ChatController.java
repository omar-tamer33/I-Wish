
package com.iwish.client.controllers.chat;

import java.net.URL;
import java.util.ResourceBundle;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;

import javafx.scene.image.ImageView;
import javafx.scene.shape.Circle;
import javafx.scene.layout.VBox;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import network.ClientNetwork;
import dto.response.SecretChatResponse;

public class ChatController implements Initializable {

    @FXML
    private ImageView friendImage;

    @FXML
    private Label chatTypeLabel;

    @FXML
    private Label chatTitleLabel;

    @FXML
    private Label chatSubtitleLabel;

    @FXML
    private TextField searchField;

    @FXML
    private VBox conversationsContainer;

    @FXML
    private VBox messagesContainer;

    @FXML
    private TextField messageField;

    @FXML
    private Button sendButton;

    private final ClientNetwork clientNetwork =
            new ClientNetwork();

    private Long selectedGiftId = null;

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        System.out.println("CHAT SCREEN LOADED SUCCESSFULLY");

        if (friendImage != null) {
            Circle clip = new Circle(24, 24, 24);
            friendImage.setClip(clip);
        }

        if (chatTitleLabel != null) {
            chatTitleLabel.setText("Select a conversation");
        }

        if (chatSubtitleLabel != null) {
            chatSubtitleLabel.setText("");
        }

        if (messageField != null) {
            messageField.setPromptText("Type a message...");
        }

        if (sendButton != null) {
            sendButton.setDisable(true);
        }
    }

    public void setActiveSecretGroup(long giftId) {

        if (giftId <= 0) {
            return;
        }

        selectedGiftId = giftId;

        if (chatTypeLabel != null) {
            chatTypeLabel.setText("Secret Group");
        }

        if (chatTitleLabel != null) {
            chatTitleLabel.setText("Gift Group #" + giftId);
        }

        if (chatSubtitleLabel != null) {
            chatSubtitleLabel.setText("Secret contributors chat");
        }

        if (sendButton != null) {
            sendButton.setDisable(false);
        }

        if (messagesContainer != null) {
            messagesContainer.getChildren().clear();
        }
    }

    @FXML
    private void handleSendMessage() {

        String message = messageField.getText();

        if (message == null || message.trim().isEmpty()) {
            return;
        }

        if (selectedGiftId == null) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "No Conversation",
                    "Please select a secret group first."
            );

            return;
        }

        long giftId = selectedGiftId;
        String messageToSend = message.trim();

        if (sendButton != null) {
            sendButton.setDisable(true);
        }

        messageField.clear();

        // Network communication runs outside the JavaFX thread.
        Thread sendThread = new Thread(() -> {

            try {

                SecretChatResponse response =
                        clientNetwork.sendSecretChatMessage(
                                giftId,
                                messageToSend
                        );

                Platform.runLater(() -> {

                    if (response.isSuccess()) {

                        addMessageToScreen(
                                messageToSend,
                                "You"
                        );

                    } else {

                        messageField.setText(messageToSend);

                        showAlert(
                                Alert.AlertType.ERROR,
                                "Message Failed",
                                response.getMessage()
                        );
                    }

                    if (sendButton != null) {
                        sendButton.setDisable(false);
                    }
                });

            } catch (Exception e) {

                Platform.runLater(() -> {

                    messageField.setText(messageToSend);

                    showAlert(
                            Alert.AlertType.ERROR,
                            "Connection Error",
                            e.getMessage()
                    );

                    if (sendButton != null) {
                        sendButton.setDisable(false);
                    }
                });
            }

        });

        sendThread.setDaemon(true);
        sendThread.start();
    }

    private void addMessageToScreen(
            String message, String senderName) {

        Label messageLabel = new Label(
                senderName + ": " + message
        );

        messageLabel.setWrapText(true);

        messageLabel.setStyle(
                "-fx-background-color: #D9FDD3;"
                + "-fx-padding: 10;"
                + "-fx-background-radius: 10;"
        );

        messagesContainer.getChildren().add(messageLabel);
    }

    private void showAlert(
            Alert.AlertType type,
            String title,
            String content) {

        Alert alert = new Alert(type);

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);

        alert.show();
    }
}
