
package com.iwish.client.controllers.profile;

import com.iwish.client.App;
import com.iwish.client.MainLayoutController;
import com.iwish.client.utils.Session;

import dto.requests.UpdateProfileRequest;
import dto.response.ProfileResponse;
import dto.response.UpdateProfileResponse;

import models.User;
import network.ClientNetwork;

import java.net.URL;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.ResourceBundle;

import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;

import javafx.geometry.Pos;

import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;

public class EditProfileController implements Initializable {

    @FXML
    private TextField fullNameField;

    @FXML
    private DatePicker birthdayPicker;

    @FXML
    private HBox avatarContainer;

    private MainLayoutController mainLayoutController;

    // Stores the currently selected avatar ID.
    private String selectedAvatarId;

    // Stores each avatar's visual container.
    private final Map<String, StackPane> avatarTiles =
            new LinkedHashMap<>();

    public void setMainLayoutController(
            MainLayoutController mainLayoutController) {

        this.mainLayoutController = mainLayoutController;
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        configureAvatars();

        loadProfile();
    }

    // Creates the horizontal avatar choices.
    private void configureAvatars() {

        avatarContainer.getChildren().clear();
        avatarTiles.clear();

        String[] avatarIds = {
            "avatar1",
            "avatar2",
            "avatar3",
            "avatar4",
            "avatar5",
            "avatar6"
        };

        for (String avatarId : avatarIds) {

            String imagePath = getAvatarPath(avatarId);

            URL imageUrl = imagePath == null
                    ? null
                    : getClass().getResource(imagePath);

            if (imageUrl == null) {

                System.err.println(
                        "Avatar image not found: " + imagePath
                );

                continue;
            }

            Image image = new Image(
                    imageUrl.toExternalForm(),
                    42,
                    42,
                    true,
                    true
            );

            if (image.isError()) {

                System.err.println(
                        "Could not load avatar: " + imagePath
                );

                continue;
            }

            ImageView avatarView = new ImageView(image);

            avatarView.setFitWidth(42);
            avatarView.setFitHeight(42);
            avatarView.setPreserveRatio(true);
            avatarView.setSmooth(true);

            StackPane avatarTile = new StackPane(avatarView);

            avatarTile.setAlignment(Pos.CENTER);

            avatarTile.setMinSize(54, 54);
            avatarTile.setPrefSize(54, 54);
            avatarTile.setMaxSize(54, 54);

            avatarTile.setStyle(
                    "-fx-background-color: #F3F7F3;"
                    + "-fx-background-radius: 12;"
                    + "-fx-border-color: #DCE8DE;"
                    + "-fx-border-radius: 12;"
                    + "-fx-border-width: 2;"
                    + "-fx-cursor: hand;"
            );

            // Correct way to attach a Tooltip to a StackPane.
            Tooltip.install(
                    avatarTile,
                    new Tooltip("Choose " + avatarId)
            );

            // Select the avatar when the user clicks it.
            avatarTile.setOnMouseClicked(event -> {
                selectAvatar(avatarId);
            });

            avatarTiles.put(avatarId, avatarTile);

            avatarContainer.getChildren().add(avatarTile);
        }
    }

    // Selects an avatar and highlights it visually.
    private void selectAvatar(String avatarId) {

        if (avatarId == null ||
                !avatarTiles.containsKey(avatarId)) {

            return;
        }

        selectedAvatarId = avatarId;

        for (Map.Entry<String, StackPane> entry
                : avatarTiles.entrySet()) {

            StackPane tile = entry.getValue();

            if (entry.getKey().equals(selectedAvatarId)) {

                tile.setStyle(
                        "-fx-background-color: #EAF2EB;"
                        + "-fx-background-radius: 12;"
                        + "-fx-border-color: #174D3B;"
                        + "-fx-border-radius: 12;"
                        + "-fx-border-width: 3;"
                        + "-fx-cursor: hand;"
                );

            } else {

                tile.setStyle(
                        "-fx-background-color: #F3F7F3;"
                        + "-fx-background-radius: 12;"
                        + "-fx-border-color: #DCE8DE;"
                        + "-fx-border-radius: 12;"
                        + "-fx-border-width: 2;"
                        + "-fx-cursor: hand;"
                );
            }
        }
    }

    // Loads the current user's profile from the server.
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

    // Displays the user's existing profile information.
    private void displayUser(User user) {

        fullNameField.setText(
                user.getFullName() == null
                ? ""
                : user.getFullName()
        );

        birthdayPicker.setValue(user.getBirthDate());

        selectAvatar(user.getAvatarId());
    }

    // Returns the resource path for each avatar ID.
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

    // Returns to the profile screen without saving changes.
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

    // Validates and saves the updated profile.
    @FXML
    private void handleSave() {

        int userId = Session.getCurrentUserId();

        String fullName = fullNameField.getText();

        LocalDate birthDate = birthdayPicker.getValue();

        String avatarId = selectedAvatarId;

        if (fullName == null || fullName.isBlank()) {

            App.showToast(
                    "Please enter your full name.",
                    false
            );

            return;
        }

        fullName = fullName.trim();

        if (birthDate == null) {

            App.showToast(
                    "Please select your birthday.",
                    false
            );

            return;
        }

        if (avatarId == null || avatarId.isBlank()) {

            App.showToast(
                    "Please select an avatar.",
                    false
            );

            return;
        }

        if (userId <= 0 || mainLayoutController == null) {

            App.showToast(
                    "Unable to update profile.",
                    false
            );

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

mainLayoutController.refreshHeaderProfile();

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
