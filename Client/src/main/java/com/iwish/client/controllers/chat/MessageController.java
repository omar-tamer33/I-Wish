/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.iwish.client.controllers.chat;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.Initializable;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * FXML Controller class
 *
 * @author OMAR
 */
public class MessageController implements Initializable {
    
    @FXML
    private Label messageText;

    @FXML
    private Label messageTime;
    
    @FXML
    private HBox messageRow;

    @FXML
    private VBox messageBubble;

    public void setData(String text, String time, boolean isOutgoing) {
    messageText.setText(text);
    messageTime.setText(time);

    messageRow.setAlignment(
        isOutgoing ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT
    );

    messageBubble.getStyleClass().removeAll(
        "chat-message-in", "chat-message-out"
    );

    messageBubble.getStyleClass().add(
        isOutgoing ? "chat-message-out" : "chat-message-in"
    );
}
    
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }    
    
}
