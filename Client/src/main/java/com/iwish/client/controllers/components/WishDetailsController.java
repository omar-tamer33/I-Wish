/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.client.controllers.components;

import com.iwish.client.utils.Money;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Rectangle;
import models.Wish;

/**
 *
 * @author Hany
 */
public class WishDetailsController {
    @FXML
    private Label eyebrowLabel;
    @FXML
    private Label titleLabel;
    @FXML
    private Button closeButton;
    @FXML
    private StackPane imageBox;
    @FXML
    private ImageView itemImage;
    @FXML
    private Label priceLabel;
    @FXML
    private Label fundedLabel;
    @FXML
    private Label remainingLabel;
    @FXML
    private ProgressBar progressBar;
    @FXML
    private Button editButton;
    @FXML
    private Button backButton;
    private Runnable onEdit;
    
    @FXML
    private void initialize() {
        // rounded corners for the picture
        Rectangle clip = new Rectangle();
        clip.setArcWidth(24);
        clip.setArcHeight(24);
        clip.widthProperty().bind(imageBox.widthProperty());
        clip.heightProperty().bind(imageBox.heightProperty());
        imageBox.setClip(clip);
        itemImage.fitWidthProperty().bind(imageBox.widthProperty());
    }

    public void setData(String eyebrow, Wish wish, Runnable onEdit) {
        this.onEdit = onEdit;
        eyebrowLabel.setText(eyebrow);
        titleLabel.setText(wish.getName());

        Double target = wish.getTargetPrice();
        double funded = wish.getFunded();
        priceLabel.setText(Money.format(target, wish.getCurrency()));
        fundedLabel.setText(Money.format(funded, wish.getCurrency()) + " funded");

        double fraction = 0;
        if (target != null && target > 0) {
            fraction = Math.min(funded / target, 1.0);
            double remaining = Math.max(target - funded, 0);
            remainingLabel.setText(remaining == 0
                    ? "Fully funded"
                    : Money.format(remaining, wish.getCurrency()) + " to go");
        } else {
            remainingLabel.setText("No target price");
        }
        progressBar.setProgress(fraction);

        showImage(wish.getImageUrl());
    }

    private void showImage(String url) {
        itemImage.setImage(null);
        if (url == null || url.isBlank()) {
            showNoImage();
            return;
        }
        try {
            Image image = new Image(url, true);   // loads in the background
            image.errorProperty().addListener((obs, wasError, isError) -> {
                if (isError) {
                    showNoImage();
                }
            });
            itemImage.setImage(image);
        } catch (IllegalArgumentException e) {
            showNoImage();
        }
    }

    private void showNoImage() {
        itemImage.setImage(null);
        if (!imageBox.getStyleClass().contains("empty-state")) {
            imageBox.getStyleClass().add("empty-state");
        }
    }

    @FXML
    private void handleClose() {
        close();
    }

    @FXML
    private void handleEdit() {
        close();
        if (onEdit != null) {
            onEdit.run();
        }
    }

    private void close() {
        titleLabel.getScene().getWindow().hide();
    }
}
