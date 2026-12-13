package com.iwish.client;

import java.net.URL;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class WishCardController {

    @FXML private ImageView wishImage;
    @FXML private Label statusBadge, nameLabel, priceLabel, fundedLabel, percentLabel;
    @FXML private ProgressBar progressBar;

    public void setData(String name, int price, int funded, String status, String imagePath) {
        nameLabel.setText(name);
        priceLabel.setText("$" + price);
        fundedLabel.setText("$" + funded + " funded");
        statusBadge.setText(status);

        double p = price == 0 ? 0 : (double) funded / price;
        progressBar.setProgress(p);
        percentLabel.setText(Math.round(p * 100) + "%");

        URL url = getClass().getResource(imagePath);
        if (url != null) {
            wishImage.setImage(new Image(url.toExternalForm()));
        }
    }
}