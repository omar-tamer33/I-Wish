
package com.iwish.client.controllers.profile;

import com.iwish.client.utils.Session;

import dto.response.ProfileResponse;
import models.User;
import network.ClientNetwork;

import java.net.URL;
import java.util.ResourceBundle;

import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;

import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import com.iwish.client.MainLayoutController;
import com.iwish.client.utils.AlertHelper;

public class ProfileController implements Initializable {

    @FXML
    private ImageView avatarImage;

    @FXML
    private Label fullNameLabel;

    @FXML
    private Label emailLabel;

    @FXML
    private Label birthdayLabel;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        loadProfile();
    }

    private void loadProfile() {

        int userId = Session.getCurrentUserId();

        if (userId <= 0) {
            fullNameLabel.setText("Please sign in");
            emailLabel.setText("");
            birthdayLabel.setText("Not available");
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

            if (response == null ||
                    !response.isSuccess() ||
                    response.getUser() == null) {

                fullNameLabel.setText("Profile unavailable");
                emailLabel.setText("");

                birthdayLabel.setText(
                        response == null
                        ? "Unable to load profile."
                        : response.getMessage()
                );

                showError("Profile unavailable", birthdayLabel.getText());
                return;
            }

            displayUser(response.getUser());
        });

        task.setOnFailed(event -> {

            fullNameLabel.setText("Unable to load profile");
            emailLabel.setText("");
            birthdayLabel.setText("Please try again.");

            task.getException().printStackTrace();
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.setName("Profile-Loading-Thread");
        thread.start();
    }

    private void displayUser(User user) {

        String fullName = user.getFullName();

        fullNameLabel.setText(
                fullName == null || fullName.isBlank()
                ? "i-Wish Member"
                : fullName
        );

        emailLabel.setText(
                user.getEmail() == null ? "" : user.getEmail()
        );

        String month = user.getBirthdayMonth();

        if (month == null || month.isBlank()
                || user.getBirthdayDay() <= 0) {

            birthdayLabel.setText("Not provided");

        } else {

            birthdayLabel.setText(
                    month + " " + user.getBirthdayDay()
            );
        }

        loadAvatar(user.getAvatarId());
    }

    private void loadAvatar(String avatarId) {

        String imagePath = getAvatarPath(avatarId);

        if (imagePath == null) {
            avatarImage.setImage(null);
            return;
        }

        URL imageUrl = getClass().getResource(imagePath);

        if (imageUrl == null) {
            avatarImage.setImage(null);
            System.err.println("Avatar image not found: " + imagePath);
            return;
        }

        avatarImage.setImage(
                new Image(imageUrl.toExternalForm(), true)
        );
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

    @FXML
private void handleEditProfile() {

    if (mainLayoutController == null) {
        System.err.println("MainLayoutController is not available.");
        return;
    }

    mainLayoutController.changeScreen(
            "/views/profile/EditProfile.fxml"
    );
}

    
  private MainLayoutController mainLayoutController;

public void setMainLayoutController(
        MainLayoutController mainLayoutController) {

    this.mainLayoutController = mainLayoutController;
}

private void showError(String title, String message) {
        if (fullNameLabel.getScene() != null) {
            AlertHelper.error(fullNameLabel.getScene().getWindow(), title, message);
        }
    }
}
