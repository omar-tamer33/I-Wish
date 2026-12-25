/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.iwish.client.controllers.friends;

import com.iwish.client.services.FriendService;
import com.iwish.shared.dto.FriendDTO;
import dto.response.RemoveFriendResponse;
import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.function.Consumer;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.paint.ImagePattern;
import javafx.scene.shape.Circle;
import com.iwish.client.MainLayoutController;
import com.iwish.client.utils.AlertHelper;
import javafx.stage.Window;

/**
 * FXML Controller class
 *
 * @author OMAR
 */
public class FriendCardController implements Initializable {
    
    @FXML
    private Circle avatarCircle;

    @FXML
    private Label friendNameLabel;

    @FXML
    private Label birthdayLabel;

    @FXML
    private Button wishlistBtn;

    @FXML
    private Button messageBtn;

    @FXML
    private Button removeBtn;

    private FriendDTO friend;

    private Consumer<FriendDTO> onViewWishlist;

    public void setOnViewWishlist(Consumer<FriendDTO> action) {
        onViewWishlist = action;
    }
    
    private MainLayoutController mainLayoutController;
    
    private FriendService friendService = new FriendService();
    
    public void setMainLayoutController(MainLayoutController mainLayoutController) {
        this.mainLayoutController = mainLayoutController;
    }
    
    public void setData(FriendDTO friend){
        this.friend = friend;
        
        friendNameLabel.setText(friend.getFullName());
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM d", Locale.ENGLISH);
        birthdayLabel.setText(friend.getBirthDate() == null
                ? "" : friend.getBirthDate().format(formatter));
        String avatarUrl = friend.getAvatarUrl();

        if (avatarUrl == null || avatarUrl.isBlank() || avatarUrl.equals("null")) {
            
            avatarCircle.setFill(Color.web("#D5E8DF"));
        } else {
    URL imageResource = getClass().getResource(avatarUrl);

    if (imageResource != null) {
        Image image = new Image(imageResource.toExternalForm());
        avatarCircle.setFill(new ImagePattern(image));
    } else {
        System.out.println("Avatar not found: " + avatarUrl);
        avatarCircle.setFill(Color.web("#D5E8DF"));
    }
}
    }
    
    private void removeFriend() {
        Window owner = removeBtn.getScene().getWindow();
        removeBtn.setDisable(true);

        Task<RemoveFriendResponse> task = new Task<>() {
            @Override
            protected RemoveFriendResponse call() throws Exception {
                return friendService.removeFriend(friend.getId());
            }
        };

        task.setOnSucceeded(e -> {
            RemoveFriendResponse response = task.getValue();
            if (response.isSuccess()) {
                removeBtn.getParent().setVisible(false);
                removeBtn.getParent().setManaged(false);
                AlertHelper.success(owner, "Friend removed",
                        friend.getFullName() + " was removed.");
            } else {
                removeBtn.setDisable(false);
                AlertHelper.warning(owner, "Friend not removed", response.getMessage());
            }
        });

        task.setOnFailed(e -> {
            removeBtn.setDisable(false);
            AlertHelper.error(owner, "Connection error",
                    "Could not remove friend. Please try again.");
            task.getException().printStackTrace();
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {

    wishlistBtn.setOnAction(event -> {
        if (onViewWishlist != null) {
            onViewWishlist.accept(friend);
        }
    });

    removeBtn.setOnAction(event -> AlertHelper.remove(
            removeBtn.getScene().getWindow(),
            "Remove friend?",
            friend.getFullName() + " will be removed from your friends.",
            "Remove",
            this::removeFriend));
    
    messageBtn.setOnAction(event -> {
    if (mainLayoutController != null && friend != null) {
        mainLayoutController.openChat(friend);
    }
    });
    }
}