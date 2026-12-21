/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.client.controllers.catalog;

import dto.requests.CatalogRequest;
import dto.response.CatalogResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import models.CatalogProduct;

/**
 *
 * @author Hany
 */
public class GiftCatalogController {
    private static final String CARD_FXML = "/views/catalog/ProductCard.fxml";
    @FXML
    private ScrollPane scrollPane;
    @FXML
    private TextField searchField;
    @FXML
    private FlowPane productGrid;
    private List<CatalogProduct> allProducts = new ArrayList<>();
    
    @FXML
    private void initialize(){
        productGrid.prefWrapLengthProperty().bind(
                scrollPane.widthProperty().subtract(48));
        searchField.textProperty().addListener(
                (obs, oldText, newText) -> applyFilter(newText));
        loadCatalog();
    }
    
    private void applyFilter(String text){
        if (text == null || text.isBlank()) {
            showProducts(allProducts);
            return;
        }
        String search = text.toLowerCase().trim();
        List<CatalogProduct> filtered = new ArrayList<>();
        for(CatalogProduct p: allProducts){
            if(matches(p.getName(), search) || 
                    matches(p.getDescription(), search) || 
                    matches(p.getCategory(), search)){
                filtered.add(p);
            }
        }
        
        showProducts(filtered);
    }
    
    private boolean matches(String value, String search){
        if(value == null){
            return false;
        }
        return value.toLowerCase().contains(search);
    }
    
    private void showProducts(List<CatalogProduct> products){
        productGrid.getChildren().clear();
        if(products != null || !products.isEmpty()){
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
    }
    
    private void addToWishList(CatalogProduct product){
        
    }
    
    private List<CatalogProduct> fetchProducts() throws Exception{
        CatalogRequest request = new CatalogRequest(null);
        CatalogResponse response = sendCatalogRequest(request);
        if(!response.isSuccess()){
            throw new Exception(response.getMessage());
        }
        return response.getProducts();
    }
    
    private CatalogResponse sendCatalogRequest(CatalogRequest request){
        return CatalogResponse.ok(/*sampleProducts()*/allProducts);
    }
    
    private void loadCatalog(){
        try{
            allProducts = fetchProducts();
            showProducts(allProducts);
        }catch (Exception e){
            e.printStackTrace();
        }
    }
    
    /*private List<CatalogProduct> sampleProducts() {
        List<CatalogProduct> list = new ArrayList<>();
        list.add(sample(1, "Wireless headphones", "Active noise cancellation with brushed aluminum earcups.", 199.0));
        list.add(sample(2, "Instant camera", "Butter-yellow analog instant camera with built-in flash.", 129.0));
        list.add(sample(3, "Bluetooth speaker", "Water-resistant woven fabric speaker with 12-hour battery.", 89.0));
        list.add(sample(4, "Desk lamp", "Brushed champagne brass dome lamp with warm dimmer.", 115.0));
        list.add(sample(5, "Minimalist watch", "Silver case timepiece with forest-green Italian leather strap.", 149.0));
        list.add(sample(6, "Ceramic potted plant", "Lush indoor botanical in a matte cream stoneware planter.", 64.0));
        return list;
    }

    private CatalogProduct sample(long id, String name, String description, double price) {
        CatalogProduct p = new CatalogProduct();
        p.setId(id);
        p.setName(name);
        p.setDescription(description);
        p.setCurrent_price(price);
        p.setCurrency("USD");
        return p;
    }*/
}
