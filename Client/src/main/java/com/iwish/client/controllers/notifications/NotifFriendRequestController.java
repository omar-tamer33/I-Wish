/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.iwish.client.controllers.notifications;

import dto.response.NotificationDTO;
import java.util.function.Consumer;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
/**
 * FXML Controller class
 *
 * @author shima
 */
public class NotifFriendRequestController {


    @FXML private Label friendRequestName;
    @FXML private Label friendRequestEmail;

    private long requestId;
    private Consumer<Long> onAcceptAction;
    private Consumer<Long> onDeclineAction;

    public void setData(NotificationDTO dto, Consumer<Long> onAccept, Consumer<Long> onDecline) {
        this.requestId = dto.getFriendRequestId();
        this.onAcceptAction = onAccept;
        this.onDeclineAction = onDecline;
        friendRequestName.setText(dto.getActorName());
        friendRequestEmail.setText(dto.getActorEmail());

        // an answered request shows no buttons
        Pane card = (Pane) friendRequestName.getParent().getParent();
        for (var node : card.getChildren()) {
            if (node instanceof Button) {
                node.setVisible(dto.isPending());
                node.setManaged(dto.isPending());
            }
        }
    }

    @FXML
    private void onAccept() {
        onAcceptAction.accept(requestId);
    }

    @FXML
    private void onDecline() {
        onDeclineAction.accept(requestId);
    }
}