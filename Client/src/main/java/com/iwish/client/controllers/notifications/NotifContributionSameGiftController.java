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
import javafx.scene.control.ProgressBar;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class NotifContributionSameGiftController {
    @FXML private ImageView contributionGiftImage;
    @FXML private Label contributionGiftTitle;
    @FXML private Label contributionGiftCaption;
    @FXML private ProgressBar contributionProgress;
    @FXML private Label contributionAmount;
    @FXML private Label contributionPercentage;

    private Long itemId;

    public void setData(NotificationDTO dto) {
        itemId = dto.getWishlistItemId();
        contributionGiftTitle.setText(dto.getGiftName());
        contributionGiftCaption.setText(dto.getActorName() + " contributed!");
        contributionProgress.setProgress(dto.getProgress() / 100.0);
        contributionAmount.setText(dto.getFundedAmount().stripTrailingZeros().toPlainString()
                + " " + dto.getCurrency() + " funded");
        contributionPercentage.setText(dto.getProgress() + "%");
        if (dto.getGiftImageUrl() != null && !dto.getGiftImageUrl().isBlank()) {
            contributionGiftImage.setImage(new Image(dto.getGiftImageUrl(), true));
        }
    }

    @FXML
    private void onViewWish() {
        System.out.println("Open wish " + itemId); // navigation comes later
    }
}