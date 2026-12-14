/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.iwish.client;

import com.iwish.client.controllers.components.HeaderController;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;

/**
 * FXML Controller class
 *
 * @author OMAR
 */
public class MainLayoutController implements Initializable {

   @FXML
   private StackPane rootPane;
   @FXML
   private MediaView backgroundVideo;
   @FXML
   private BorderPane mainLayout;
   @FXML
   private HeaderController headerController;
   
   private MediaPlayer mediaPlayer;
   
   private void playBackground(){
       String path = getClass().getResource("/videos/winter.mp4").toExternalForm();
       Media media = new Media(path);
       mediaPlayer = new MediaPlayer(media);
       backgroundVideo.setMediaPlayer(mediaPlayer);
       
       mediaPlayer.setCycleCount(MediaPlayer.INDEFINITE);
       mediaPlayer.setMute(true);
       backgroundVideo.fitWidthProperty().bind(rootPane.widthProperty());
       backgroundVideo.fitHeightProperty().bind(rootPane.heightProperty());
       mediaPlayer.play();
   }
   
   public void changeScreen(String path){
      URL location = getClass().getResource(path);
       try {
           mainLayout.setCenter(FXMLLoader.load(location));
       } catch (IOException ex) {
           System.getLogger(MainLayoutController.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
       }
   }
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        
        headerController.setMainLayoutController(this);
        playBackground();
    }    
    
}
