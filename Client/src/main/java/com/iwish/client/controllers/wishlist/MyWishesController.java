package com.iwish.client.controllers.wishlist;

import com.iwish.client.controllers.components.WishCardController;
import com.iwish.client.services.ListService;
import com.iwish.client.services.WishService;
import com.iwish.client.utils.ListDialogs;
import com.iwish.client.utils.Money;
import dto.response.GetWishesResponse;
import dto.response.ListResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Arc;
import javafx.stage.Window;
import models.Wish;
import models.WishList;

public class MyWishesController{

    private static final String WISH_CARD_FXML = "/views/components/WishCard.fxml";
    @FXML
    private ScrollPane scrollPane;
    @FXML
    private Label listTitleLabel;
    @FXML
    private ComboBox<WishList> listCombo;
    @FXML
    private Button editListButton;
    @FXML
    private Button newListButton;
    @FXML
    private Label percentLabel;
    @FXML
    private Arc progressArc;
    @FXML
    private Label totalFundedLabel;
    @FXML
    private Label totalOfLabel;
    @FXML
    private Button addWishButton;
    @FXML
    private FlowPane wishesPane;
    @FXML
    private VBox emptyState;
    @FXML
    private Button browseCatalogButton;
    
    private final ListService listService = new ListService();
    private final WishService wishService = new WishService();
    private List<WishList> lists = new ArrayList<>();
    private long loadingListId = -1;
    
    @FXML
    private void initialize() {
        wishesPane.prefWrapLengthProperty().bind(scrollPane.widthProperty().subtract(64));
        wishesPane.getChildren().clear();  
        wishesPane.managedProperty().bind(wishesPane.visibleProperty());
        emptyState.managedProperty().bind(emptyState.visibleProperty());

        listCombo.valueProperty().addListener((obs, oldList, newList) -> showSelectedList());
        showSelectedList();
        loadLists();
    }
    
    private void loadLists() {
        Thread thread = new Thread(() -> {
            try {
                ListResponse response = listService.getLists();
                Platform.runLater(() -> {
                    if (response.isSuccess()) {
                        showLists(response.getLists(), -1);
                    } else {
                        listTitleLabel.setText(response.getMessage());
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
                Platform.runLater(() -> listTitleLabel.setText("Could not load your lists."));
            }
        });
        thread.setDaemon(true);
        thread.start();
    }
    
    private void showLists(List<WishList> fresh, long selectId) {
        lists = fresh;
        WishList toSelect = null;
        for (WishList l : fresh) {
            if (l.getId() == selectId) {
                toSelect = l;
            }
        }
        if (toSelect == null && !fresh.isEmpty()) {
            toSelect = fresh.get(0);
        }
        listCombo.setValue(null);
        listCombo.getItems().setAll(fresh);
        listCombo.setValue(toSelect);
    }
    
    private void showSelectedList() {
        WishList list = listCombo.getValue();
        boolean hasList = list != null;
        editListButton.setDisable(!hasList);
        addWishButton.setDisable(!hasList);

        if (!hasList) {
            loadingListId = -1;
            listTitleLabel.setText("No lists yet");
            wishesPane.getChildren().clear();
            showSummary(0, 0, 0);
            setEmpty(true);
            return;
        }
        listTitleLabel.setText(list.getName());
        wishesPane.getChildren().clear();
        showSummary(0, 0, 0);
        setEmpty(false);   
        loadWishes(list);
    }
    
    private void loadWishes(WishList list) {
        long listId = list.getId();
        loadingListId = listId;
        Thread thread = new Thread(() -> {
            try {
                GetWishesResponse response = wishService.getWishes(listId);
                Platform.runLater(() -> {
                    if (loadingListId != listId) {
                        return;   // the user switched to another list meanwhile
                    }
                    if (response.isSuccess()) {
                        showWishes(response.getWishes());
                    } else {
                        showWishesError(response.getMessage());
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
                Platform.runLater(() -> {
                    if (loadingListId == listId) {
                        showWishesError("Could not load your wishes.");
                    }
                });
            }
        });
        thread.setDaemon(true);
        thread.start();
    }
    
    private void showWishes(List<Wish> wishes) {
        wishesPane.getChildren().clear();
        double funded = 0;
        double total = 0;
        for (Wish w : wishes) {
            funded += w.getFunded();
            if (w.getTargetPrice() != null) {
                total += w.getTargetPrice();
            }
            addCard(w);
        }
        showSummary(funded, total, wishes.size());
        setEmpty(wishes.isEmpty());
    }
    
    private void addCard(Wish wish) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(WISH_CARD_FXML));
            loader.setControllerFactory(type ->
                    new WishCardController(wish, this::editWish, this::viewWish));
            Node card = loader.load();
            wishesPane.getChildren().add(card);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    private void showWishesError(String text) {
        Label message = new Label(text);
        message.getStyleClass().addAll("empty-state", "muted-text");
        wishesPane.getChildren().setAll(message);
        setEmpty(false);
    }
    
    private void editWish(Wish wish) {
        // TODO: open the "Edit wish" pop-up
        System.out.println("Edit wish " + wish.getName());
    }
    
    private void viewWish(Wish wish) {
        // TODO: open the "Wish detail" pop-up
        System.out.println("View wish " + wish.getName());
    }
    
    private void setEmpty(boolean empty) {
        emptyState.setVisible(empty);
        wishesPane.setVisible(!empty);
    }
    
    private void showSummary(double funded, double total, int wishCount) {
        double fraction = total <= 0 ? 0 : Math.min(funded / total, 1.0);
        progressArc.setLength(-360.0 * fraction);   // minus = clockwise
        percentLabel.setText(Math.round(fraction * 100) + "%");
        totalFundedLabel.setText(money(funded));
        String wishes = wishCount == 1 ? "wish" : "wishes";
        totalOfLabel.setText("of " + money(total) + " across " + wishCount + " " + wishes);
    }
    
    private String money(double value) {
        if (value == Math.floor(value)) {
            return String.format(Locale.US, "$%.0f", value);
        }
        return String.format(Locale.US, "$%.2f", value);
    }
    
    @FXML
    private void handleNewList() {
        ListDialogs.openNewList(window(), fresh -> showLists(fresh, findNewListId(fresh)));
    }

    @FXML
    private void handleEditList() {
        WishList current = listCombo.getValue();
        if (current == null) {
            return;
        }
        long id = current.getId();
        ListDialogs.openEditList(window(), current, fresh -> showLists(fresh, id));
    }

    @FXML
    private void handleAddWish() {
        // TODO: open the "add a wish" flow
    }

    @FXML
    private void handleBrowseCatalog() {
        // TODO: navigate to the gift catalog (top navigation bar comes later)
    }
    
    private Window window() {
        return scrollPane.getScene().getWindow();
    }
    
    private long findNewListId(List<WishList> fresh) {
        for (WishList f : fresh) {
            boolean known = false;
            for (WishList old : lists) {
                if (old.getId() == f.getId()) {
                    known = true;
                }
            }
            if (!known) {
                return f.getId();
            }
        }
        return -1;
    }
}