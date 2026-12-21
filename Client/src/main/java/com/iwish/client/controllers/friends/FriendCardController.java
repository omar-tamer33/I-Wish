
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.iwish.client.controllers.friends;

import com.iwish.client.MainLayoutController;
import com.iwish.client.services.FriendService;
import com.iwish.shared.dto.FriendDTO;
import dto.response.RemoveFriendResponse;
import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.function.Consumer;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.paint.ImagePattern;
import javafx.scene.shape.Circle;

/**
 * FXML Controller class
 *
 * @author OMAR
 */
public class FriendCardController implements Initializable {

    @FXML
    private Circle avatarCircle;

    @FXML
    private Label friendNameLabel;

    @FXML
    private Label birthdayLabel;

    @FXML
    private Button wishlistBtn;

    @FXML
    private Button messageBtn;

    @FXML
    private Button removeBtn;

    private FriendDTO friend;

    private Consumer<FriendDTO> onViewWishlist;

    private MainLayoutController mainLayoutController;

    private FriendService friendService = new FriendService();

    public void setOnViewWishlist(Consumer<FriendDTO> action) {
        onViewWishlist = action;
    }

    public void setMainLayoutController(
            MainLayoutController mainLayoutController) {
        this.mainLayoutController = mainLayoutController;
    }

    public void setData(FriendDTO friend) {

        this.friend = friend;

        friendNameLabel.setText(friend.getFullName());

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("MMM d", Locale.ENGLISH);

        birthdayLabel.setText(
                friend.getBirthDate() == null
                        ? ""
                        : friend.getBirthDate().format(formatter)
        );

        // Use avatarUrl instead of the old avatarId.
        String avatarUrl = friend.getAvatarUrl();

        if (avatarUrl == null || avatarUrl.isBlank()) {
            avatarCircle.setFill(Color.web("#D5E8DF"));
            return;
        }

        URL imageURL = getClass().getResource(avatarUrl);

        if (imageURL != null) {

            Image image = new Image(imageURL.toExternalForm());
            avatarCircle.setFill(new ImagePattern(image));

        } else {

            avatarCircle.setFill(Color.web("#D5E8DF"));

            System.err.println("Avatar image not found: " + avatarUrl);
        }
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        wishlistBtn.setOnAction(event -> {
            if (onViewWishlist != null && friend != null) {
                onViewWishlist.accept(friend);
            }
        });

        removeBtn.setOnAction(event -> {

            if (friend == null) {
                return;
            }

            Task<RemoveFriendResponse> task = new Task<>() {
                @Override
                protected RemoveFriendResponse call() throws Exception {
                    return friendService.removeFriend(friend.getId());
                }
            };

            task.setOnSucceeded(e -> {

                RemoveFriendResponse response = task.getValue();

                Alert alert;

                if (response.isSuccess()) {
                    alert = new Alert(Alert.AlertType.INFORMATION);
                    alert.setTitle("Remove Friend");
                    alert.setHeaderText("Friend removed successfully");

                    removeBtn.getParent().setVisible(false);
                    removeBtn.getParent().setManaged(false);

                } else {
                    alert = new Alert(Alert.AlertType.WARNING);
                    alert.setTitle("Remove Friend");
                    alert.setHeaderText(response.getMessage());
                }

                alert.showAndWait();
            });

            task.setOnFailed(e -> {

                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Connection Error");
                alert.setHeaderText("Could not remove friend");
                alert.setContentText("Please try again.");
                alert.showAndWait();

                task.getException().printStackTrace();
            });

            Thread thread = new Thread(task);
            thread.setDaemon(true);
            thread.start();
        });

        messageBtn.setOnAction(event -> {
            if (mainLayoutController != null && friend != null) {
                mainLayoutController.openChat(friend);
            }
        });
    }
}
