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


import dto.response.NotificationDTO;
import java.io.IOException;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class NotifMyGiftCompletedController {
    private static final String VIDEO_FXML = "/views/notifications/components/GiftVideo.fxml";

    @FXML private ImageView myCompletedGiftImage;
    @FXML private Label myCompletedGiftTitle;
    @FXML private Label myCompletedGiftCaption;

    private NotificationDTO data;

    public void setData(NotificationDTO dto) {
        this.data = dto;
        myCompletedGiftTitle.setText("Your " + dto.getGiftName() + " is 100% funded!");
        myCompletedGiftCaption.setText("Gifted by " + dto.getContributors());
        if (dto.getGiftImageUrl() != null && !dto.getGiftImageUrl().isBlank()) {
            myCompletedGiftImage.setImage(new Image(dto.getGiftImageUrl(), true));
        }
    }

    @FXML
    private void onWatchMyGiftVideo() {
        if (data.getVideoUrl() == null || data.getVideoUrl().isBlank()) {
            new Alert(Alert.AlertType.INFORMATION, "No gift video yet.").show();
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(VIDEO_FXML));
            Parent root = loader.load();
            GiftVideoController video = loader.getController();

            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root));
            stage.setOnHidden(e -> video.stopVideo());
            video.setData(data.getGiftName(), data.getContributors(), data.getVideoUrl());
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Could not open the video screen.").show();
        }
    }
}