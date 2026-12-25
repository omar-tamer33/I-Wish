package com.iwish.client.controllers.authentication;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import network.ClientNetwork;
import dto.response.LoginResponse;
import java.io.IOException;
import com.iwish.client.App;
import com.iwish.client.utils.AlertHelper;
import com.iwish.client.utils.Session;

public class SignInController implements Initializable {

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private TextField visiblePasswordField;

    @FXML
    private ImageView passwordEyeIcon;

    private Image eyeShowImage;
    private Image eyeHideImage;

   @FXML
private void handleCreateAccount() throws IOException {
    App.setRoot("/views/authentication/CreateAccount.fxml");
}
    

@FXML
private void handleSignIn() {

    String email = emailField.getText().trim();

    String password = visiblePasswordField.isVisible()
            ? visiblePasswordField.getText()
            : passwordField.getText();

    if (email.isEmpty() || password.isEmpty()) {
        App.showToast("Please enter your email and password.", false);
        return;
    }

    if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
        App.showToast("Please enter a valid email address.", false);
        return;
    }

    try {

        ClientNetwork clientNetwork = new ClientNetwork();

        LoginResponse response =
                clientNetwork.login(email, password);

        if (response == null || !response.isSuccess()) {

            showError("Sign in failed",
                    response == null ? "Login failed. Please try again." : response.getMessage());
            return;
        }

        Session.setCurrentUserId(response.getUserId());

        App.setRoot("/fxml/MainLayout.fxml");

        App.showToast("Welcome back!", true);

    } catch (IOException e) {

        showError("Cannot connect", "Check that the server is running, then try again.");
    }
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
            visiblePasswordField.positionCaret(visiblePasswordField.getText().length());
        }
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        eyeShowImage = new Image(
                getClass().getResource("/icons/eye-show.png").toExternalForm()
        );

        eyeHideImage = new Image(
                getClass().getResource("/icons/eye-hide.png").toExternalForm()
        );

        passwordEyeIcon.setImage(eyeShowImage);
    }
    
    private void showError(String title, String message) {
        if (emailField.getScene() != null) {
            AlertHelper.error(emailField.getScene().getWindow(), title, message);
        }
    }
}


