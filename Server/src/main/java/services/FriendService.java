/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package services;

import com.iwish.server.dao.FriendDAO;
import com.iwish.server.dao.IncomingFriendRequestDAO;
import com.iwish.server.dao.OutgoingFriendRequestDAO;
import com.iwish.server.dao.sendFriendRequestDAO;
import com.iwish.shared.dto.FriendDTO;
import com.iwish.shared.dto.IncomingFriendRequestDTO;
import com.iwish.shared.dto.OutgoingFriendRequestDTO;
import java.sql.SQLException;
import java.util.List;

/**
 *
 * @author OMAR
 */
public class FriendService {
    private final FriendDAO friendDAO = new FriendDAO();
    private final sendFriendRequestDAO sendFriendRequestDAO = new sendFriendRequestDAO();
    private final OutgoingFriendRequestDAO requestDAO =new OutgoingFriendRequestDAO();
    private final IncomingFriendRequestDAO incomingRequestDAO = new IncomingFriendRequestDAO();

    public List<FriendDTO> getFriends(int userId) throws SQLException{
        if (userId > 0) {
            return friendDAO.getFriends(userId);
        }else {
            throw new IllegalArgumentException("Invalid user ID");
        }
    }
    
    public String sendFriendRequest(int requesterId, String recipientEmail) throws SQLException {
        if (requesterId <= 0) {
            throw new IllegalArgumentException("Invalid user ID");
        }
        
        if (recipientEmail == null || recipientEmail.trim().isEmpty()) {
            throw new IllegalArgumentException("Email is required");
        }
        
        return sendFriendRequestDAO.sendFriendRequest(requesterId, recipientEmail);
    }
    
     public List<OutgoingFriendRequestDTO> getOutgoingRequests(int userId)
            throws SQLException {

        if (userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID");
        }

        return requestDAO.getOutgoingRequests(userId);
    }
     
     public boolean cancelOutgoingRequest(int requestId, int userId)
        throws SQLException {

    if (requestId <= 0 || userId <= 0) {
        throw new IllegalArgumentException("Invalid request ID or user ID");
    }

    return requestDAO.cancelOutgoingRequest(requestId, userId);
}
     
     public boolean acceptIncomingRequest(int requestId, int userId) throws SQLException {

    if (requestId <= 0 || userId <= 0) {
        throw new IllegalArgumentException("Invalid request ID or user ID");
    }

    return incomingRequestDAO.acceptIncomingRequest(requestId, userId);
}

public boolean declineIncomingRequest(int requestId, int userId) throws SQLException {

    if (requestId <= 0 || userId <= 0) {
        throw new IllegalArgumentException("Invalid request ID or user ID");
    }

    return incomingRequestDAO.declineIncomingRequest(requestId, userId);
}

public List<IncomingFriendRequestDTO> getIncomingRequests(int userId)
        throws SQLException {

    if (userId <= 0) {
        throw new IllegalArgumentException("Invalid user ID");
    }

    return incomingRequestDAO.getIncomingRequests(userId);
}


public boolean removeFriend(int userId, int friendId) throws SQLException {

    if (userId <= 0 || friendId <= 0 || userId == friendId) {
        throw new IllegalArgumentException("Invalid user IDs");
    }

    return friendDAO.removeFriend(userId, friendId);
}

public boolean isFriend(int userId, int friendId) throws SQLException {

    if (userId <= 0 || friendId <= 0 || userId == friendId) {
        return false;
    }

    return friendDAO.isFriend(userId, friendId);
}
}
