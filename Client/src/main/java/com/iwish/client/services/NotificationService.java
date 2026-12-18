/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.client.services;

/**
 *
 * @author shima
 */


import dto.requests.NotificationRequest;
import dto.response.NotificationResponse;
import enums.NotificationAction;
import java.io.IOException;
import com.iwish.client.network.ServerConnection;

public class NotificationService {

    public NotificationResponse getNotifications(int userId) throws IOException, ClassNotFoundException {
        return send(NotificationAction.GET_NOTIFICATIONS, userId, 0);
    }

    public NotificationResponse acceptFriendRequest(int userId, long requestId)
            throws IOException, ClassNotFoundException {
        return send(NotificationAction.ACCEPT_FRIEND_REQUEST, userId, requestId);
    }

    public NotificationResponse declineFriendRequest(int userId, long requestId)
            throws IOException, ClassNotFoundException {
        return send(NotificationAction.DECLINE_FRIEND_REQUEST, userId, requestId);
    }

    private NotificationResponse send(NotificationAction action, int userId, long targetId)
            throws IOException, ClassNotFoundException {
        NotificationResponse response =
                (NotificationResponse) ServerConnection.send(new NotificationRequest(action, userId, targetId));
        if (!response.isSuccess()) {
            throw new IOException(response.getMessage());
        }
        return response;
    }
}
