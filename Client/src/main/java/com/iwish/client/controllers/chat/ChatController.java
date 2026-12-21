
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.iwish.client.controllers.chat;

import com.iwish.client.services.ChatClientService;
import com.iwish.client.services.FriendService;
import com.iwish.client.utils.Session;

import com.iwish.shared.dto.FriendDTO;
import com.iwish.shared.dto.ChatMessageDTO;
import com.iwish.shared.dto.ConversationDTO;
import com.iwish.shared.dto.SecretChatMessageDTO;

import dto.response.SendChatMessageResponse;
import dto.response.SecretChatResponse;

import network.ClientNetwork;

import java.io.IOException;
import java.net.URL;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;

import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.shape.Circle;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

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
    private VBox conversationsContainer;

    @FXML
    private TextField searchField;

    @FXML
    private VBox messagesContainer;

    @FXML
    private TextField messageField;

    @FXML
    private Button sendButton;

    // Direct Chat services
    private final FriendService friendService = new FriendService();

    private final ChatClientService chatClientService =
            new ChatClientService();

    // Secret Chat network
    private final ClientNetwork clientNetwork =
            new ClientNetwork();

    private List<FriendDTO> friends = new ArrayList<>();

    private List<ConversationDTO> secretConversations =
            new ArrayList<>();

    private FriendDTO friend;

    private Long selectedGiftId = null;

    private boolean friendsLoaded = false;

    private boolean secretConversationsLoaded = false;

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        System.out.println("CHAT SCREEN LOADED SUCCESSFULLY");

        if (friendImage != null) {
            Circle clip = new Circle(24, 24, 24);
            friendImage.setClip(clip);
        }

        if (chatTypeLabel != null) {
            chatTypeLabel.setText("Conversations");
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

        searchField.textProperty().addListener(
                (observable, oldValue, newValue)
                        -> filterConversations(newValue)
        );

        loadFriends();
        loadConversations();
    }

    // =========================
    // Direct Chat
    // =========================

    private void loadFriends() {

        Task<List<FriendDTO>> task = new Task<>() {
            @Override
            protected List<FriendDTO> call() throws Exception {
                return friendService.getFriends();
            }
        };

        task.setOnSucceeded(event -> {

            friends = task.getValue() == null
                    ? new ArrayList<>()
                    : task.getValue();

            friendsLoaded = true;

            filterConversations(searchField.getText());
        });

        task.setOnFailed(event -> {

            friendsLoaded = true;

            task.getException().printStackTrace();

            showAlert(
                    Alert.AlertType.ERROR,
                    "Connection Error",
                    "Unable to load friends."
            );

            filterConversations(searchField.getText());
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    public void setFriend(FriendDTO friend) {

        if (friend == null) {
            return;
        }

        this.friend = friend;
        selectedGiftId = null;

        if (chatTypeLabel != null) {
            chatTypeLabel.setText("Direct Chat");
        }

        if (chatTitleLabel != null) {
            chatTitleLabel.setText(friend.getFullName());
        }

        if (chatSubtitleLabel != null) {
            chatSubtitleLabel.setText("Direct conversation");
        }

        String avatarUrl = friend.getAvatarUrl();

        if (friendImage != null) {

            if (avatarUrl != null && !avatarUrl.isBlank()) {
                friendImage.setImage(new Image(avatarUrl, true));
            } else {
                friendImage.setImage(null);
            }
        }

        if (sendButton != null) {
            sendButton.setDisable(false);
        }

        messagesContainer.getChildren().clear();

        loadChatHistory();
    }

    private void loadChatHistory() {

        if (friend == null) {
            return;
        }

        int selectedFriendId = friend.getId();

        Task<List<ChatMessageDTO>> task = new Task<>() {
            @Override
            protected List<ChatMessageDTO> call() throws Exception {
                return chatClientService.getChatHistory(
                        selectedFriendId
                );
            }
        };

        task.setOnSucceeded(event -> {

            if (friend == null
                    || friend.getId() != selectedFriendId) {
                return;
            }

            messagesContainer.getChildren().clear();

            List<ChatMessageDTO> history = task.getValue();

            if (history == null) {
                return;
            }

            for (ChatMessageDTO message : history) {

                LocalTime time =
                        message.getSentAt().toLocalTime();

                addDirectMessage(
                        message.getMessage(),
                        time,
                        message.getSenderId()
                );
            }
        });

        task.setOnFailed(event -> {

            task.getException().printStackTrace();

            showAlert(
                    Alert.AlertType.ERROR,
                    "Chat Error",
                    "Unable to load direct chat history."
            );
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    private void addDirectMessage(
            String text,
            LocalTime time,
            int senderId) {

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/views/components/Message.fxml"
                    )
            );

            Parent message = loader.load();

            MessageController controller =
                    loader.getController();

            String formattedTime = time.format(
                    DateTimeFormatter.ofPattern("hh:mm a")
            );

            boolean isOutgoing =
                    senderId == Session.getCurrentUserId();

            controller.setData(
                    text,
                    formattedTime,
                    isOutgoing
            );

            messagesContainer.getChildren().add(message);

        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    private void sendDirectMessage(String messageText) {

        if (friend == null) {
            return;
        }

        int receiverId = friend.getId();

        sendButton.setDisable(true);

        Task<SendChatMessageResponse> task = new Task<>() {

            @Override
            protected SendChatMessageResponse call() throws Exception {
                return chatClientService.sendMessage(
                        receiverId,
                        messageText
                );
            }
        };

        task.setOnSucceeded(event -> {

            sendButton.setDisable(false);

            SendChatMessageResponse response = task.getValue();

            if (response == null || !response.isSuccess()) {

                messageField.setText(messageText);

                showAlert(
                        Alert.AlertType.ERROR,
                        "Chat Error",
                        response != null
                                ? response.getMessage()
                                : "Message was not sent."
                );

                return;
            }

            messageField.clear();

            if (friend != null
                    && friend.getId() == receiverId) {

                addDirectMessage(
                        messageText,
                        LocalTime.now(),
                        Session.getCurrentUserId()
                );
            }
        });

        task.setOnFailed(event -> {

            sendButton.setDisable(false);

            task.getException().printStackTrace();

            messageField.setText(messageText);

            showAlert(
                    Alert.AlertType.ERROR,
                    "Chat Error",
                    "Unable to send direct message."
            );
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    // =========================
    // Secret Chat
    // =========================

    private void loadConversations() {

        Task<SecretChatResponse> task = new Task<>() {

            @Override
            protected SecretChatResponse call() throws Exception {
                return clientNetwork.getSecretConversations();
            }
        };

        task.setOnSucceeded(event -> {

            SecretChatResponse response = task.getValue();

            secretConversationsLoaded = true;

            if (response == null || !response.isSuccess()) {

                showAlert(
                        Alert.AlertType.ERROR,
                        "Secret Chat Error",
                        response == null
                                ? "Could not load secret conversations."
                                : response.getMessage()
                );

                filterConversations(searchField.getText());
                return;
            }

            secretConversations = response.getConversations() == null
                    ? new ArrayList<>()
                    : response.getConversations();

            filterConversations(searchField.getText());
        });

        task.setOnFailed(event -> {

            secretConversationsLoaded = true;

            task.getException().printStackTrace();

            showAlert(
                    Alert.AlertType.ERROR,
                    "Connection Error",
                    "Unable to load secret conversations."
            );

            filterConversations(searchField.getText());
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    public void setActiveSecretGroup(long giftId) {

        if (giftId <= 0) {
            return;
        }

        selectedGiftId = giftId;
        friend = null;

        if (chatTypeLabel != null) {
            chatTypeLabel.setText("Secret Group");
        }

        if (chatTitleLabel != null) {
            chatTitleLabel.setText("Gift Group #" + giftId);
        }

        if (chatSubtitleLabel != null) {
            chatSubtitleLabel.setText("Secret contributors chat");
        }

        if (friendImage != null) {
            friendImage.setImage(null);
        }

        if (sendButton != null) {
            sendButton.setDisable(false);
        }

        messagesContainer.getChildren().clear();

        loadSecretMessages(giftId);
    }

    private void loadSecretMessages(long giftId) {

        Task<SecretChatResponse> task = new Task<>() {

            @Override
            protected SecretChatResponse call() throws Exception {
                return clientNetwork.getSecretChatMessages(giftId);
            }
        };

        task.setOnSucceeded(event -> {

            if (selectedGiftId == null
                    || selectedGiftId.longValue() != giftId) {
                return;
            }

            SecretChatResponse response = task.getValue();

            if (response == null || !response.isSuccess()) {

                showAlert(
                        Alert.AlertType.ERROR,
                        "Messages Error",
                        response == null
                                ? "Could not load messages."
                                : response.getMessage()
                );

                return;
            }

            messagesContainer.getChildren().clear();

            List<SecretChatMessageDTO> messages =
                    response.getMessages();

            if (messages == null) {
                return;
            }

            for (SecretChatMessageDTO message : messages) {
                addSecretMessage(message);
            }
        });

        task.setOnFailed(event -> {

            task.getException().printStackTrace();

            showAlert(
                    Alert.AlertType.ERROR,
                    "Connection Error",
                    "Unable to load secret chat messages."
            );
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    private void addSecretMessage(SecretChatMessageDTO message) {

        if (message == null) {
            return;
        }

        String senderName =
                message.getSenderId() == Session.getCurrentUserId()
                        ? "You"
                        : message.getSenderName();

        addMessageToScreen(
                message.getMessage(),
                senderName == null ? "User" : senderName
        );
    }

    @FXML
    private void handleSendMessage() {

        String text = messageField.getText();

        if (text == null || text.trim().isEmpty()) {
            return;
        }

        String messageText = text.trim();

        if (friend != null) {
            sendDirectMessage(messageText);
            return;
        }

        if (selectedGiftId != null) {
            sendSecretMessage(selectedGiftId, messageText);
            return;
        }

        showAlert(
                Alert.AlertType.WARNING,
                "No Conversation",
                "Please select a conversation first."
        );
    }

    private void sendSecretMessage(
            long giftId,
            String messageText) {

        if (sendButton != null) {
            sendButton.setDisable(true);
        }

        // Network communication runs outside the JavaFX thread.
        Task<SecretChatResponse> task = new Task<>() {

            @Override
            protected SecretChatResponse call() throws Exception {
                return clientNetwork.sendSecretChatMessage(
                        giftId,
                        messageText
                );
            }
        };

        task.setOnSucceeded(event -> {

            if (sendButton != null) {
                sendButton.setDisable(false);
            }

            SecretChatResponse response = task.getValue();

            if (response == null || !response.isSuccess()) {

                messageField.setText(messageText);

                showAlert(
                        Alert.AlertType.ERROR,
                        "Message Failed",
                        response == null
                                ? "Could not send message."
                                : response.getMessage()
                );

                return;
            }

            messageField.clear();

            if (selectedGiftId != null
                    && selectedGiftId.longValue() == giftId) {

                addMessageToScreen(messageText, "You");
            }
        });

        task.setOnFailed(event -> {

            if (sendButton != null) {
                sendButton.setDisable(false);
            }

            task.getException().printStackTrace();

            messageField.setText(messageText);

            showAlert(
                    Alert.AlertType.ERROR,
                    "Connection Error",
                    "Unable to send secret message."
            );
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    private void addMessageToScreen(
            String message,
            String senderName) {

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

    // =========================
    // Shared Conversations List
    // =========================

    private void filterConversations(String searchText) {

        String query = searchText == null
                ? ""
                : searchText.trim().toLowerCase(Locale.ROOT);

        conversationsContainer.getChildren().clear();

        // Display Direct Chat friends
        for (FriendDTO friendItem : friends) {

            String fullName = friendItem.getFullName();

            if (fullName == null
                    || !fullName.toLowerCase(Locale.ROOT).contains(query)) {
                continue;
            }

            try {

                FXMLLoader loader = new FXMLLoader(
                        getClass().getResource(
                                "/views/components/Conversation.fxml"
                        )
                );

                Parent card = loader.load();

                ConversationController controller =
                        loader.getController();

                controller.setData(friendItem);

                card.setOnMouseClicked(
                        event -> setFriend(friendItem)
                );

                conversationsContainer.getChildren().add(card);

            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }

        // Display Secret Chat groups
        for (ConversationDTO conversation : secretConversations) {

            if (conversation.getGiftId() == null) {
                continue;
            }

            String title = conversation.getTitle();

            if (title == null || title.isBlank()) {
                title = "Secret Group #" + conversation.getGiftId();
            }

            if (!title.toLowerCase(Locale.ROOT).contains(query)) {
                continue;
            }

            Button conversationButton = new Button(title);

            conversationButton.setMaxWidth(Double.MAX_VALUE);

            conversationButton.setStyle(
                    "-fx-background-color: #F2F2F2;"
                    + "-fx-padding: 12;"
                    + "-fx-alignment: CENTER_LEFT;"
                    + "-fx-background-radius: 8;"
            );

            long giftId = conversation.getGiftId();

            conversationButton.setOnAction(
                    event -> setActiveSecretGroup(giftId)
            );

            conversationsContainer.getChildren().add(
                    conversationButton
            );
        }

        if (friendsLoaded && secretConversationsLoaded
                && conversationsContainer.getChildren().isEmpty()) {

            conversationsContainer.getChildren().add(
                    new Label("No matching conversations.")
            );
        }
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
