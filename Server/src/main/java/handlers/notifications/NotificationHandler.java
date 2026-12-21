/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package handlers.notifications;

/**
 *
 * @author shima
 */


import com.iwish.server.dao.NotifFriendRequestDAO;
import com.iwish.server.dao.NotificationDAO;
import com.iwish.server.dao.NotifUserDAO;
import database.DatabaseConnection;
import dto.requests.NotificationRequest;
import dto.response.NotificationResponse;
import java.sql.Connection;
import com.iwish.server.dao.IncomingFriendRequestDAO;

public class NotificationHandler {

    public static NotificationResponse handle(NotificationRequest request) {
        NotificationResponse response = new NotificationResponse();
        try (Connection con = DatabaseConnection.getConnection()) {
            int userId = request.getUserId();

            switch (request.getAction()) {
    case ACCEPT_FRIEND_REQUEST:
    case DECLINE_FRIEND_REQUEST: {
    IncomingFriendRequestDAO friendDao = new IncomingFriendRequestDAO();
    int requestId = (int) request.getTargetId();
    boolean changed = request.getAction() == enums.NotificationAction.ACCEPT_FRIEND_REQUEST
            ? friendDao.acceptIncomingRequest(requestId, userId)
            : friendDao.declineIncomingRequest(requestId, userId);
    response.setMessage(changed ? "Done" : "This request was already answered");
}
        break;

    case GET_NOTIFICATIONS:
        response.setMessage("OK");
        break;
}

            
            NotificationDAO notifications = new NotificationDAO(con);
            response.setNotifications(notifications.findFor(userId));
            response.setBirthday(new NotifUserDAO(con).nearestBirthday(userId));
            notifications.markAllRead(userId);
            response.setSuccess(true);
        } catch (Exception e) {
            e.printStackTrace();
            response.setSuccess(false);
            response.setMessage("Server error: " + e.getMessage());
        }
        return response;
    }
}
