
package com.iwish.client.controllers.wishlist;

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
import java.io.InputStream;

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
  private Runnable onSelectionChanged = () -> {};

  @Override
  public void initialize(URL url, ResourceBundle rb) {
    selectLabel.setOnMouseClicked(e -> setSelected(!selected));
  }

  public void setData(String name, double price, double funded, String imagePath) {
    nameLabel.setText(name);
    priceLabel.setText(String.format("$%.0f", price));
    fundedLabel.setText(String.format("$%.0f funded", funded));
    remainingLabel.setText(String.format("$%.0f remaining", price - funded));
    fundingBar.setProgress(price > 0 ? funded / price : 0);
    InputStream in = getClass().getResourceAsStream(imagePath);
    giftImage.setImage(in == null ? null : new Image(in));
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

  public boolean isSelected() {
    return selected;
  }

  public void setOnSelectionChanged(Runnable action) {
    onSelectionChanged = action;
  }
}
