package com.iwish.client.controllers.authentication;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import com.iwish.client.App;
import network.ClientNetwork;
import dto.requests.RegisterRequest;
import dto.response.RegisterResponse;
import javafx.scene.control.Alert;
import javafx.scene.control.ToggleButton;
import java.io.IOException;

public class CreateAccountController implements Initializable {

    @FXML
    private TextField fullNameField;

    @FXML
    private TextField emailField;

    @FXML
    private ComboBox<String> monthCombo;

    @FXML
    private ComboBox<Integer> dayCombo;

    @FXML
    private PasswordField passwordField;

    @FXML
    private TextField visiblePasswordField;

    @FXML
    private ImageView passwordEyeIcon;

    @FXML
    private ToggleGroup avatarGroup;

    private Image eyeShowImage;
    private Image eyeHideImage;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        monthCombo.getItems().setAll(
                "January", "February", "March", "April",
                "May", "June", "July", "August",
                "September", "October", "November", "December"
        );

        for (int day = 1; day <= 31; day++) {
            dayCombo.getItems().add(day);
        }

        URL showIconUrl = getClass().getResource("/icons/eye-show.png");
        URL hideIconUrl = getClass().getResource("/icons/eye-hide.png");

        if (showIconUrl == null || hideIconUrl == null) {
            throw new IllegalStateException(
                    "Eye icons not found in Client/src/main/resources/icons"
            );
        }

        eyeShowImage = new Image(showIconUrl.toExternalForm());
        eyeHideImage = new Image(hideIconUrl.toExternalForm());
        passwordEyeIcon.setImage(eyeShowImage);
    }
    
    @FXML
private void handleBackToSignIn() throws IOException {
    App.setRoot("/views/authentication/SignIn.fxml");
}

    @FXML
    private void togglePasswordVisibility() {
        if (visiblePasswordField.isVisible()) {
            passwordField.setText(visiblePasswordField.getText());

            visiblePasswordField.setVisible(false);
            visiblePasswordField.setManaged(false);
            passwordField.setVisible(true);
            passwordField.setManaged(true);

            passwordEyeIcon.setImage(eyeShowImage);
            passwordField.requestFocus();
            passwordField.positionCaret(passwordField.getText().length());
        } else {
            visiblePasswordField.setText(passwordField.getText());

            passwordField.setVisible(false);
            passwordField.setManaged(false);
            visiblePasswordField.setVisible(true);
            visiblePasswordField.setManaged(true);

            passwordEyeIcon.setImage(eyeHideImage);
            visiblePasswordField.requestFocus();
            visiblePasswordField.positionCaret(
                    visiblePasswordField.getText().length()
            );
        }
    }

    
@FXML
private void handleRegister() {

    // 1. Get data from the form
    String fullName = fullNameField.getText().trim();
    String email = emailField.getText().trim();

    String password = visiblePasswordField.isVisible()
            ? visiblePasswordField.getText()
            : passwordField.getText();

    // 2. Validate required fields
    if (fullName.isEmpty() || email.isEmpty() || password.isEmpty()) {
        new Alert(Alert.AlertType.WARNING,
                "Please fill in all required fields.").showAndWait();
        return;
    }

    if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
        new Alert(Alert.AlertType.ERROR,
                "Please enter a valid email address.").showAndWait();
        return;
    }

    // 3. Validate birthday
    if (monthCombo.getValue() == null || dayCombo.getValue() == null) {
        new Alert(Alert.AlertType.WARNING,
                "Please select your birthday month and day.").showAndWait();
        return;
    }

    // 4. Get selected avatar
    if (avatarGroup.getSelectedToggle() == null) {
        new Alert(Alert.AlertType.WARNING,
                "Please choose an avatar.").showAndWait();
        return;
    }

    ToggleButton selectedAvatar =
            (ToggleButton) avatarGroup.getSelectedToggle();

    String avatarId = (String) selectedAvatar.getUserData();

    if (avatarId == null || avatarId.trim().isEmpty()) {
        new Alert(Alert.AlertType.ERROR,
                "Invalid avatar selection.").showAndWait();
        return;
    }

    // 5. Get birthday data
    String birthdayMonth = monthCombo.getValue();
    int birthdayDay = dayCombo.getValue();

    // 6. Create RegisterRequest
    RegisterRequest request = new RegisterRequest(
            fullName,
            email,
            password,
            birthdayMonth,
            birthdayDay,
            avatarId
    );

    // 7. Send request to server
    RegisterResponse response;

    try {
        ClientNetwork clientNetwork = new ClientNetwork();

        response = clientNetwork.register(request);

    } catch (IOException e) {

        new Alert(Alert.AlertType.ERROR,
                "Cannot connect to server. Please make sure the server is running.")
                .showAndWait();

        return;
    }

    // 8. Show server response
    Alert alert = new Alert(
            response.isSuccess()
                    ? Alert.AlertType.INFORMATION
                    : Alert.AlertType.ERROR
    );

    alert.setTitle(response.isSuccess()
            ? "Registration Successful"
            : "Registration Failed");

    alert.setHeaderText(null);
    alert.setContentText(response.getMessage());
    alert.showAndWait();

    // 9. Return to Sign In after successful registration
    if (response.isSuccess()) {
        try {
            App.setRoot("/views/authentication/SignIn.fxml");
        } catch (IOException e) {
            new Alert(Alert.AlertType.ERROR,
                    "Could not open Sign In screen.").showAndWait();
        }
    }
}

}