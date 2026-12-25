/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.iwish.client.controllers.notifications;
import com.iwish.client.services.ContributionService;
import com.iwish.client.utils.AlertHelper;
import com.iwish.client.utils.contribAsync;
import dto.response.NotificationDTO;
import java.io.File;
import java.io.IOException;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Slider;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.StackPane;
import javafx.scene.media.MediaException;
import javafx.scene.paint.Color;
import javafx.stage.StageStyle;



/**
 * FXML Controller class
 *
 * @author shima
 */





public class NotifMyGiftCompletedController {
    private static final String VIDEO_FXML = "/views/notifications/components/GiftVideo.fxml";

    @FXML private ImageView myCompletedGiftImage;
    @FXML private Label myCompletedGiftTitle;
    @FXML private Label myCompletedGiftCaption;

    private final ContributionService service = new ContributionService();
    private NotificationDTO data;
    private boolean downloading;

    public void setData(NotificationDTO dto) {
        this.data = dto;
        myCompletedGiftTitle.setText("Your " + dto.getGiftName() + " is 100% funded!");
        myCompletedGiftCaption.setText("Gifted by " + dto.getContributors());
        if (dto.getGiftImageUrl() != null && !dto.getGiftImageUrl().isBlank()) {
            myCompletedGiftImage.setImage(new Image(dto.getGiftImageUrl(), true));
        }
    }

    @FXML
    private void onWatchMyGiftVideo() {
        if (downloading || data == null || data.getWishlistItemId() == null) return;
        Scene owner = myCompletedGiftTitle.getScene();   // the list may refresh while downloading
        downloading = true;                                   
        long giftId = data.getWishlistItemId();
        contribAsync.run(() -> service.downloadVideo(giftId), file -> {
            downloading = false;
            openPlayer(file, owner);
        }, e -> {
            downloading = false;
            e.printStackTrace();
            AlertHelper.error(owner.getWindow(),
                    "Video not downloaded", "Please try again.");
        });
    }

    private void openPlayer(File file, Scene owner) {
    try {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(VIDEO_FXML));
        Parent card = loader.load();
        GiftVideoController video = loader.getController();

        
        card.setStyle("-fx-background-color: #F5FAFA;");

        
        StackPane frame = new StackPane(card);
        frame.setPadding(new Insets(14));
        frame.setStyle("-fx-background-color: transparent;");   

        Scene scene = new Scene(frame);
        scene.setFill(Color.TRANSPARENT);
        scene.getStylesheets().addAll(owner.getStylesheets());
        scene.getStylesheets().addAll(owner.getRoot().getStylesheets());

        Stage stage = new Stage(StageStyle.TRANSPARENT);        
        stage.initOwner(owner.getWindow());
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setScene(scene);
        stage.setOnHidden(e -> video.stopVideo());
        scene.setOnKeyPressed(e -> {                            
            if (e.getCode() == KeyCode.ESCAPE) stage.close();
        });
        makeDraggable(card, stage);

        video.setData(data.getGiftName(), data.getContributors(), file.toURI().toString());
        stage.show();
    } catch (IOException | MediaException e) {
        e.printStackTrace();
        AlertHelper.error(owner.getWindow(),
                "Video problem", "Could not open the video screen.");
    }
}


private void makeDraggable(Parent card, Stage stage) {
    double[] offset = new double[2];
    boolean[] dragging = new boolean[1];
    card.setOnMousePressed(e -> {
        dragging[0] = !isControl(e.getTarget());                
        offset[0] = e.getScreenX() - stage.getX();
        offset[1] = e.getScreenY() - stage.getY();
    });
    card.setOnMouseDragged(e -> {
        if (!dragging[0]) return;
        stage.setX(e.getScreenX() - offset[0]);
        stage.setY(e.getScreenY() - offset[1]);
    });
}

private static boolean isControl(Object target) {
    Node node = target instanceof Node n ? n : null;
    while (node != null) {
        if (node instanceof Slider || node instanceof Button) return true;
        node = node.getParent();
    }
    return false;
}
}