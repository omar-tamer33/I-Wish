
package com.iwish.client.controllers.profile;

import com.iwish.client.App;
import com.iwish.client.MainLayoutController;
import com.iwish.client.utils.Session;

import dto.response.ProfileResponse;
import models.User;
import network.ClientNetwork;

import java.net.URL;
import java.util.ResourceBundle;
import dto.requests.UpdateProfileRequest;
import dto.response.UpdateProfileResponse;
import java.time.LocalDate;
import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;

import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.ListCell;
import javafx.scene.control.TextField;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class EditProfileController implements Initializable {

    @FXML
    private TextField fullNameField;

    @FXML
    private DatePicker birthdayPicker;

    @FXML
    private ComboBox<String> avatarComboBox;

    private MainLayoutController mainLayoutController;

    // Receive main layout reference
    public void setMainLayoutController(
            MainLayoutController mainLayoutController) {

        this.mainLayoutController = mainLayoutController;
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        configureAvatarComboBox();

        loadProfile();
    }

    // CONFIGURE AVATAR LIST WITH IMAGES
    private void configureAvatarComboBox() {

        avatarComboBox.setItems(
                FXCollections.observableArrayList(
                        "avatar1",
                        "avatar2",
                        "avatar3",
                        "avatar4",
                        "avatar5",
                        "avatar6"
                )
        );

        // Images inside dropdown list
        avatarComboBox.setCellFactory(
                listView -> createAvatarCell()
        );

        // Image of selected avatar
        avatarComboBox.setButtonCell(
                createAvatarCell()
        );
    }

   
private ListCell<String> createAvatarCell() {

    return new ListCell<String>() {

        private final ImageView avatarView = new ImageView();

        {
            avatarView.setFitWidth(55);
            avatarView.setFitHeight(55);
            avatarView.setPreserveRatio(true);
            avatarView.setSmooth(true);
        }

        @Override
        protected void updateItem(String avatarId, boolean empty) {

            super.updateItem(avatarId, empty);

            if (empty || avatarId == null) {

                setText(null);
                setGraphic(null);

            } else {

                String imagePath = getAvatarPath(avatarId);

                URL imageUrl = imagePath == null
                        ? null
                        : getClass().getResource(imagePath);

                if (imageUrl != null) {

                    avatarView.setImage(
                            new Image(
                                    imageUrl.toExternalForm(),
                                    55,
                                    55,
                                    true,
                                    true
                            )
                    );

                    setGraphic(avatarView);

                } else {

                    setGraphic(null);
                    System.err.println(
                            "Avatar image not found: " + imagePath
                    );
                }

                setText(null);
                setContentDisplay(
                        javafx.scene.control.ContentDisplay.GRAPHIC_ONLY
                );

                setPrefHeight(65);
            }
        }
    };
}

    // LOAD CURRENT USER PROFILE
    private void loadProfile() {

        int userId = Session.getCurrentUserId();

        if (userId <= 0) {

            App.showToast(
                    "Please sign in first.",
                    false
            );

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

                App.showToast(
                        response == null
                        ? "Unable to load profile."
                        : response.getMessage(),
                        false
                );

                return;
            }

            displayUser(response.getUser());
        });

        task.setOnFailed(event -> {

            App.showToast(
                    "Failed to load profile.",
                    false
            );

            task.getException().printStackTrace();
        });

        Thread thread = new Thread(task);

        thread.setDaemon(true);
        thread.setName("Edit-Profile-Loading-Thread");

        thread.start();
    }

    private void displayUser(User user) {

        fullNameField.setText(
                user.getFullName() == null
                ? ""
                : user.getFullName()
        );

        birthdayPicker.setValue(user.getBirthDate());

        avatarComboBox.setValue(user.getAvatarId());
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
    private void handleCancel() {

        if (mainLayoutController != null) {

            mainLayoutController.changeScreen(
                    "/views/profile/Profile.fxml"
            );

        } else {

            App.showToast(
                    "Unable to return to profile.",
                    false
            );
        }
    }

   
@FXML
private void handleSave() {

    int userId = Session.getCurrentUserId();

    String fullName = fullNameField.getText();
    LocalDate birthDate = birthdayPicker.getValue();
    String avatarId = avatarComboBox.getValue();

    // Validate full name
    if (fullName == null || fullName.isBlank()) {
        App.showToast("Please enter your full name.", false);
        return;
    }

    fullName = fullName.trim();

    // Validate birthday
    if (birthDate == null) {
        App.showToast("Please select your birthday.", false);
        return;
    }

    // Validate avatar
    if (avatarId == null || avatarId.isBlank()) {
        App.showToast("Please select an avatar.", false);
        return;
    }

    if (userId <= 0 || mainLayoutController == null) {
        App.showToast("Unable to update profile.", false);
        return;
    }

    UpdateProfileRequest request =
            new UpdateProfileRequest(
                    userId,
                    fullName,
                    birthDate,
                    avatarId
            );

    Task<UpdateProfileResponse> task = new Task<>() {

        @Override
        protected UpdateProfileResponse call() throws Exception {
            return new ClientNetwork().updateProfile(request);
        }
    };

    task.setOnSucceeded(event -> {

        UpdateProfileResponse response = task.getValue();

        if (response == null || !response.isSuccess()) {

            App.showToast(
                    response == null
                    ? "Unable to update profile."
                    : response.getMessage(),
                    false
            );

            return;
        }

        App.showToast(
                "Profile updated successfully.",
                true
        );

        // Return to profile and reload updated data
        mainLayoutController.changeScreen(
                "/views/profile/Profile.fxml"
        );
    });

    task.setOnFailed(event -> {

        App.showToast(
                "Failed to update profile.",
                false
        );

        task.getException().printStackTrace();
    });

    Thread thread = new Thread(task);
    thread.setDaemon(true);
    thread.setName("Profile-Update-Thread");
    thread.start();
}

}
