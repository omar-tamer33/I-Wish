package com.iwish.client.controllers.wishlist;

import com.iwish.client.WishCardController;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;

public class MyWishesController implements Initializable {

    @FXML private WishCardController card1Controller;
    @FXML private WishCardController card2Controller;
    @FXML private WishCardController card3Controller;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        card1Controller.setData("Wireless headphones", 199, 75, "In progress", "/images/Wireless headphones.png");
        card2Controller.setData("Instant camera", 129, 0, "New wish", "/images/Instant camera.png");
        card3Controller.setData("Bluetooth speaker", 89, 60, "In progress", "/images/Bluetooth speaker.png");
    }
}