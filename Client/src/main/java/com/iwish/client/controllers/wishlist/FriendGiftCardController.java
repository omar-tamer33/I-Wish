package com.iwish.client.controllers.wishlist;

import com.iwish.client.controllers.chat.ChatController;
import java.io.IOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.image.ImageView;
import javafx.scene.image.Image;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import com.iwish.client.utils.Money;
import java.util.function.Consumer;
import models.Wish;

public class FriendGiftCardController implements Initializable {

  @FXML private VBox cardRoot;
  @FXML private Circle selectCircle;
  @FXML private Label checkMark;
  @FXML private Label nameLabel;
  @FXML private ImageView giftImage;
  @FXML private Label selectLabel ;
  @FXML private Label priceLabel;
  @FXML private Label fundedLabel;
  @FXML private Label remainingLabel;
  @FXML private ProgressBar fundingBar;
  @FXML private Button contributeButton;
  @FXML private  Button secretChatButton;
  private boolean selected;
  private long wishId;
  private Consumer<Long> onContribute = id -> {};
  private Runnable onSelectionChanged = () -> {};

  @Override
  public void initialize(URL url, ResourceBundle rb) {
    selectLabel.setOnMouseClicked(e -> setSelected(!selected));
    contributeButton.setOnAction(e -> onContribute.accept(wishId));
    secretChatButton.setOnAction(e -> openSecretChat());
  }

  /** Opens the Messages screen in its own window, on this gift's secret chat. */
  private void openSecretChat() {
    try {
      FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/chat/Chat.fxml"));
      Parent root = loader.load();
      ChatController chat = loader.getController();
      chat.showSecretChatFor(wishId);
      Scene scene = new Scene(root, 900, 600);
      scene.getStylesheets().addAll(secretChatButton.getScene().getStylesheets());
      scene.getStylesheets().addAll(secretChatButton.getScene().getRoot().getStylesheets());
      Stage stage = new Stage();
      stage.initOwner(secretChatButton.getScene().getWindow());
      stage.setTitle("Secret chat");
      stage.setScene(scene);
      stage.setOnHidden(e -> scene.setRoot(new Pane())); // stops the message refresh
      stage.show();
    } catch (IOException ex) {
      ex.printStackTrace();
    }
  }

  public void setData(Wish wish) {
    wishId = wish.getId();
    Double price = wish.getTargetPrice();
    double funded = wish.getFunded();
    String currency = wish.getCurrency();
    boolean full = price != null && funded >= price;

    nameLabel.setText(wish.getName());
    priceLabel.setText(price == null ? "No price" : Money.format(price, currency));
    fundedLabel.setText(Money.format(funded, currency) + " funded");
    remainingLabel.setText(price == null ? ""
        : Money.format(Math.max(price - funded, 0), currency) + " remaining");
    fundingBar.setProgress(price != null && price > 0 ? Math.min(funded / price, 1) : 0);
    contributeButton.setDisable(full);
    selectLabel.setVisible(!full);

    String url = wish.getImageUrl();
    giftImage.setImage(url == null || url.isBlank() ? null : new Image(url, true));
  }

  public void setSelected(boolean value) {
    selected = value;
    selectLabel.setText(value ? "Selected" : "Select");
    selectCircle.setFill(value ? Color.web("#087F35") : Color.WHITE);
    selectCircle.setStroke(Color.web(value ? "#087F35" : "#38594E"));
    checkMark.setVisible(value);
    cardRoot.setStyle(value ? "-fx-border-color: #087F35; -fx-border-width: 2;" : "");
    onSelectionChanged.run();
  }

  public long getWishId() {
    return wishId;
  }

  public void setOnContribute(Consumer<Long> action) {
    onContribute = action;
  }

  public boolean isSelected() {
    return selected;
  }

  public void setOnSelectionChanged(Runnable action) {
    onSelectionChanged = action;
  }
}