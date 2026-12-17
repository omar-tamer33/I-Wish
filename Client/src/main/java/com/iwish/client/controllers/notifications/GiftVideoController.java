/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.iwish.client.controllers.notifications;



/**
 * FXML Controller class
 *
 * @author shima
 */


import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;
import javafx.stage.Stage;

public class GiftVideoController {
    @FXML private Label giftContributers;      // spelled as in your FXML
    @FXML private Label completedGiftTitle;
    @FXML private MediaView GiftVideo;

    private MediaPlayer player;

    public void setData(String giftName, String contributors, String videoUrl) {
        completedGiftTitle.setText(giftName);
        giftContributers.setText("From " + contributors);
        player = new MediaPlayer(new Media(videoUrl));
        GiftVideo.setMediaPlayer(player);
        player.play();
    }

    public void stopVideo() {
        if (player != null) player.dispose();
    }

    @FXML
    private void onClose() {
        ((Stage) GiftVideo.getScene().getWindow()).close();
    }
}