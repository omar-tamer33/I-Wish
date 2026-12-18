package com.iwish.client;

import com.iwish.client.network.ServerConnection;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class App extends Application {

    private static Scene scene;
    
    
    @Override
    public void start(Stage stage) throws IOException {
        scene = new Scene(loadFXML("/views/notifications/notifications.fxml"));
        stage.setScene(scene);
        stage.show();
    }
    
    
    @Override
    public void stop() throws  IOException {
        ServerConnection.close();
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