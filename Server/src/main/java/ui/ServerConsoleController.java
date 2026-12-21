/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ui;

/**
 *
 * @author shima
 */


import com.iwish.server.dao.AdminDAO;
import java.io.IOException;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.concurrent.Task;

import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;

import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;
import network.Server;

import javafx.scene.layout.StackPane;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;

import javafx.fxml.FXML;
public class ServerConsoleController {

    private static final String ADD_PRODUCT_FXML = "/views/AddCatalogProduct.fxml";
    private static final int REFRESH_SECONDS = 5;

    @FXML private Label statusBadge;
    @FXML private Label usersCount;
    @FXML private Label activeWishesCount;
    @FXML private Label completedGiftsCount;
    @FXML private Button toggleServerButton;
    @FXML private Label catalogMessage;
    private MediaPlayer mediaPlayer;
@FXML
private MediaView backgroundVideo;
@FXML
private StackPane rootPane;


    private final AdminDAO dao = new AdminDAO();
    private Server server;                     
    private Timeline statsTimer;
    private void playBackground(){
       String path = getClass().getResource("/images/winter.mp4").toExternalForm();
       Media media = new Media(path);
       mediaPlayer = new MediaPlayer(media);
       backgroundVideo.setMediaPlayer(mediaPlayer);
       
       mediaPlayer.setCycleCount(MediaPlayer.INDEFINITE);
       mediaPlayer.setMute(true);
       backgroundVideo.fitWidthProperty().bind(rootPane.widthProperty());
       backgroundVideo.fitHeightProperty().bind(rootPane.heightProperty());
       mediaPlayer.play();
   }

    @FXML
    private void initialize() {
        startServer();
        refreshStats();
        playBackground();
        
        statsTimer = new Timeline(new KeyFrame(Duration.seconds(REFRESH_SECONDS), e -> refreshStats()));
        statsTimer.setCycleCount(Animation.INDEFINITE);
        statsTimer.play();
    }

    

    @FXML
    private void onToggleServer() {
        if (server != null) {
            stopServer();
        } else {
            startServer();
        }
    }

    private void startServer() {
        Server newServer = new Server();
        server = newServer;
        setState(true);

        Thread thread = new Thread(() -> {
            newServer.start();                 
            Platform.runLater(() -> {
                if (server == newServer) {     
                    server = null;
                    setState(false);
                    if (newServer.getFailure() != null) {
                        showMessage("Could not start the server: " + newServer.getFailure().getMessage(), true);
                    }
                }
            });
        });
        thread.setDaemon(true);
        thread.start();
    }

    private void stopServer() {
        Server current = server;
        server = null;
        current.stop();
        setState(false);
    }

    
    public void shutdown() {
        if (statsTimer != null) {
            statsTimer.stop();
        }
        if (server != null) {
            server.stop();
            server = null;
        }
    }

    private void setState(boolean running) {
        statusBadge.setText(running ? "\u25CF Running" : "\u25CF Stopped");
        statusBadge.getStyleClass().removeAll("status-online", "status-offline");
        statusBadge.getStyleClass().add(running ? "status-online" : "status-offline");

        toggleServerButton.setText(running ? "Stop server" : "Start server");
        toggleServerButton.getStyleClass().removeAll("primary-button", "success-button");
        toggleServerButton.getStyleClass().add(running ? "primary-button" : "success-button");
    }

    

    private void refreshStats() {
        Task<int[]> task = new Task<>() {
            @Override
            protected int[] call() throws Exception {
                return new int[] {dao.countUsers(), dao.countActiveWishes(), dao.countCompletedGifts()};
            }
        };
        task.setOnSucceeded(e -> {
            int[] counts = task.getValue();
            usersCount.setText(String.valueOf(counts[0]));
            activeWishesCount.setText(String.valueOf(counts[1]));
            completedGiftsCount.setText(String.valueOf(counts[2]));
        });
        task.setOnFailed(e -> {
            usersCount.setText("-");
            activeWishesCount.setText("-");
            completedGiftsCount.setText("-");
            System.err.println("Could not read the counters: " + task.getException().getMessage());
        });
        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    

    @FXML
    private void onAddCatalogProduct() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(ADD_PRODUCT_FXML));
            Parent card = loader.load();
            AddCatalogProductController popup = loader.getController();
            popup.setOnSaved(name -> showMessage("Added \"" + name + "\" to the catalog.", false));

            card.setStyle("-fx-background-color: #F5FAFA;");          

            StackPane frame = new StackPane(card);                    
            frame.setPadding(new Insets(14));
            frame.setStyle("-fx-background-color: transparent;");

            Scene scene = new Scene(frame);
            scene.setFill(Color.TRANSPARENT);
            ServerApp.applyTheme(scene);

            Stage stage = new Stage(StageStyle.TRANSPARENT);          
            stage.initOwner(catalogMessage.getScene().getWindow());
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(scene);
            scene.setOnKeyPressed(e -> {
                if (e.getCode() == KeyCode.ESCAPE) {
                    stage.close();
                }
            });
            stage.show();
        } catch (IOException | RuntimeException e) {
            e.printStackTrace();
            showMessage("Could not open the form: " + e.getMessage(), true);
        }
    }

    private void showMessage(String text, boolean error) {
        catalogMessage.setText(text);
        catalogMessage.getStyleClass().removeAll("success-text", "error-text");
        catalogMessage.getStyleClass().add(error ? "error-text" : "success-text");
        catalogMessage.setVisible(true);
        catalogMessage.setManaged(true);
    }
}