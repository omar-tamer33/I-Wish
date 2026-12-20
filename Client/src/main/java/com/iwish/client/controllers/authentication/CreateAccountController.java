
package com.iwish.client.controllers.authentication;

import java.net.URL;
import java.io.IOException;
import java.time.LocalDate;
import java.time.Month;
import java.time.DateTimeException;
import java.util.Locale;
import java.util.ResourceBundle;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;

import javafx.scene.control.ComboBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.ToggleButton;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import com.iwish.client.App;
import network.ClientNetwork;

import dto.requests.RegisterRequest;
import dto.response.RegisterResponse;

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
    private ComboBox<Integer> yearCombo;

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

        // Populate months
        monthCombo.getItems().setAll(
                "January", "February", "March", "April",
                "May", "June", "July", "August",
                "September", "October", "November", "December"
        );

        // Populate days
        for (int day = 1; day <= 31; day++) {
            dayCombo.getItems().add(day);
        }

        // Populate years
        int currentYear = LocalDate.now().getYear();

        for (int year = currentYear; year >= currentYear - 120; year--) {
            yearCombo.getItems().add(year);
        }

        // Load password visibility icons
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

        String fullName = fullNameField.getText().trim();
        String email = emailField.getText().trim();

        String password = visiblePasswordField.isVisible()
                ? visiblePasswordField.getText()
                : passwordField.getText();

        // Validate required text fields
        if (fullName.isEmpty() || email.isEmpty() || password.isEmpty()) {

            App.showToast("Please fill in all required fields.", false);
            return;
        }

        // Validate email
        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {

            App.showToast("Please enter a valid email address.", false);
            return;
        }

        // Validate date selections
        if (monthCombo.getValue() == null
                || dayCombo.getValue() == null
                || yearCombo.getValue() == null) {

            App.showToast("Please select your date of birth.", false);
            return;
        }

        // Create complete birth date
        LocalDate birthDate;

        try {

            Month month = Month.valueOf(
                    monthCombo.getValue().toUpperCase(Locale.ROOT)
            );

            birthDate = LocalDate.of(
                    yearCombo.getValue(),
                    month,
                    dayCombo.getValue()
            );

        } catch (DateTimeException e) {

            App.showToast("Please select a valid date of birth.", false);
            return;
        }

        // Birthday cannot be in the future
        if (birthDate.isAfter(LocalDate.now())) {

            App.showToast("Birthday cannot be in the future.", false);
            return;
        }

        // Validate avatar selection
        if (avatarGroup.getSelectedToggle() == null) {

            App.showToast("Please choose an avatar.", false);
            return;
        }

        ToggleButton selectedAvatar =
                (ToggleButton) avatarGroup.getSelectedToggle();

        String avatarId = (String) selectedAvatar.getUserData();

        if (avatarId == null || avatarId.isBlank()) {

            App.showToast("Invalid avatar selection.", false);
            return;
        }

        // Create registration request
        RegisterRequest request = new RegisterRequest(
                fullName,
                email,
                password,
                birthDate,
                avatarId
        );

        try {

            ClientNetwork clientNetwork = new ClientNetwork();

            RegisterResponse response =
                    clientNetwork.register(request);

            if (response == null || !response.isSuccess()) {

                App.showToast(
                        response == null
                                ? "Registration failed."
                                : response.getMessage(),
                        false
                );

                return;
            }

            App.setRoot("/views/authentication/SignIn.fxml");

            App.showToast("Account created successfully!", true);

        } catch (IOException e) {

            App.showToast(
                    "Cannot connect to server.",
                    false
            );
        }
    }
}
