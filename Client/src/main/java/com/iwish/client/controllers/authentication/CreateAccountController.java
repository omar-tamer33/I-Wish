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

        if (fullName.isEmpty() || email.isEmpty() || password.isEmpty()) {
            System.out.println(
                    "Full name, email, and password are required."
            );
            return;
        }

        if (avatarGroup.getSelectedToggle() == null) {
            System.out.println("Please choose an avatar.");
            return;
        }

       if (monthCombo.getValue() == null || dayCombo.getValue() == null) {
    System.out.println("Please select your birthday month and day.");
    return;
}

System.out.println("Create-account form is filled.");
    }
}