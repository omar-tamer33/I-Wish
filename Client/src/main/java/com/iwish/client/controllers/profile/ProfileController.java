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

        loadAvatar(user.getAvatarUrl());
    }

    private void loadAvatar(String avatarUrl) {

        if (avatarUrl == null || avatarUrl.isBlank()) {
            avatarImage.setImage(null);
            return;
        }

        URL imageUrl = getClass().getResource(avatarUrl);

        if (imageUrl == null) {
            avatarImage.setImage(null);
            System.err.println("Avatar image not found: " + avatarUrl);
            return;
        }

        avatarImage.setImage(
                new Image(imageUrl.toExternalForm(), true)
        );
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
}