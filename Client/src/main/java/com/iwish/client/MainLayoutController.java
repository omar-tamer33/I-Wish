/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.iwish.client;

import com.iwish.client.controllers.chat.ChatController;
import com.iwish.client.controllers.components.HeaderController;
import com.iwish.client.controllers.friends.FriendWishesController;
import com.iwish.client.controllers.friends.FriendsController;
import com.iwish.client.controllers.profile.EditProfileController;
import com.iwish.client.controllers.profile.ProfileController;
import com.iwish.shared.dto.FriendDTO;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;

/**
 * FXML Controller class
 *
 * @author OMAR
 */
public class MainLayoutController implements Initializable {

   @FXML
   private StackPane rootPane;
   @FXML
   private MediaView backgroundVideo;
   @FXML
   private BorderPane mainLayout;
   @FXML
   private HeaderController headerController;
   
   private MediaPlayer mediaPlayer;
   
   private void playBackground(){
       String path = getClass().getResource("/videos/winter.mp4").toExternalForm();
       Media media = new Media(path);
       mediaPlayer = new MediaPlayer(media);
       backgroundVideo.setMediaPlayer(mediaPlayer);
       mediaPlayer.setCycleCount(MediaPlayer.INDEFINITE);
       mediaPlayer.setMute(true);
       backgroundVideo.fitWidthProperty().bind(rootPane.widthProperty());
       backgroundVideo.fitHeightProperty().bind(rootPane.heightProperty());
       mediaPlayer.play();
   }
   
   public void changeScreen(String path) {

    URL location = getClass().getResource(path);

    if (location == null) {
        System.err.println("Screen not found: " + path);
        return;
    }

    try {

        FXMLLoader loader = new FXMLLoader(location);

        Parent screen = loader.load();

        Object controller = loader.getController();

        if (controller instanceof ProfileController) {

            ((ProfileController) controller)
                    .setMainLayoutController(this);

        } else if (controller instanceof EditProfileController) {

            ((EditProfileController) controller)
                    .setMainLayoutController(this);
        } else if (controller instanceof FriendsController) {
            ((FriendsController) controller).setMainLayoutController(this);
        }

        mainLayout.setCenter(screen);

    } catch (IOException ex) {

        System.getLogger(MainLayoutController.class.getName())
                .log(System.Logger.Level.ERROR, (String) null, ex);
    }
}
   
   public void openChat(FriendDTO friend) {

    try {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/views/chat/Chat.fxml"));

        Parent screen = loader.load();

        ChatController controller = loader.getController();
        controller.setFriend(friend);

        mainLayout.setCenter(screen);

    } catch (IOException ex) {
        ex.printStackTrace();
    }
}

    /** Opens the Messages screen on this gift's secret chat. */
    public void openSecretChat(long giftId) {
        headerController.selectMessages();
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/views/chat/Chat.fxml"));
            Parent screen = loader.load();
            ChatController controller = loader.getController();
            controller.showSecretChatFor(giftId);
            mainLayout.setCenter(screen);
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    public void showFriendWishes(FriendDTO friend) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/views/friends/FriendWishes.fxml"));
            Parent screen = loader.load();
            FriendWishesController controller = loader.getController();
            controller.setFriend(friend);
            controller.setOnSecretChat(this::openSecretChat);
            mainLayout.setCenter(screen);
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        
        headerController.setMainLayoutController(this);
        playBackground();
    }    
    
}
