package com.iwish.client.controllers.chat;

import com.iwish.client.services.SecretChatService;
import com.iwish.shared.dto.ConversationDTO;
import com.iwish.shared.dto.SecretChatMessageDTO;
import dto.response.SecretChatResponse;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

public class SecretChatController {

    @FXML private VBox conversationsContainer;
    @FXML private VBox messagesContainer;
    @FXML private Label chatTitleLabel;
    @FXML private Label statusLabel;
    @FXML private TextField messageField;
    @FXML private Button sendButton;

    private final SecretChatService service = new SecretChatService();
    private Long giftId;

    @FXML
    public void initialize() {
        run(service::getConversations, this::showConversations);

        Timeline refresh = new Timeline(new KeyFrame(Duration.seconds(3), e -> loadMessages()));
        refresh.setCycleCount(Timeline.INDEFINITE);
        refresh.play();
        // stop refreshing once the user leaves this screen
        messagesContainer.sceneProperty().addListener((o, oldScene, newScene) -> {
            if (newScene == null) refresh.stop();
        });
    }

    private void showConversations(SecretChatResponse response) {
        conversationsContainer.getChildren().clear();
        if (response.getConversations().isEmpty()) {
            conversationsContainer.getChildren().add(new Label("No secret chats yet."));
        }
        for (ConversationDTO conversation : response.getConversations()) {
            Button button = new Button(conversation.getTitle());
            button.setMaxWidth(Double.MAX_VALUE);
            button.setOnAction(e -> {
                giftId = conversation.getGiftId();
                chatTitleLabel.setText(conversation.getTitle());
                messagesContainer.getChildren().clear();
                sendButton.setDisable(false);
                loadMessages();
            });
            conversationsContainer.getChildren().add(button);
        }
    }

    private void loadMessages() {
        if (giftId == null || messagesContainer.getScene() == null) return;
        long selected = giftId;
        run(() -> service.getMessages(selected), response -> {
            if (selected != giftId) return;
            messagesContainer.getChildren().clear();
            for (SecretChatMessageDTO message : response.getMessages()) {
                Label label = new Label(message.getSenderName() + ": " + message.getMessage());
                label.setWrapText(true);
                messagesContainer.getChildren().add(label);
            }
        });
    }

    @FXML
    private void handleSend() {
        String text = messageField.getText().trim();
        if (giftId == null || text.isEmpty()) return;
        long selected = giftId;
        run(() -> service.sendMessage(selected, text), response -> {
            messageField.clear();
            loadMessages();
        });
    }

    private void run(Callable<SecretChatResponse> call, Consumer<SecretChatResponse> onSuccess) {
        Task<SecretChatResponse> task = new Task<>() {
            @Override
            protected SecretChatResponse call() throws Exception {
                return call.call();
            }
        };
        task.setOnSucceeded(e -> {
            statusLabel.setText("");
            onSuccess.accept(task.getValue());
        });
        task.setOnFailed(e -> {
            statusLabel.setText("Error: " + task.getException().getMessage());
            task.getException().printStackTrace();
        });
        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }
}
