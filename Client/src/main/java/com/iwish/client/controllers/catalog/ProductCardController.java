/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.client.controllers.catalog;

import java.util.Locale;
import java.util.function.Consumer;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.image.Image;
import models.CatalogProduct;

/**
 *
 * @author Hany
 */
public class ProductCardController {
    @FXML
    private StackPane imageBox;
    @FXML
    private ImageView productImage;
    @FXML
    private Label nameLabel;
    @FXML
    private Label priceLabel;
    @FXML
    private Label descriptionLabel;
    @FXML
    private Button addButton;
    private CatalogProduct product;
    private final Consumer<CatalogProduct> onAdd;

    public ProductCardController(
            CatalogProduct product, Consumer<CatalogProduct> onAdd) {
        this.product = product;
        this.onAdd = onAdd;
    }
    @FXML
    private void initialize(){
        nameLabel.setText(product.getName());
        descriptionLabel.setText(product.getDescription());
        priceLabel.setText(
                formatPrice(product.getCurrent_price(), product.getCurrency()));
        loadImage(product.getImageUrl());
    }
    
    private void loadImage(String url){
        if (url == null || url.isBlank()) {
            showPlaceholder(true);
            return;
        }
        showPlaceholder(false);
        Image image = new Image(url, true);
        image.errorProperty().addListener((obs, old, failed) -> {
            if(failed){
                showPlaceholder(true);
            }
        });
        productImage.setImage(image);
    }
    
    
    private void showPlaceholder(boolean show) {
        if (show) {
            productImage.setImage(null);
            if (!imageBox.getStyleClass().contains("empty-state")) {
                imageBox.getStyleClass().add("empty-state");
            }
        } else {
            imageBox.getStyleClass().remove("empty-state");
        }
    }
    
    private String formatPrice(Double price, String currencyCode){
        if (price == null) {
            return "No price";
        }
        String text = String.format(Locale.US, "%.2f", price);
        if(currencyCode != null && !currencyCode.isBlank()) {
            text += " " + currencyCode.trim();
        }
        return text;
    }
    
    @FXML
    private void handleAddToList(){
        if (onAdd != null) {
            onAdd.accept(product);
        }
    }
}
