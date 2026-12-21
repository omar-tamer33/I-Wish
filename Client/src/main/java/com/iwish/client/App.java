
package com.iwish.client;

import com.iwish.client.utils.Toast;
import com.iwish.client.network.ServerConnection;
import network.ClientNetwork;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class App extends Application {

    private static Scene scene;
    private static Stage primaryStage;

    private static final ClientNetwork connection =
            new ClientNetwork();

    public static ClientNetwork getConnection() {
        return connection;
    }

    public static Stage getPrimaryStage() {
        return primaryStage;
    }

    public static void showToast(String message, boolean success) {
        Toast.show(primaryStage, message, success);
    }

    @Override
    public void start(Stage stage) throws IOException {
        primaryStage = stage;

        scene = new Scene(
                loadFXML("/views/authentication/SignIn.fxml")
        );

        stage.setScene(scene);
        stage.show();
    }

    @Override
    public void stop() {
        ServerConnection.close();
    }

    public static void setRoot(String fxml) throws IOException {
        scene.setRoot(loadFXML(fxml));
    }

    private static Parent loadFXML(String resourcePath)
            throws IOException {
        FXMLLoader fxmlLoader =
                new FXMLLoader(App.class.getResource(resourcePath));
        return fxmlLoader.load();
    }

    public static void main(String[] args) {
        launch();
    }
}
