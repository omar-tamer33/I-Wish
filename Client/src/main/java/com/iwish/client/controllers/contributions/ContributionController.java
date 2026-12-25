/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.iwish.client.controllers.contributions;

import com.iwish.client.services.ContributionService;
import com.iwish.client.utils.AlertHelper;
import com.iwish.client.utils.contribAmountPicker;
import com.iwish.client.utils.contribAsync;
import com.iwish.client.utils.contribVideoPicker;
import com.iwish.shared.dto.ContributionItemDTO;
import java.io.File;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
/**
 * FXML Controller class
 *
 * @author shima
 */
public class ContributionController {
    @FXML private ImageView contributeProductImage;
    @FXML private Label contributeFriendName;
    @FXML private Label contributeProductName;
    @FXML private Label productPrice;
    @FXML private Label remainigPrice;                 
    @FXML private ToggleButton option1Button;
    @FXML private ToggleButton option2Button;
    @FXML private ToggleButton option3Button;
    @FXML private ToggleButton FullremainingButton;
    @FXML private ToggleGroup amountGroup;
    @FXML private TextField customAmount;
    @FXML private Label customContributionCaption;
    @FXML private Label yourContribution;
    @FXML private RadioButton defaultVideoRadio;       
    @FXML private Button confirmButton;                

    private final ContributionService service = new ContributionService();
    private contribAmountPicker picker;
    private ContributionItemDTO item;
    private File chosenVideo;                          
    private String defaultCaption = "";
    private Runnable onDone = () -> { };

    @FXML
    private void initialize() {
        picker = new contribAmountPicker(option1Button, option2Button, option3Button,
                FullremainingButton, amountGroup, customAmount);
        picker.setOnChange(this::refresh);
        confirmButton.setDisable(true);
    }

    
    public void setOnDone(Runnable onDone) { this.onDone = onDone; }

    
    public void setItemId(long itemId) {
        contribAsync.run(() -> service.getItems(List.of(itemId)), items -> {
            if (items.isEmpty()) { showMessage("Gift not found."); return; }
            show(items.get(0));
        }, this::showError);
    }

    private void show(ContributionItemDTO dto) {
        item = dto;
        contributeFriendName.setText("Contribute to " + dto.getOwnerName());
        contributeProductName.setText(dto.getGiftName());
        productPrice.setText("Price " + contribAmountPicker.format(dto.getTargetPrice(), dto.getCurrency()) + " - ");
        remainigPrice.setText(contribAmountPicker.format(dto.getRemaining(), dto.getCurrency()) + " remaining balance");
        defaultCaption = "Must be positive and at most "
                + contribAmountPicker.format(dto.getRemaining(), dto.getCurrency()) + " to prevent overfunding.";
        if (dto.getImageUrl() != null && !dto.getImageUrl().isBlank()) {
            contributeProductImage.setImage(new Image(dto.getImageUrl(), true));
        }
        picker.setRemaining(dto.getRemaining(), dto.getCurrency());
    }

    
    private void refresh() {
        if (item == null) return;
        yourContribution.setText(contribAmountPicker.format(picker.getAmount(), item.getCurrency()));
        boolean hasError = picker.getError() != null;
        customContributionCaption.setText(hasError ? picker.getError() : defaultCaption);
        customContributionCaption.getStyleClass().remove("error-text");
        if (hasError) customContributionCaption.getStyleClass().add("error-text");
        confirmButton.setDisable(!picker.isValid());
    }

    @FXML
    private void OnConfirmContribution() {
        if (item == null || !picker.isValid()) return;
        confirmButton.setDisable(true);
        Map<Long, BigDecimal> amounts = new HashMap<>();
        amounts.put(item.getWishlistItemId(), picker.getAmount());
        contribAsync.run(() -> service.contribute(amounts, chosenVideo), message -> {
            showMessage("Thank you! Your contribution was saved.");
            onDone.run();
            close();
        }, e -> {
            showError(e);
            refresh();
        });
    }

    @FXML
    private void OnUploadNewVideo() {
        File file = contribVideoPicker.choose(customAmount.getScene().getWindow());
        if (file == null) return;
        chosenVideo = file;
        defaultVideoRadio.setText("Custom: " + file.getName());
        defaultVideoRadio.setSelected(true);
    }

    @FXML
    private void OndefaultVideo() {
        chosenVideo = null;
        defaultVideoRadio.setText("Use default video");
        defaultVideoRadio.setSelected(true);
    }

    @FXML private void onPresetSelected() { }          
    @FXML private void OnClose() { close(); }
    @FXML private void OnCancelButton() { close(); }

    private void close() {
        ((Stage) customAmount.getScene().getWindow()).close();
    }

    private void showMessage(String text) {
        AlertHelper.warning(customAmount.getScene().getWindow(), "Contribution", text);
    }

    private void showError(Throwable e) {
        e.printStackTrace();
        String message = e.getMessage() == null ? "Please try again." : e.getMessage();
        AlertHelper.error(customAmount.getScene().getWindow(), "Something went wrong", message);
    }
}