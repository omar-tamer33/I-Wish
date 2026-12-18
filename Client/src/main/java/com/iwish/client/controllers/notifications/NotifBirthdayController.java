/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.iwish.client.controllers.notifications;


/**
 * FXML Controller class
 *
 * @author shima
 */


import dto.response.NotifBirthdayDTO;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class NotifBirthdayController {
    @FXML private ImageView friendBirthdatAvatar;   // spelled as in your FXML
    @FXML private Label friendBirthdayName;
    @FXML private Label friendBirthday;

    private int friendId;

    public void setData(NotifBirthdayDTO dto) {
        friendId = dto.getFriendId();
        long days = dto.getDaysLeft();
        String when = days == 0 ? "today!" : days == 1 ? "tomorrow" : "in " + days + " days";
        friendBirthdayName.setText(dto.getFriendName() + "'s birthday is " + when);
        friendBirthday.setText(dto.getDate()
                .format(DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH)).toUpperCase());
        if (dto.getAvatarUrl() != null && !dto.getAvatarUrl().isBlank()) {
            friendBirthdatAvatar.setImage(new Image(dto.getAvatarUrl(), true));
        }
    }

    @FXML
    private void onViewList() {
        System.out.println("Open wishlist of user " + friendId); // navigation comes later
    }
}
