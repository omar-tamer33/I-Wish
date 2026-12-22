/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.client.utils;

/**
 *
 * @author shima
 */


import com.iwish.client.controllers.contributions.ContributionController;
import java.io.IOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;
import com.iwish.client.controllers.contributions.ContMultibleSelectionController;
import java.util.List;


public final class ContributionLauncher {
    
    private static final String SINGLE_FXML = "/views/contributions/contribution.fxml";
    private static final String MULTI_FXML = "/views/contributions/contMultibleSelection.fxml";

    private ContributionLauncher() { }

    
    public static void openSingle(long giftId, Window owner, Runnable onDone) throws IOException {
        FXMLLoader loader = new FXMLLoader(ContributionLauncher.class.getResource(SINGLE_FXML));
        Parent root = loader.load();
        ContributionController controller = loader.getController();
        controller.setOnDone(onDone);
        controller.setItemId(giftId);

        Scene scene = new Scene(root);
        if (owner != null && owner.getScene() != null) {
            scene.getStylesheets().addAll(owner.getScene().getStylesheets()); 
        }
        Stage stage = new Stage();
        stage.initOwner(owner);
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setTitle("Contribute");
        stage.setScene(scene);
        stage.show();
    }
    

public static void openMulti(List<Long> giftIds, Window owner, Runnable onDone) throws IOException {
    FXMLLoader loader = new FXMLLoader(ContributionLauncher.class.getResource(MULTI_FXML));
    Parent root = loader.load();
    ContMultibleSelectionController controller = loader.getController();
    controller.setOnDone(onDone);
    controller.setItemIds(giftIds);

    Scene scene = new Scene(root);
    if (owner != null && owner.getScene() != null) {
        scene.getStylesheets().addAll(owner.getScene().getStylesheets());
    }
    Stage stage = new Stage();
    stage.initOwner(owner);
    stage.initModality(Modality.APPLICATION_MODAL);
    stage.setTitle("Group contribution");
    stage.setScene(scene);
    stage.show();
}
}
