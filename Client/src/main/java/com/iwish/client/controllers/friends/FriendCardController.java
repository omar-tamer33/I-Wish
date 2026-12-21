
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.iwish.client.controllers.friends;

import com.iwish.shared.dto.FriendDTO;
import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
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

    public void setData(FriendDTO friend) {

        this.friend = friend;

        friendNameLabel.setText(friend.getFullName());

        if (friend.getBirthDate() != null) {
            DateTimeFormatter formatter =
                    DateTimeFormatter.ofPattern("MMM d", Locale.ENGLISH);

            birthdayLabel.setText(
                    friend.getBirthDate().format(formatter)
            );
        } else {
            birthdayLabel.setText("");
        }

        String avatarId = friend.getAvatarId();

        String imagePath = getAvatarPath(avatarId);

        if (imagePath == null) {

            avatarCircle.setFill(Color.web("#D5E8DF"));

        } else {

            URL imageURL = getClass().getResource(imagePath);

            if (imageURL != null) {

                Image image = new Image(imageURL.toExternalForm());

                avatarCircle.setFill(new ImagePattern(image));

            } else {

                avatarCircle.setFill(Color.web("#D5E8DF"));

                System.err.println("Avatar image not found: " + imagePath);
            }
        }
    }

    private String getAvatarPath(String avatarId) {

        if (avatarId == null) {
            return null;
        }

        switch (avatarId) {

            case "avatar1":
                return "/images/Avatars/peeps-avatar-alpha (4).png";

            case "avatar2":
                return "/images/Avatars/Gemini_Generated_Image_vyar1qvyar1qvyar (3).png";

            case "avatar3":
                return "/images/Avatars/Gemini_Generated_Image_vyar1qvyar1qvyar (1).png";

            case "avatar4":
                return "/images/Avatars/Gemini_Generated_Image_vyar1qvyar1qvyar (2).png";

            case "avatar5":
                return "/images/Avatars/Gemini_Generated_Image_vyar1qvyar1qvyar.png";

            case "avatar6":
                return "/images/Avatars/jonna-1796810988624.png";

            default:
                return null;
        }
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }

}
