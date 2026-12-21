/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ui;

/**
 *
 * @author shima
 */


import java.net.URL;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class ServerApp extends Application {

    private ServerConsoleController controller;

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/ServerConsole.fxml"));
        Parent root = loader.load();
        controller = loader.getController();

        Scene scene = new Scene(root);
        applyTheme(scene);
        stage.setTitle("i-Wish Server console");
        stage.setScene(scene);
        stage.show();
    }

    @Override
    public void stop() {
        if (controller != null) {
            controller.shutdown();         
        }
    }

   
    static void applyTheme(Scene scene) {
        for (String css : new String[] {"/css/winter.css", "/css/iwish.css"}) {
            URL url = ServerApp.class.getResource(css);
            if (url != null) {
                scene.getStylesheets().add(url.toExternalForm());
            }
        }
    }
}
