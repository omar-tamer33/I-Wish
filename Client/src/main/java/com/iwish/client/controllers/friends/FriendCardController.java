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
    
    public void setData(FriendDTO friend){
        this.friend = friend;
        
        friendNameLabel.setText(friend.getFullName());
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM d", Locale.ENGLISH);
        birthdayLabel.setText(friend.getBirthDate().format(formatter));
        String avatarUrl = friend.getAvatarUrl();

        if (avatarUrl == null || avatarUrl.isBlank() || avatarUrl.equals("null")) {
            
            avatarCircle.setFill(Color.web("#D5E8DF"));
        } else {
            Image image = new Image(avatarUrl);

            avatarCircle.setFill(new ImagePattern(image));
        }
    }
    
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }    
    
}
