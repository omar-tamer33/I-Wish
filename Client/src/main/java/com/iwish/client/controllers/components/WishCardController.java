package com.iwish.client.controllers.components;

import com.iwish.client.utils.Money;
import java.util.function.Consumer;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import models.Wish;

public class WishCardController {

    @FXML
    private ImageView wishImage;
    @FXML
    private Label statusBadge;
    @FXML
    private Button editButton;
    @FXML
    private Label nameLabel;
    @FXML
    private Label priceLabel;
    @FXML
    private ProgressBar progressBar;
    @FXML
    private Label fundedLabel;
    @FXML
    private Label percentLabel;
    @FXML
    private Button viewButton;
    private final Wish wish;
    private final Consumer<Wish> onEdit;
    private final Consumer<Wish> onView;

    public WishCardController(Wish wish, Consumer<Wish> onEdit, Consumer<Wish> onView) {
        this.wish = wish;
        this.onEdit = onEdit;
        this.onView = onView;
    }

    @FXML
    private void initialize() {
        nameLabel.setText(wish.getName());
        priceLabel.setText(Money.format(wish.getTargetPrice(), wish.getCurrency()));

        double fraction = 0;
        Double target = wish.getTargetPrice();
        if (target != null && target > 0) {
            fraction = Math.min(wish.getFunded() / target, 1.0);
        }
        progressBar.setProgress(fraction);
        fundedLabel.setText(Money.format(wish.getFunded(), wish.getCurrency()) + " funded");
        percentLabel.setText(Math.round(fraction * 100) + "%");
        statusBadge.setText(fraction >= 1.0 ? "Funded" : "In progress");

        showImage();
    }

    private void showImage() {
        wishImage.setImage(null);   
        String url = wish.getImageUrl();
        if (url == null || url.isBlank()) {
            return;   
        }
        try {
            Image image = new Image(url, true);  
            image.errorProperty().addListener((obs, wasError, isError) -> {
                if (isError) {
                    wishImage.setImage(null);
                }
            });
            wishImage.setImage(image);
        } catch (IllegalArgumentException e) {
            wishImage.setImage(null);
        }
    }

    @FXML
    private void handleEdit() {
        onEdit.accept(wish);
    }

    @FXML
    private void handleView() {
        onView.accept(wish);
    }
}