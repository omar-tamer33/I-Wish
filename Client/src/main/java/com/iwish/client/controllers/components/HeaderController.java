
package com.iwish.client.controllers.components;

import com.iwish.client.MainLayoutController;
import com.iwish.client.App;
import com.iwish.client.utils.Session;

import dto.response.ProfileResponse;
import models.User;
import network.ClientNetwork;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.MenuButton;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.Image;
import javafx.scene.paint.ImagePattern;
import javafx.scene.shape.Circle;

public class HeaderController implements Initializable {

    @FXML
    private ToggleGroup navigationGroup;

    @FXML
    private ToggleButton myWishesBtn,
            giftCatalogBtn,
            friendsBtn,
            messagesBtn,
            notificationsBtn;

    @FXML
    private MenuButton profileMenuButton;

    @FXML
    private Circle profileAvatarCircle;

    private MainLayoutController mainLayout;

    public void setMainLayoutController(
            MainLayoutController mainLayout) {
        this.mainLayout = mainLayout;
    }

    public void refreshHeaderProfile() {
        loadHeaderProfile();
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        navigationGroup.selectedToggleProperty().addListener(
                (observable, oldValue, newValue) -> {

                    if (newValue == null) {
                        navigationGroup.selectToggle(oldValue);
                        return;
                    }

                    ToggleButton selectedBtn =
                            (ToggleButton) newValue;

                    switch (selectedBtn.getId()) {

                        case "myWishesBtn":
                            mainLayout.changeScreen(
                                    "/views/wishlist/MyWishes.fxml");
                            break;

                        case "giftCatalogBtn":
                            mainLayout.changeScreen(
                                    "/views/catalog/GiftCatalog.fxml");
                            break;

                        case "friendsBtn":
                            mainLayout.changeScreen(
                                    "/views/friends/Friends.fxml");
                            break;

                        case "messagesBtn":
                            System.out.println("MESSAGES BUTTON CLICKED");
                            System.out.println("MainLayout: " + mainLayout);

                            mainLayout.changeScreen(
                                    "/views/chat/Chat.fxml");
                            break;

                        case "notificationsBtn":
                            mainLayout.changeScreen(
                                    "/views/notifications/notifications.fxml");
                            break;
                    }
                }
        );

        loadHeaderProfile();
    }

    private void loadHeaderProfile() {

        int userId = Session.getCurrentUserId();

        if (userId <= 0) {
            return;
        }

        Task<ProfileResponse> task = new Task<>() {

            @Override
            protected ProfileResponse call() throws Exception {
                return new ClientNetwork().getProfile(userId);
            }
        };

        task.setOnSucceeded(event -> {

            ProfileResponse response = task.getValue();

            if (response == null
                    || !response.isSuccess()
                    || response.getUser() == null) {
                return;
            }

            User user = response.getUser();

            String fullName = user.getFullName();

            if (fullName != null && !fullName.isBlank()) {
                profileMenuButton.setText(fullName);
            }

            loadAvatar(user.getAvatarId());
        });

        task.setOnFailed(event ->
                task.getException().printStackTrace()
        );

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    private void loadAvatar(String avatarId) {

        String imagePath;

        switch (avatarId == null ? "" : avatarId) {

            case "avatar1":
                imagePath = "/images/Avatars/peeps-avatar-alpha (4).png";
                break;

            case "avatar2":
                imagePath = "/images/Avatars/Gemini_Generated_Image_vyar1qvyar1qvyar (3).png";
                break;

            case "avatar3":
                imagePath = "/images/Avatars/Gemini_Generated_Image_vyar1qvyar1qvyar (1).png";
                break;

            case "avatar4":
                imagePath = "/images/Avatars/Gemini_Generated_Image_vyar1qvyar1qvyar (2).png";
                break;

            case "avatar5":
                imagePath = "/images/Avatars/Gemini_Generated_Image_vyar1qvyar1qvyar.png";
                break;

            case "avatar6":
                imagePath = "/images/Avatars/jonna-1796810988624.png";
                break;

            default:
                System.err.println("Unknown avatar ID: " + avatarId);
                return;
        }

        URL imageUrl = getClass().getResource(imagePath);

        if (imageUrl == null) {
            System.err.println("Avatar image not found: " + imagePath);
            return;
        }

        Image image = new Image(
                imageUrl.toExternalForm(),
                80,
                80,
                true,
                true,
                false
        );

        if (image.isError()) {
            System.err.println("Failed to load avatar: " + imagePath);

            if (image.getException() != null) {
                image.getException().printStackTrace();
            }

            return;
        }

        profileAvatarCircle.setFill(new ImagePattern(image));
    }

    @FXML
    private void handleProfile() {

        System.out.println("PROFILE MENU ITEM CLICKED");

        if (mainLayout != null) {
            mainLayout.changeScreen(
                    "/views/profile/Profile.fxml");
        } else {
            System.out.println("MainLayout is NULL!");
        }
    }

    @FXML
    private void handleSignOut() {

        Session.clear();

        try {
            App.setRoot("/views/authentication/SignIn.fxml");

            App.showToast(
                    "You have signed out successfully.",
                    true
            );

        } catch (IOException e) {
            App.showToast("Unable to sign out.", false);
            e.printStackTrace();
        }
    }
}
