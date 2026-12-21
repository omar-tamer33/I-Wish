/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.iwish.client.controllers.chat;

import com.iwish.client.services.ChatClientService;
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
    
    public void setFriend(FriendDTO friend) {
        this.friend = friend;

        friendNameLabel.setText(friend.getFullName());

        String avatarUrl = friend.getAvatarUrl();

        if (avatarUrl != null && !avatarUrl.isBlank()) {
            friendImage.setImage(new Image(avatarUrl, true));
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
       sendButton.setOnAction(event -> sendMessage());
    }    
    
}
