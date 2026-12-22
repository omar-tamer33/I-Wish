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
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class NotifFriendGiftCompletedController {
    @FXML private ImageView myCompletedGiftImage;   // same id as in this FXML
    @FXML private Label friendCompletedGiftName;
    @FXML private Label friendCompletedGiftTitle;
    @FXML private Label friendCompletedGiftCaption;

    public void setData(NotificationDTO dto) {
        friendCompletedGiftName.setText(dto.getActorName() + "'s gift completed");
        friendCompletedGiftTitle.setText(dto.getGiftName() + " is 100% funded!");
        friendCompletedGiftCaption.setText("Gifted by " + dto.getContributors());
        if (dto.getGiftImageUrl() != null && !dto.getGiftImageUrl().isBlank()) {
            myCompletedGiftImage.setImage(new Image(dto.getGiftImageUrl(), true));
        }
    }
}
