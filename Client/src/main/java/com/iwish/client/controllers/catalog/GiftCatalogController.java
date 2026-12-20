/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.client.controllers.catalog;

import com.iwish.client.services.CatalogService;
import com.iwish.client.utils.DialogHelper;
import com.iwish.client.controllers.components.AddToListController;
import dto.requests.CatalogRequest;
import dto.response.CatalogResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.layout.FlowPane;
import models.CatalogProduct;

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
        // TODO: load the user's real lists from the Server
        List<String> lists = List.of("Christmas wishes", "Birthday", "Someday");

        DialogHelper.<AddToListController>show(
                ADD_TO_LIST_FXML,
                scrollPane.getScene().getWindow(),
                c -> c.setData(product, lists, "Christmas wishes",
                        (p, listName) -> {
                            // TODO: send the "add wish" request to the Server
                            System.out.println("Add " + p.getName() + " to " + listName);
                        }));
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
