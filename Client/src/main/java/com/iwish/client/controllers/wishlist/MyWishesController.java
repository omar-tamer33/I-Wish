package com.iwish.client.controllers.wishlist;

import com.iwish.client.utils.AlertHelper;
import com.iwish.client.App;
import com.iwish.client.controllers.components.EditWishController;
import com.iwish.client.controllers.components.ListDialog;
import com.iwish.client.controllers.components.WishCardController;
import com.iwish.client.controllers.components.WishDetailsController;
import com.iwish.client.services.ListService;
import com.iwish.client.services.WishService;
import com.iwish.client.utils.DialogHelper;
import com.iwish.client.utils.ListDialogs;
import com.iwish.client.utils.Money;
import dto.response.EditWishResponse;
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
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBase;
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
    private static final String WISH_DETAILS_FXML = "/views/components/wishDetails.fxml";
    private static final String EDIT_WISH_FXML = "/views/components/editWish.fxml";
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
    private Runnable onOpenCatalog;
    
    @FXML
    private void initialize() {
        wishesPane.prefWrapLengthProperty().bind(scrollPane.widthProperty().subtract(64));
        wishesPane.getChildren().clear();  
        wishesPane.managedProperty().bind(wishesPane.visibleProperty());
        emptyState.managedProperty().bind(emptyState.visibleProperty());

        listCombo.valueProperty().addListener((obs, oldList, newList) -> showSelectedList());
        showSelectedList();
        loadLists(-1);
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
    
    private void showError(String title, String message) {
        if (scrollPane.getScene() != null) {
            AlertHelper.error(window(), title, message);
        }
    }
    
    private void showWishesError(String text) {
        Label message = new Label(text);
        message.getStyleClass().addAll("empty-state", "muted-text");
        wishesPane.getChildren().setAll(message);
        setEmpty(false);
        showError("Wishes not loaded", text);
    }
    
    private void viewWish(Wish wish) {
        WishList list = listCombo.getValue();
        String eyebrow = list == null ? "MY WISH LIST" : list.getName().toUpperCase();
        DialogHelper.<WishDetailsController>show(WISH_DETAILS_FXML, window(),
                c -> c.setData(eyebrow, wish, () -> editWish(wish)));
    }
    
    private void setEmpty(boolean empty) {
        emptyState.setVisible(empty);
        wishesPane.setVisible(!empty);
    }
    
    private void showSummary(double funded, double total, int wishCount) {
        double fraction = total <= 0 ? 0 : Math.min(funded / total, 1.0);
        progressArc.setLength(-360.0 * fraction);   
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
    
    public void setOnOpenCatalog(Runnable onOpenCatalog) {
        this.onOpenCatalog = onOpenCatalog;
    }

    @FXML
    private void handleAddWish() {
        openCatalog();
    }

    @FXML
    private void handleBrowseCatalog() {
        openCatalog();
    }

    private ButtonBase findButton(Node node, String text) {
        if (node instanceof ButtonBase button && button.getText() != null
                && button.getText().trim().equals(text)) {
            return button;
        }
        if (node instanceof Parent parent) {
            for (Node child : parent.getChildrenUnmodifiable()) {
                ButtonBase found = findButton(child, text);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }
    
    private void openCatalog() {
        ButtonBase tab = findButton(scrollPane.getScene().getRoot(), "Gift catalog");
        if (tab != null) {
            tab.fire();
        } else {
            System.out.println("Could not find the Gift catalog tab.");
        }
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
    
    private long findListId(String name, long fallback) {
        for (WishList l : lists) {
            if (l.getName().equals(name)) {
                return l.getId();
            }
        }
        return fallback;
    }
    
    private void editWish(Wish wish) {
        WishList current = listCombo.getValue();
        if (current == null) {
            return;
        }
        long currentId = current.getId();
        List<String> names = new ArrayList<>();
        for (WishList l : lists) {
            names.add(l.getName());
        }
        DialogHelper.<EditWishController>show(EDIT_WISH_FXML, window(), c ->
                c.setData(wish.getName(), names, current.getName(), wish.getFunded(),
                        (newName, listName) -> {
                            long targetId = findListId(listName, currentId);
                            sendWishChange(() -> wishService.updateWish(
                                    wish.getId(), newName, targetId), c, currentId);
                        },
                        () -> sendWishChange(() -> wishService.removeWish(wish.getId()),
                                c, currentId)));
    }
    
    private interface WishCall {
        EditWishResponse run() throws Exception;
    }
    
    private void loadLists(long selectId) {
        Thread thread = new Thread(() -> {
            try {
                ListResponse response = listService.getLists();
                Platform.runLater(() -> {
                    if (response.isSuccess()) {
                        showLists(response.getLists(), selectId);
                    } else {
                        listTitleLabel.setText(response.getMessage());
                        showError("Lists not loaded", response.getMessage());
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
                Platform.runLater(() -> {
                    listTitleLabel.setText("Could not load your lists.");
                    showError("Connection error", "Could not load your lists.");
                });
            }
        });
        thread.setDaemon(true);
        thread.start();
    }
    
    private void sendWishChange(WishCall call, ListDialog dialog, long listId) {
        dialog.setBusy(true);
        Thread thread = new Thread(() -> {
            try {
                EditWishResponse response = call.run();
                Platform.runLater(() -> {
                    if (response.isSuccess()) {
                        dialog.close();
                        loadLists(listId);
                        App.showToast("Your wishes were updated.", true);
                    } else {
                        dialog.setBusy(false);
                        dialog.showError(response.getMessage());
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
                Platform.runLater(() -> {
                    dialog.setBusy(false);
                    dialog.showError("Could not reach the server.");
                });
            }
        });
        thread.setDaemon(true);
        thread.start();
    }
}