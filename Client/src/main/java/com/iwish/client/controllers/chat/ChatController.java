/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.iwish.client.controllers.chat;

import com.iwish.client.services.ChatClientService;
import com.iwish.client.services.SecretChatService;
import com.iwish.shared.dto.ConversationDTO;
import com.iwish.shared.dto.SecretChatMessageDTO;
import dto.response.SecretChatResponse;
import java.time.Instant;
import java.time.ZoneId;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.image.ImageView;
import javafx.scene.shape.Circle;
import com.iwish.shared.dto.FriendDTO;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import com.iwish.client.services.FriendService;
import com.iwish.client.utils.Session;
import com.iwish.shared.dto.ChatMessageDTO;
import dto.response.SendChatMessageResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import javafx.concurrent.Task;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;



/**
 * FXML Controller class
 *
 * @author OMAR
 */
public class ChatController implements Initializable {
    @FXML
    ImageView friendImage;

    @FXML
    private Label friendNameLabel;
    
    @FXML
    private VBox conversationsContainer;

    @FXML
    private TextField searchField;
    
    @FXML
    private VBox messagesContainer;
    
    @FXML
    private TextField messageInput;

    @FXML
    private javafx.scene.control.Button sendButton;

    private FriendService friendService = new FriendService();
    
    private ChatClientService chatClientService = new ChatClientService();

    private List<FriendDTO> friends = new ArrayList<>();

    private FriendDTO friend;

    @FXML
    private VBox secretContainer;

    private final SecretChatService secretChatService = new SecretChatService();
    private List<ConversationDTO> secretChats = new ArrayList<>();
    private Long secretGiftId; // not null while a secret chat is open
    private int shownSecretMessages = -1;
    private Long requestedGiftId; // gift whose secret chat should open once the list arrives
    
    public void setFriend(FriendDTO friend) {
        this.friend = friend;
        secretGiftId = null;

        friendNameLabel.setText(friend.getFullName());

      String avatarUrl = friend.getAvatarUrl();

if (avatarUrl != null && !avatarUrl.isBlank()
        && !avatarUrl.equals("null")) {

    URL imageResource = getClass().getResource(avatarUrl);

    if (imageResource != null) {
        friendImage.setImage(new Image(imageResource.toExternalForm(), true));
    } else if (avatarUrl.startsWith("http://") || avatarUrl.startsWith("https://")) {
        friendImage.setImage(new Image(avatarUrl, true));
    } else {
        System.out.println("Avatar not found: " + avatarUrl);
        friendImage.setImage(null);
    }

} else {
    friendImage.setImage(null);
}
        loadChatHistory();
    }
    
    private void loadFriends() {
    Task<List<FriendDTO>> task = new Task<>() {
        @Override
        protected List<FriendDTO> call() throws Exception {
            return friendService.getFriends();
        }
    };

    task.setOnSucceeded(event -> {
        friends = task.getValue();
        filterFriends(searchField.getText());
    });

    task.setOnFailed(event -> {
        task.getException().printStackTrace();

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Connection Error");
        alert.setHeaderText("Unable to load conversations");
        alert.setContentText("Please try again.");
        alert.showAndWait();
    });

    Thread thread = new Thread(task);
    thread.setDaemon(true);
    thread.start();
}
    
    private void displayFriends(List<FriendDTO> friends) {
    conversationsContainer.getChildren().clear();

    for (FriendDTO friend : friends) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/views/components/Conversation.fxml"));

            Parent card = loader.load();

            ConversationController controller = loader.getController();
            controller.setData(friend);

            card.setOnMouseClicked(event -> setFriend(friend));

            conversationsContainer.getChildren().add(card);

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}
    
    private void filterFriends(String searchText) {
    String query = searchText == null
            ? ""
            : searchText.trim().toLowerCase();

    List<FriendDTO> filteredFriends = friends.stream()
            .filter(friend -> friend.getFullName() != null
                    && friend.getFullName().toLowerCase().contains(query))
            .collect(Collectors.toList());

    displayFriends(filteredFriends);
}
    
    private void addMessage(String text, LocalTime time, int senderId) {
    try {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/views/components/Message.fxml"));

        Parent message = loader.load();

        MessageController controller = loader.getController();

        String formattedTime = time.format(
                DateTimeFormatter.ofPattern("hh:mm a"));
        
        boolean isOutgoing = senderId == Session.getCurrentUserId();
        controller.setData(text, formattedTime, isOutgoing);

        messagesContainer.getChildren().add(message);

    } catch (IOException ex) {
        ex.printStackTrace();
    }
}
    
    private void loadChatHistory() {

    if (friend == null) {
        return;
    }

    int selectedFriendId = friend.getId();

    Task<List<ChatMessageDTO>> task = new Task<>() {
        @Override
        protected List<ChatMessageDTO> call() throws Exception {
            return chatClientService.getChatHistory(selectedFriendId);
        }
    };

    task.setOnSucceeded(event -> {

        if (friend == null || friend.getId() != selectedFriendId) {
            return;
        }

        messagesContainer.getChildren().clear();

        for (ChatMessageDTO message : task.getValue()) {

            LocalTime time = message.getSentAt().toLocalTime();

            addMessage(message.getMessage(), time, message.getSenderId());
        }
    });

    task.setOnFailed(event -> {
        task.getException().printStackTrace();

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Chat Error");
        alert.setHeaderText("Unable to load chat history");
        alert.setContentText("Please try again.");
        alert.showAndWait();
    });

    Thread thread = new Thread(task);
    thread.setDaemon(true);
    thread.start();
}
    
    private void sendMessage() {
    if (secretGiftId != null) {
        sendSecretMessage();
        return;
    }
    String text = messageInput.getText();

    if (text == null || text.isBlank()) {
        return;
    }

    if (friend == null) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("No Conversation Selected");
        alert.setHeaderText(null);
        alert.setContentText("Please select a friend first.");
        alert.showAndWait();
        return;
    }

    String messageText = text.trim();
    int receiverId = friend.getId();

    sendButton.setDisable(true);

    Task<SendChatMessageResponse> task = new Task<>() {
        @Override
        protected SendChatMessageResponse call() throws Exception {
            return chatClientService.sendMessage(receiverId, messageText);
        }
    };

    task.setOnSucceeded(event -> {
        sendButton.setDisable(false);

        SendChatMessageResponse response = task.getValue();

        if (response == null || !response.isSuccess()) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Chat Error");
            alert.setHeaderText("Message was not sent");
            alert.setContentText(response != null
                    ? response.getMessage()
                    : "Please try again.");
            alert.showAndWait();
            return;
        }

        messageInput.clear();

        if (friend != null && friend.getId() == receiverId) {
            addMessage(messageText, LocalTime.now(), Session.getCurrentUserId());
        }
    });

    task.setOnFailed(event -> {
        sendButton.setDisable(false);

        task.getException().printStackTrace();

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Chat Error");
        alert.setHeaderText("Unable to send message");
        alert.setContentText("Please try again.");
        alert.showAndWait();
    });

    Thread thread = new Thread(task);
    thread.setDaemon(true);
    thread.start();
}
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
       Circle clip = new Circle(24, 24, 24);
       friendImage.setClip(clip);
       
       searchField.textProperty().addListener((observable, oldValue, newValue) -> filterFriends(newValue));
       loadFriends();
       searchField.textProperty().addListener((observable, oldValue, newValue) -> showSecretChats());
       runSecret(secretChatService::getConversations, response -> {
           secretChats = response.getConversations();
           showSecretChats();
           openRequestedSecretChat();
       });
       Timeline refresh = new Timeline(new KeyFrame(Duration.seconds(3), e -> loadSecretMessages()));
       refresh.setCycleCount(Timeline.INDEFINITE);
       refresh.play();
       messagesContainer.sceneProperty().addListener((observable, oldScene, newScene) -> {
           if (newScene == null) refresh.stop();
       });
       sendButton.setOnAction(event -> sendMessage());
    }

    /** Call right after loading the screen. */
    public void showSecretChatFor(long giftId) {
        requestedGiftId = giftId;
    }

    private void openRequestedSecretChat() {
        if (requestedGiftId == null) return;
        for (ConversationDTO chat : secretChats) {
            if (requestedGiftId.equals(chat.getGiftId())) {
                openSecretChat(chat);
                return;
            }
        }
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setHeaderText(null);
        alert.setContentText("Contribute to this gift first to join its secret chat.");
        alert.show();
    }

    private void showSecretChats() {
        String query = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();
        secretContainer.getChildren().clear();
        for (ConversationDTO chat : secretChats) {
            if (!chat.getTitle().toLowerCase().contains(query)) continue;
            javafx.scene.control.Button button = new javafx.scene.control.Button(chat.getTitle());
            button.setMaxWidth(Double.MAX_VALUE);
            button.getStyleClass().add("secondary-button");
            button.setOnAction(event -> openSecretChat(chat));
            secretContainer.getChildren().add(button);
        }
        if (secretContainer.getChildren().isEmpty()) {
            secretContainer.getChildren().add(new Label("No secret chats yet."));
        }
    }

    private void openSecretChat(ConversationDTO chat) {
        friend = null;
        secretGiftId = chat.getGiftId();
        shownSecretMessages = -1;
        friendNameLabel.setText(chat.getTitle());
        friendImage.setImage(null);
        messagesContainer.getChildren().clear();
        loadSecretMessages();
    }

    private void loadSecretMessages() {
        if (secretGiftId == null) return;
        long selected = secretGiftId;
        runSecret(() -> secretChatService.getMessages(selected), response -> {
            List<SecretChatMessageDTO> messages = response.getMessages();
            // skip if the user moved to another chat, or nothing is new
            if (secretGiftId == null || secretGiftId != selected
                    || messages.size() == shownSecretMessages) return;
            shownSecretMessages = messages.size();
            messagesContainer.getChildren().clear();
            for (SecretChatMessageDTO message : messages) {
                boolean mine = message.getSenderId() == Session.getCurrentUserId();
                LocalTime time = Instant.ofEpochMilli(message.getTimestamp())
                        .atZone(ZoneId.systemDefault()).toLocalTime();
                addMessage(mine ? message.getMessage()
                        : message.getSenderName() + ": " + message.getMessage(),
                        time, message.getSenderId());
            }
        });
    }

    private void sendSecretMessage() {
        String text = messageInput.getText();
        if (text == null || text.isBlank()) return;
        long selected = secretGiftId;
        runSecret(() -> secretChatService.sendMessage(selected, text.trim()), response -> {
            messageInput.clear();
            loadSecretMessages();
        });
    }

    private void runSecret(Callable<SecretChatResponse> call, Consumer<SecretChatResponse> onSuccess) {
        Task<SecretChatResponse> task = new Task<>() {
            @Override
            protected SecretChatResponse call() throws Exception {
                return call.call();
            }
        };
        task.setOnSucceeded(event -> onSuccess.accept(task.getValue()));
        task.setOnFailed(event -> task.getException().printStackTrace());
        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }
}
