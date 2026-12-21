package com.iwish.client.controllers.friends;

import com.iwish.client.controllers.wishlist.FriendGiftCardController;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;

public class FriendWishesController implements Initializable {

    private static final String CARD_FXML = "/views/wishlist/FriendGiftCard.fxml";

    @FXML private FlowPane wishesPane;
    @FXML private Label selectionChip;
    @FXML private Button contributeSelectedButton;

    private final List<FriendGiftCardController> cards = new ArrayList<>();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        addCard("Minimalist watch", 149, 45, "/images/Minimalist watch.png");
        addCard("Desk lamp", 115, 74, "/images/Desk lamp.png");
        addCard("Ceramic potted plant", 64, 0, "/images/Ceramic potted plant.png");
        updateSelection();
    }

    private void addCard(String name, double price, double funded, String image) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(CARD_FXML));
            wishesPane.getChildren().add(loader.load());
            FriendGiftCardController card = loader.getController();
            card.setData(name, price, funded, image);
            card.setOnSelectionChanged(this::updateSelection);
            cards.add(card);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private void updateSelection() {
        long count = cards.stream().filter(FriendGiftCardController::isSelected).count();
        selectionChip.setText(count + " selected for group gift");
        contributeSelectedButton.setText("Contribute to selected (" + count + ")");
        contributeSelectedButton.setDisable(count == 0);
    }
}
