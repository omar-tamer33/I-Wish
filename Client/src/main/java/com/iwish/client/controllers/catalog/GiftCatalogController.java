/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.client.controllers.catalog;

import com.iwish.client.services.CatalogService;
import com.iwish.client.utils.DialogHelper;
import com.iwish.client.controllers.components.AddToListController;
import com.iwish.client.services.ListService;
import com.iwish.client.services.WishService;
import com.iwish.client.utils.ListDialogs;
import dto.requests.CatalogRequest;
import dto.response.AddWishResponse;
import dto.response.CatalogResponse;
import dto.response.ListResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.layout.FlowPane;
import javafx.stage.Window;
import models.CatalogProduct;
import models.WishList;

/**
 *
 * @author Hany
 */
public class GiftCatalogController {
    private static final String CARD_FXML = "/views/catalog/ProductCard.fxml";
    private static final String ADD_TO_LIST_FXML = "/views/components/addToList.fxml";
    @FXML
    private ScrollPane scrollPane;
    @FXML
    private TextField searchField;
    @FXML
    private TextField priceField;
    @FXML
    private FlowPane productGrid;
    private final CatalogService catalogService = new CatalogService();
    private final ListService listService = new ListService();
    private final WishService wishService = new WishService();
    private List<CatalogProduct> allProducts = new ArrayList<>();
    
    @FXML
    private void initialize(){
        productGrid.setPrefWrapLength(scrollPane.getWidth() - 48);
        //priceField.setTextFormatter(new TextFormatter<String>(change ->
        //        change.getControlNewText()
        //                .matches("\\d{0,7}([.,]\\d{0,2})?") ? change : null));
        searchField.textProperty().addListener(
                (obs, oldText, newText) -> applyFilter(newText));
        priceField.textProperty().addListener(
                (obs, oldText, newText) -> applyFilter(newText));
        loadCatalog();
    }
    
    private void applyFilter(String text){
        String search = searchField.getText() == null
                ? "" : searchField.getText().toLowerCase().trim();
        Double maxPrice = readMaxPrice();
        
        List<CatalogProduct> filtered = new ArrayList<>();
        for(CatalogProduct p: allProducts){
            boolean textOk = search.isEmpty()
                    || matches(p.getName(), search)
                    || matches(p.getDescription(), search)
                    || matches(p.getCategory(), search);
            boolean priceOk = maxPrice == null 
                    || isAtMost(p.getCurrent_price(), maxPrice);
            if(textOk && priceOk){
                filtered.add(p);
            }
        }
        showProducts(filtered);
    }
    
    private Double readMaxPrice(){
        String text = priceField.getText();
        if (text == null || text.isBlank()) {
            return null;
        }
        try{
            return Double.parseDouble(text.trim().replace(',', '.'));
        }catch (NumberFormatException e){
            return null;
        }
    }
    
    private boolean isAtMost(Double price, double max){
        if(price == null){
            return false;
        }
        return Math.round(price * 100) <= Math.round(max * 100);
    }
    
    private boolean matches(String value, String search){
        if(value == null){
            return false;
        }
        return value.toLowerCase().contains(search);
    }
    
    private void showProducts(List<CatalogProduct> products){
        productGrid.getChildren().clear();
        if(products == null || products.isEmpty()){
            return;
        }
        for (CatalogProduct p: products){
                try{
                    FXMLLoader loader = new FXMLLoader(
                            getClass().getResource(CARD_FXML));
                    loader.setControllerFactory(type -> 
                            new ProductCardController(p, this::addToWishList));
                    Node card = loader.load();
                    productGrid.getChildren().add(card);
                }catch (IOException ex){
                    ex.printStackTrace();
                }
            }
    }
    
    private void addToWishList(CatalogProduct product){
        Thread thread = new Thread(() -> {
            try{
                ListResponse response = listService.getLists();
                Platform.runLater(() -> {
                    if(response.isSuccess()){
                        openAddDialog(product, response.getLists());
                    }else{
                        showAlert(Alert.AlertType.WARNING,
                                "Could not load your lists", response.getMessage());
                    }
                });
            }catch (Exception e){
                e.printStackTrace();
                Platform.runLater(() -> showAlert(Alert.AlertType.ERROR,
                        "Could not load your lists", "Could not reach the server."));
            }
        });
        thread.setDaemon(true);
        thread.start();
    }
    
    private Window window() {
        return scrollPane.getScene().getWindow();
    }
    
    private void openAddDialog(CatalogProduct product, List<WishList> lists) {
        if (lists.isEmpty()) {
            // no list yet: create one first, then continue
            ListDialogs.openNewList(window(), fresh -> {
                if (!fresh.isEmpty()) {
                    openAddDialog(product, fresh);
                }
            });
            return;
        }
        List<String> names = new ArrayList<>();
        for (WishList l : lists) {
            names.add(l.getName());
        }
        DialogHelper.<AddToListController>show(
                ADD_TO_LIST_FXML,
                window(),
                c -> c.setData(product, names, names.get(0),
                        (p, listName) -> saveWish(p, findListId(lists, listName), listName)));
    }
    
    private long findListId(List<WishList> lists, String name) {
        for (WishList l : lists) {
            if (l.getName().equalsIgnoreCase(name)) {
                return l.getId();
            }
        }
        return -1;
    }

    private void saveWish(CatalogProduct product, long listId, String listName) {
        Thread thread = new Thread(() -> {
            try {
                AddWishResponse response = wishService.addWish(product.getId(), listId);
                Platform.runLater(() -> {
                    if (response.isSuccess()) {
                        showAlert(Alert.AlertType.INFORMATION, "Added to your list",
                                product.getName() + " was added to " + listName + ".");
                    } else {
                        showAlert(Alert.AlertType.WARNING,
                                "Could not add the wish", response.getMessage());
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
                Platform.runLater(() -> showAlert(Alert.AlertType.ERROR,
                        "Could not add the wish", "Could not reach the server."));
            }
        });
        thread.setDaemon(true);
        thread.start();
    }
    
    private void showAlert(Alert.AlertType type, String title, String text) {
        Alert alert = new Alert(type, text, ButtonType.OK);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.initOwner(window());
        alert.show();
    }
    
    private List<CatalogProduct> fetchProducts() throws Exception{
        CatalogRequest request = new CatalogRequest(null);
        CatalogResponse response = catalogService.getCatalog(request);
        if(!response.isSuccess()){
            throw new Exception(response.getMessage());
        }
        return response.getProducts();
    }
    
    private void loadCatalog(){
        Thread thread = new Thread(() -> {
           try{
                List<CatalogProduct> products = fetchProducts();
                Platform.runLater(() -> {
                    allProducts = products;
                    applyFilter(null);
                });
           }catch (Exception e){
               e.printStackTrace();
               Platform.runLater(() -> showMessage("Could not load the catalog."));
           }
        });
        thread.setDaemon(true);
        thread.start();
    }
    
    private void showMessage(String text){
        Label message = new Label(text);
        message.getStyleClass().addAll("empty-state", "muted-text");
        productGrid.getChildren().setAll(message);
    }
}
