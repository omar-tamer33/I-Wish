package com.iwish.server;

import database.DatabaseInitializer;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import network.Server;

import java.io.IOException;

import com.iwish.server.dao.UserDAO;
import utils.PasswordHasher;

public class App extends Application {

    private static Scene scene;

    @Override
    public void start(Stage stage) throws Exception {

        // Initialize the database
        DatabaseInitializer.initialize();

        UserDAO userDAO = new UserDAO();

        String testEmail = "auth-demo@example.com";

        if (userDAO.findPasswordHashByEmail(testEmail) == null) {

            String hash = PasswordHasher.hashPassword("Test@12345");

            userDAO.insertUser(testEmail, hash);
        }

        // Start the main server
        Thread networkThread = new Thread(() -> {

            try {
                Server.main(new String[0]);

            } catch (Exception e) {
                System.err.println(
                        "Failed to start server: " + e.getMessage()
                );
            }
        });

        networkThread.setName("iWish-Network");
        networkThread.setDaemon(true);
        networkThread.start();

        scene = new Scene(loadFXML("primary"), 640, 480);

        stage.setScene(scene);
        stage.show();
    }

    public static void setRoot(String fxml) throws IOException {
        scene.setRoot(loadFXML(fxml));
    }

    private static Parent loadFXML(String fxml) throws IOException {

        FXMLLoader fxmlLoader =
                new FXMLLoader(App.class.getResource(fxml + ".fxml"));

        return fxmlLoader.load();
    }

    public static void main(String[] args) {
        launch();
    }
}