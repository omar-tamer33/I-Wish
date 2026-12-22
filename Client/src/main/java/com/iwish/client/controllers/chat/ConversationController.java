/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.iwish.client.controllers.chat;

import com.iwish.client.services.ChatClientService;
import com.iwish.shared.dto.ChatMessageDTO;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.image.ImageView;
import javafx.scene.control.Label;
import javafx.scene.shape.Circle;
import com.iwish.shared.dto.FriendDTO;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javafx.concurrent.Task;
import javafx.scene.image.Image;
/**
 * FXML Controller class
 *
 * @author OMAR
 */
public class ConversationController implements Initializable {
    
    @FXML
    private ImageView friendImage;

    @FXML
    private Label friendNameLabel;

    @FXML
    private Label lastMessageLabel;

    @FXML
    private Label timeLabel;

    
    private FriendDTO friend;
    
    private final ChatClientService chatClientService = new ChatClientService();
    
    public void setData(FriendDTO friend) {
    this.friend = friend;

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
    loadLastMessage();
}
    
    private void loadLastMessage() {

    Task<List<ChatMessageDTO>> task = new Task<>() {
        @Override
        protected List<ChatMessageDTO> call() throws Exception {
            return chatClientService.getChatHistory(friend.getId());
        }
    };

    task.setOnSucceeded(event -> {
        List<ChatMessageDTO> messages = task.getValue();

        if (messages == null || messages.isEmpty()) {
            lastMessageLabel.setText("No messages yet");
            timeLabel.setText("");
            return;
        }

        ChatMessageDTO lastMessage = messages.get(messages.size() - 1);

        lastMessageLabel.setText(lastMessage.getMessage());

        if (lastMessage.getSentAt() != null) {
            timeLabel.setText(
                lastMessage.getSentAt().format(
                    DateTimeFormatter.ofPattern("h:mm a")
                )
            );
        } else {
            timeLabel.setText("");
        }
    });

    task.setOnFailed(event -> {
        lastMessageLabel.setText("Couldn't load messages");
        timeLabel.setText("");
        task.getException().printStackTrace();
    });

    Thread thread = new Thread(task);
    thread.setDaemon(true);
    thread.start();
}
    
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        Circle clip = new Circle(22, 22, 22);
        friendImage.setClip(clip);    
    
    }    
    
}
