/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.client.utils;

import java.io.IOException;
import java.net.URL;
import java.util.function.Consumer;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Window;

/**
 *
 * @author Hany
 */
public class DialogHelper {
    private DialogHelper(){}
    /**
    * @param fxmlPath path of the FXML inside src/main/resources, starting with /
    * @param owner    the window behind the pop-up (it is blocked until the pop-up closes)
    * @param setup    gives you the pop-up's controller so you can pass it data
    */
    public static <T> void show(String fxmlPath, Window owner, Consumer<T> setup){
        try{
            URL url = DialogHelper.class.getResource(fxmlPath);
            if (url == null) {
                throw new IOException("FXML not found: " + fxmlPath);
            }
            FXMLLoader loader = new FXMLLoader(url);
            Parent root = loader.load();
            T controller = loader.getController();
            setup.accept(controller);

            Scene scene = new Scene(root);
            scene.setFill(Color.TRANSPARENT);
            scene.getStylesheets().add(
                    DialogHelper.class.getResource("/css/winter.css").toExternalForm());
            Stage dialog = new Stage(StageStyle.TRANSPARENT);
            dialog.initOwner(owner);
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.setScene(scene);
            
            if(owner != null){
                dialog.setOnShown(e -> {
                    dialog.setX(owner.getX() + (owner.getWidth() - dialog.getWidth()) / 2);
                    dialog.setY(owner.getY() + (owner.getHeight() - dialog.getHeight()) / 2);
                });
            }
            dialog.showAndWait();
        }catch (IOException e){
            e.printStackTrace();
        }
    }
}
