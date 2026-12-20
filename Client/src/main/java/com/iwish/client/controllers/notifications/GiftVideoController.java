/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.iwish.client.controllers.notifications;



/**
 * FXML Controller class
 *
 * @author shima
 */




import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.layout.StackPane;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;
import javafx.stage.Stage;
import javafx.util.Duration;

public class GiftVideoController {
    private static final double FRAME_PADDING = 16;      
    private static final double MAX_VIDEO_HEIGHT = 420;  

    @FXML private Label giftContributers;                
    @FXML private Label completedGiftTitle;
    @FXML private MediaView GiftVideo;
    @FXML private StackPane videoFrame;
    @FXML private Slider progressSlider;
    @FXML private Label timeLabel;
    @FXML private Button playPauseButton;

    private MediaPlayer player;
    private boolean ended;
    private boolean updatingSlider;                      

    @FXML
    private void initialize() {
        
        GiftVideo.fitWidthProperty().bind(videoFrame.widthProperty().subtract(FRAME_PADDING));
        GiftVideo.fitHeightProperty().bind(videoFrame.heightProperty().subtract(FRAME_PADDING));
        progressSlider.setDisable(true);

        
        progressSlider.valueChangingProperty().addListener((obs, was, isChanging) -> {
            if (!isChanging && player != null) seek(progressSlider.getValue());
        });
        
        progressSlider.valueProperty().addListener((obs, oldValue, newValue) -> {
            if (player == null || updatingSlider || progressSlider.isValueChanging()) return;
            if (Math.abs(newValue.doubleValue() - player.getCurrentTime().toSeconds()) > 0.5) {
                seek(newValue.doubleValue());
            }
        });
    }

    public void setData(String giftName, String contributors, String videoUrl) {
        completedGiftTitle.setText(giftName);
        giftContributers.setText("From " + contributors);

        stopVideo();
        ended = false;
        Media media = new Media(videoUrl);
        media.setOnError(() -> timeLabel.setText("Cannot play this video"));
        player = new MediaPlayer(media);
        player.setOnError(() -> timeLabel.setText("Cannot play this video"));
        player.setOnReady(this::onReady);
        player.setOnEndOfMedia(() -> {
            ended = true;
            updateButton();
        });
        player.currentTimeProperty().addListener((obs, oldTime, newTime) -> updateProgress(newTime));
        player.statusProperty().addListener((obs, oldStatus, newStatus) -> updateButton());
        GiftVideo.setMediaPlayer(player);
    }

    private void onReady() {
        progressSlider.setMax(player.getTotalDuration().toSeconds());
        progressSlider.setDisable(false);
        fitWindowToVideo();
        updateProgress(Duration.ZERO);
        player.play();
        updateButton();
    }

    
    private void fitWindowToVideo() {
        Media media = player.getMedia();
        if (media.getWidth() <= 0 || media.getHeight() <= 0) return;
        double frameWidth = videoFrame.getWidth() > 0 ? videoFrame.getWidth() : 596;
        double videoWidth = frameWidth - FRAME_PADDING;
        double videoHeight = videoWidth * media.getHeight() / media.getWidth();
        videoFrame.setPrefHeight(Math.min(videoHeight, MAX_VIDEO_HEIGHT) + FRAME_PADDING);
        if (videoFrame.getScene() != null && videoFrame.getScene().getWindow() instanceof Stage stage) {
            stage.sizeToScene();
        }
    }

    private void updateProgress(Duration current) {
        if (player == null) return;
        if (!progressSlider.isValueChanging()) {
            updatingSlider = true;
            progressSlider.setValue(current.toSeconds());
            updatingSlider = false;
        }
        timeLabel.setText(format(current) + " / " + format(player.getTotalDuration()));
    }

    private void updateButton() {
        if (ended) {
            playPauseButton.setText("Replay");
        } else {
            boolean playing = player != null && player.getStatus() == MediaPlayer.Status.PLAYING;
            playPauseButton.setText(playing ? "Pause" : "Play");
        }
    }

    private void seek(double seconds) {
        if (player == null) return;
        ended = false;
        player.seek(Duration.seconds(seconds));
        updateButton();
    }

    @FXML
    private void onPlayPause() {
        if (player == null) return;
        if (ended) {                       
            seek(0);
            player.play();
        } else if (player.getStatus() == MediaPlayer.Status.PLAYING) {
            player.pause();
        } else {
            player.play();
        }
    }

    @FXML
    private void onReplay() {
        if (player == null) return;
        seek(0);
        player.play();
    }

    public void stopVideo() {
        if (player != null) {
            player.stop();
            player.dispose();
            player = null;
        }
    }

    @FXML
    private void onClose() {
        stopVideo();
        ((Stage) GiftVideo.getScene().getWindow()).close();
    }

    private static String format(Duration d) {
        if (d == null || d.isUnknown() || d.isIndefinite()) return "0:00";
        int total = (int) Math.floor(d.toSeconds());
        return (total / 60) + ":" + String.format("%02d", total % 60);
    }
}