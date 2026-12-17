package com.iwish.client;

import com.iwish.client.network.ServerConnection;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.nio.channels.ConnectionPendingException;


public class App extends Application {

    private static Scene scene;
    private static final ServerConnection connection = new ServerConnection();
    
    public static ServerConnection getConnection() {
        return connection;
    }
    
    @Override
    public void start(Stage stage) throws IOException {
        scene = new Scene(loadFXML("/views/authentication/SignIn.fxml"));
        stage.setScene(scene);
        stage.show();
    }
    
    @Override
    public void init() throws IOException {
        connection.connect();
    }
    
    @Override
    public void stop() throws  IOException {
        connection.disconnect();
    }

   public static void setRoot(String fxml) throws IOException {
        scene.setRoot(loadFXML(fxml));
    }

    private static Parent loadFXML(String resourcePath) throws IOException {
    FXMLLoader fxmlLoader = new FXMLLoader(
            App.class.getResource(resourcePath)
    );
    return fxmlLoader.load();
}

    public static void main(String[] args) {
        launch();
    }

}