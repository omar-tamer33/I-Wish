package com.iwish.client.controllers.friends;

import com.iwish.client.controllers.wishlist.FriendGiftCardController;
import com.iwish.client.services.ListService;
import com.iwish.client.services.WishService;
import com.iwish.client.utils.AlertHelper;
import com.iwish.client.utils.ContributionLauncher;
import com.iwish.client.utils.Money;
import com.iwish.shared.dto.FriendDTO;
import dto.response.GetWishesResponse;
import dto.response.ListResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.shape.Arc;
import javafx.stage.Window;
import java.util.function.Consumer;
import models.Wish;
import models.WishList;

public class FriendWishesController {

    private static final String CARD_FXML = "/views/wishlist/FriendGiftCard.fxml";

    @FXML private FlowPane wishesPane;
    @FXML private ComboBox<WishList> listCombo;
    @FXML private Label friendTitleLabel, privacyNoteLabel, selectionChip;
    @FXML private Label percentLabel, groupFundedLabel, groupOfLabel;
    @FXML private Arc progressArc;
    @FXML private Button contributeSelectedButton;
    private Consumer<Long> onSecretChat = id -> {};

    public void setOnSecretChat(Consumer<Long> action) {
        onSecretChat = action;
    }

    private final List<FriendGiftCardController> cards = new ArrayList<>();
    private final ListService listService = new ListService();
    private final WishService wishService = new WishService();
    private FriendDTO friend;

    public void setFriend(FriendDTO friend) {
        this.friend = friend;
        friendTitleLabel.setText(friend.getFullName() + "’s wish list");
        privacyNoteLabel.setText(friend.getFullName()
                + " cannot see contributions or secret planning rooms.");
        listCombo.setOnAction(e -> loadWishes());
        contributeSelectedButton.setOnAction(e -> onContributeToSelected());
        showWishes(new ArrayList<>());
        loadLists();
    }

    private void loadLists() {
        Thread thread = new Thread(() -> {
            try {
                ListResponse response = listService.getLists(friend.getId());
                Platform.runLater(() -> {
                    if (!response.isSuccess()) {
                        privacyNoteLabel.setText(response.getMessage());
                        return;
                    }
                    listCombo.getItems().setAll(response.getLists());
                    if (listCombo.getItems().isEmpty()) {
                        privacyNoteLabel.setText(friend.getFullName() + " has no wish lists yet.");
                    } else {
                        listCombo.getSelectionModel().selectFirst();
                        loadWishes();
                    }
                });
            } catch (IOException | ClassNotFoundException ex) {
                ex.printStackTrace();
                Platform.runLater(() -> showError("Could not load the wish lists."));
            }
        });
        thread.setDaemon(true);
        thread.start();
    }

    private void loadWishes() {
        WishList list = listCombo.getValue();
        if (list == null) {
            return;
        }
        showWishes(new ArrayList<>());
        Thread thread = new Thread(() -> {
            try {
                GetWishesResponse response = wishService.getWishes(friend.getId(), list.getId());
                Platform.runLater(() -> {
                    // ignore an old answer if another list was picked
                    if (listCombo.getValue() == list && response.isSuccess()) {
                        showWishes(response.getWishes());
                    }
                });
            } catch (IOException | ClassNotFoundException ex) {
                ex.printStackTrace();
                Platform.runLater(() -> showError("Could not load the wishes."));
            }
        });
        thread.setDaemon(true);
        thread.start();
    }

    private void showWishes(List<Wish> wishes) {
        wishesPane.getChildren().clear();
        cards.clear();
        double funded = 0;
        double total = 0;
        for (Wish wish : wishes) {
            funded += wish.getFunded();
            if (wish.getTargetPrice() != null) {
                total += wish.getTargetPrice();
            }
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource(CARD_FXML));
                wishesPane.getChildren().add(loader.load());
                FriendGiftCardController card = loader.getController();
                card.setData(wish);
                card.setOnSelectionChanged(this::updateSelection);
                card.setOnContribute(id -> openContribution(id));
                card.setOnSecretChat(onSecretChat);
                cards.add(card);
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }
        double fraction = total > 0 ? Math.min(funded / total, 1) : 0;
        progressArc.setLength(-360 * fraction);
        percentLabel.setText(String.format("%.0f%%", fraction * 100));
        groupFundedLabel.setText(Money.format(funded, null));
        groupOfLabel.setText("of " + Money.format(total, null) + " across " + wishes.size() + " wishes");
        updateSelection();
    }

    private void openContribution(long wishId) {
        List<Long> ids = new ArrayList<>();
        ids.add(wishId);
        openContribution(ids);
    }

    private void onContributeToSelected() {
        List<Long> ids = new ArrayList<>();
        for (FriendGiftCardController card : cards) {
            if (card.isSelected()) {
                ids.add(card.getWishId());
            }
        }
        if (!ids.isEmpty()) {
            openContribution(ids);
        }
    }

    private void openContribution(List<Long> ids) {
        try {
            Window owner = wishesPane.getScene().getWindow();
            if (ids.size() == 1) {
                ContributionLauncher.openSingle(ids.get(0), owner, this::loadWishes);
            } else {
                ContributionLauncher.openMulti(ids, owner, this::loadWishes);
            }
        } catch (IOException e) {
            e.printStackTrace();
            showError("Could not open the contribution window.");
        }
    }

    private void showError(String message) {
        if (wishesPane.getScene() != null) {
            AlertHelper.error(wishesPane.getScene().getWindow(),
                    "Something went wrong", message);
        }
    }

    private void updateSelection() {
        int count = 0;
        for (FriendGiftCardController card : cards) {
            if (card.isSelected()) {
                count++;
            }
        }
        selectionChip.setText(count + " selected for group gift");
        contributeSelectedButton.setText("Contribute to selected (" + count + ")");
        contributeSelectedButton.setDisable(count == 0);
    }
}