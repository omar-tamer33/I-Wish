/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.iwish.client.controllers.contributions;

import com.iwish.client.utils.contribAmountPicker;
import com.iwish.shared.dto.ContributionItemDTO;
import java.math.BigDecimal;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
/**
 * FXML Controller class
 *
 * @author shima
 */


public class ContSelectedGiftController {
    @FXML private ImageView selectedProductImage;
    @FXML private Label selectedProductName;
    @FXML private Label remainingAmount;
    @FXML private ToggleButton option1Button;
    @FXML private ToggleButton option2Button;
    @FXML private ToggleButton option3Button;
    @FXML private ToggleButton FullButton;
    @FXML private ToggleGroup amountGroup;
    @FXML private TextField customAmount;

    private contribAmountPicker picker;
    private long itemId;

    @FXML
    private void initialize() {
        picker = new contribAmountPicker(option1Button, option2Button, option3Button,
                FullButton, amountGroup, customAmount);
    }

    
    public void setData(ContributionItemDTO dto, Runnable onChange) {
        itemId = dto.getWishlistItemId();
        selectedProductName.setText(dto.getGiftName());
        remainingAmount.setText(contribAmountPicker.format(dto.getRemaining(), dto.getCurrency()) + " remaining");
        if (dto.getImageUrl() != null && !dto.getImageUrl().isBlank()) {
            selectedProductImage.setImage(new Image(dto.getImageUrl(), true));
        }
        picker.setOnChange(onChange);                     
        picker.setRemaining(dto.getRemaining(), dto.getCurrency());
    }

    public long getItemId() { return itemId; }
    public BigDecimal getAmount() { return picker.getAmount(); }
    public boolean isValid() { return picker.isValid(); }

    @FXML private void onPresetSelected() { }              
}