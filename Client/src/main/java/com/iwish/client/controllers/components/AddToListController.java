/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.client.controllers.components;

import java.util.List;
import java.util.Locale;
import java.util.function.BiConsumer;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import models.CatalogProduct;

/**
 *
 * @author Hany
 */
public class AddToListController {
    @FXML
    private StackPane thumbBox;
    @FXML
    private ImageView thumbImage;
    @FXML 
    private Label nameLabel, priceLabel;
    @FXML
    private ComboBox<String> listCombo;
    @FXML
    private Button closeButton, cancelButton, confirmButton;
    
    private CatalogProduct product;
    private BiConsumer<CatalogProduct, String> onConfirm;
    
    @FXML
    private void initialize() {
        thumbImage.setFitWidth(48);
        thumbImage.setFitHeight(48);
        thumbImage.setPreserveRatio(false);

        Rectangle clip = new Rectangle(48, 48);
        clip.setArcWidth(12);
        clip.setArcHeight(12);
        thumbBox.setClip(clip);

        closeButton.setOnAction(e -> close());
        cancelButton.setOnAction(e -> close());
        confirmButton.setOnAction(e -> confirm());

        // the button stays disabled until a list is chosen
        confirmButton.disableProperty().bind(listCombo.valueProperty().isNull());
    }
    
    public void setData(CatalogProduct p, List<String> lists, String defaultList,
                        BiConsumer<CatalogProduct, String> onConfirm) {
        this.product = p;
        this.onConfirm = onConfirm;

        nameLabel.setText(p.getName());
        priceLabel.setText(
            p.getCurrent_price() + " " + p.getCurrency()
        );

        String url = p.getImageUrl();
        if (url != null && !url.isBlank()) {
            thumbImage.setImage(new Image(url, 96, 96, false, true, true));
        } else {
            thumbBox.getStyleClass().add("empty-state");
        }

        listCombo.getItems().setAll(lists);
        if (defaultList != null && lists.contains(defaultList)) {
            listCombo.setValue(defaultList);
        } else if (!lists.isEmpty()) {
            listCombo.setValue(lists.get(0));
        }
    }
    
    private void confirm() {
        if (onConfirm != null) {
            onConfirm.accept(product, listCombo.getValue());
        }
        close();
    }

    // 19.5 and "USD" become "19.50 USD"
    private String formatPrice(Double price, String currencyCode) {
        if (price == null) return "";
        String text = String.format(Locale.US, "%.2f", price);
        if (currencyCode != null && !currencyCode.isBlank()) {
            text += " " + currencyCode.trim();
        }
        return text;
    }

    private void close() {
        ((Stage) closeButton.getScene().getWindow()).close();
    }
}
