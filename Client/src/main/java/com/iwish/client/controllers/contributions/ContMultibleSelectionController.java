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
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
/**
 * FXML Controller class
 *
 * @author shima
 */


public class ContMultibleSelectionController {
    
    private static final String CARD_FXML = "/views/contributions/contSelectedGift.fxml";

    @FXML private Label FriendName;
    @FXML private Label selectedGiftsCount;
    @FXML private VBox selectedGiftsSpace;             
    @FXML private Label selectedVideo;
    @FXML private Label sharedGiftsCount;
    @FXML private Label totalAmount;
    @FXML private Button confirmButton;                

    private final ContributionService service = new ContributionService();
    private final List<ContSelectedGiftController> cards = new ArrayList<>();
    private File chosenVideo;                         
    private String currency = "USD";
    private Runnable onDone = () -> { };

    @FXML
    private void initialize() {
        confirmButton.setDisable(true);
    }

    
    public void setOnDone(Runnable onDone) { this.onDone = onDone; }

    
    public void setItemIds(List<Long> itemIds) {
        contribAsync.run(() -> service.getItems(itemIds), this::showItems, this::showError);
    }

    private void showItems(List<ContributionItemDTO> all) {
        
        List<ContributionItemDTO> items = all.stream().filter(i -> i.getRemaining().signum() > 0).toList();
        selectedGiftsSpace.getChildren().clear();
        cards.clear();
        if (items.isEmpty()) {
            showMessage("These gifts are already fully funded.");
            return;
        }
        try {
            for (ContributionItemDTO dto : items) {
                FXMLLoader loader = new FXMLLoader(getClass().getResource(CARD_FXML));
                Parent card = loader.load();
                ContSelectedGiftController controller = loader.getController();
                controller.setData(dto, this::recompute);
                cards.add(controller);
                selectedGiftsSpace.getChildren().add(card);
            }
        } catch (IOException | RuntimeException e) {
            showError(e);
            return;
        }
        currency = items.get(0).getCurrency();
        FriendName.setText("GROUP CONTRIBUTION - " + items.get(0).getOwnerName().toUpperCase());
        selectedGiftsCount.setText("Contribute to " + items.size() + " selected gifts");
        sharedGiftsCount.setText("Shared total across " + items.size() + " gifts");
        recompute();
    }

    
    private void recompute() {
        BigDecimal total = BigDecimal.ZERO;
        boolean allValid = !cards.isEmpty();
        for (ContSelectedGiftController card : cards) {
            total = total.add(card.getAmount());
            allValid &= card.isValid();
        }
        totalAmount.setText(contribAmountPicker.format(total, currency));
        confirmButton.setDisable(!allValid);
    }

    @FXML
    private void OnConfirm() {
        if (cards.isEmpty()) return;
        confirmButton.setDisable(true);
        Map<Long, BigDecimal> amounts = new LinkedHashMap<>();
        for (ContSelectedGiftController card : cards) amounts.put(card.getItemId(), card.getAmount());
        contribAsync.run(() -> service.contribute(amounts, chosenVideo), message -> {
            showMessage("Thank you! Your contributions were saved.");
            onDone.run();
            close();
        }, e -> {
            showError(e);
            recompute();
        });
    }

    @FXML
    private void uploadNewVideo() {
        File file = contribVideoPicker.choose(totalAmount.getScene().getWindow());
        if (file == null) return;
        chosenVideo = file;
        selectedVideo.setText(file.getName());
    }

    @FXML private void OnCancel() { close(); }

    private void close() {
        ((Stage) totalAmount.getScene().getWindow()).close();
    }

    private void showMessage(String text) {
        AlertHelper.warning(totalAmount.getScene().getWindow(), "Contribution", text);
    }

    private void showError(Throwable e) {
        e.printStackTrace();
        String message = e.getMessage() == null ? "Please try again." : e.getMessage();
        AlertHelper.error(totalAmount.getScene().getWindow(), "Something went wrong", message);
    }
}
