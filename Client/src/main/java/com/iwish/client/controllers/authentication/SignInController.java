package com.iwish.client.controllers.authentication;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.control.Alert;
import network.ClientNetwork;
import dto.response.LoginResponse;
import java.io.IOException;
import com.iwish.client.App;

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

        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Missing Information");
        alert.setHeaderText("Login information is required");
        alert.setContentText("Please enter your email and password.");
        alert.showAndWait();

        return;
    }

    if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Invalid Email");
        alert.setHeaderText("Invalid Email Address");
        alert.setContentText("Please enter a valid email address.");
        alert.showAndWait();

        return;
    }

    try {

        ClientNetwork clientNetwork = new ClientNetwork();

        LoginResponse response =
                clientNetwork.login(email, password);

        Alert alert = new Alert(
                response.isSuccess()
                        ? Alert.AlertType.INFORMATION
                        : Alert.AlertType.ERROR
        );

        alert.setTitle(response.isSuccess()
                ? "Login Successful"
                : "Login Failed");

        alert.setHeaderText(null);
        alert.setContentText(response.getMessage());
        alert.showAndWait();
        
          if (response.isSuccess()) {
        App.setRoot("/fxml/MainLayout.fxml");
    }
          
    } catch (IOException e) {

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Connection Error");
        alert.setHeaderText("Cannot connect to server");
        alert.setContentText(
                "Please make sure the i-Wish Server is running."
        );
        alert.showAndWait();
        
        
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
}


