/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package handlers.friends;

import com.iwish.shared.dto.FriendDTO;
import com.iwish.shared.dto.FriendRequestActionResponse;
import com.iwish.shared.dto.IncomingFriendRequestDTO;
import com.iwish.shared.dto.OutgoingFriendRequestDTO;
import dto.requests.AcceptFriendRequestRequest;
import dto.requests.CancelFriendRequestRequest;
import dto.requests.DeclineFriendRequestRequest;
import dto.requests.RemoveFriendRequest;
import dto.requests.SendFriendRequestRequest;
import dto.response.CancelFriendRequestResponse;
import dto.response.FriendResponse;
import dto.response.IncomingFriendRequestResponse;
import dto.response.OutgoingFriendRequestResponse;
import dto.response.RemoveFriendResponse;
import dto.response.SendFriendRequestResponse;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.sql.SQLException;
import java.util.List;
import services.FriendService;

/**
 *
 * @author OMAR
 */
public class FriendHandler {
    private final FriendService friendService = new FriendService();

    public void handleGetFriends(int userId, ObjectOutputStream out)
            throws IOException {

        FriendResponse response = new FriendResponse();

        try {
            List<FriendDTO> friends = friendService.getFriends(userId);

            response.setSuccess(true);
            response.setMessage("Friends loaded successfully");
            response.setFriends(friends);

        } catch (SQLException ex) {

            response.setSuccess(false);
            response.setMessage("Failed to retrieve friends");

            System.getLogger(FriendHandler.class.getName())
                    .log(System.Logger.Level.ERROR, "Could not retrieve friends", ex);
        }

        out.writeObject(response);
        out.flush();
    }
    
    public void handleSendFriendRequest(int requesterId, SendFriendRequestRequest request, ObjectOutputStream out){
        SendFriendRequestResponse response = new SendFriendRequestResponse();
        
        String message;
        try {
            message = friendService.sendFriendRequest(requesterId, request.getRecipientEmail());
            response.setMessage(message);
            response.setSuccess("Friend request sent successfully".equals(message));
        } catch (SQLException | IllegalArgumentException ex) {
    response.setSuccess(false);
    response.setMessage(ex.getMessage());
    ex.printStackTrace();
}
        
        try {
            out.writeObject(response);
            out.flush();
        } catch (IOException ex) {
            System.getLogger(FriendHandler.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
       
    }

    public void handleGetOutgoingRequests(int userId, ObjectOutputStream out) throws IOException {
        OutgoingFriendRequestResponse response = new OutgoingFriendRequestResponse();

        try {
            List<OutgoingFriendRequestDTO> requests =
                    friendService.getOutgoingRequests(userId);

            response.setSuccess(true);
            response.setMessage("Outgoing requests loaded successfully");
            response.setRequests(requests);

        } catch (SQLException | IllegalArgumentException ex) {

            response.setSuccess(false);
            response.setMessage(ex.getMessage());

            ex.printStackTrace();
        }

        out.writeObject(response);
        out.flush();
    }
    
    public void handleCancelOutgoingRequest(int userId, CancelFriendRequestRequest request, ObjectOutputStream out) throws IOException {
    CancelFriendRequestResponse response = new CancelFriendRequestResponse();

    try {
        boolean cancelled = friendService.cancelOutgoingRequest(
                request.getRequestId(), userId);

        response.setSuccess(cancelled);
        response.setMessage(cancelled ? "Friend request cancelled successfully" : "Request not found or already processed");

    } catch (SQLException | IllegalArgumentException ex) {
        response.setSuccess(false);
        response.setMessage(ex.getMessage());
        ex.printStackTrace();
    }

    out.writeObject(response);
    out.flush();
}
    
    public void handleGetIncomingRequests(int userId, ObjectOutputStream out) throws IOException {

    IncomingFriendRequestResponse response = new IncomingFriendRequestResponse();

    try {
        List<IncomingFriendRequestDTO> requests =
                friendService.getIncomingRequests(userId);

        response.setSuccess(true);
        response.setMessage("Incoming requests loaded successfully");
        response.setRequests(requests);

    } catch (SQLException | IllegalArgumentException ex) {

        response.setSuccess(false);
        response.setMessage(ex.getMessage());

        ex.printStackTrace();
    }

    out.writeObject(response);
    out.flush();
}
    
    public void handleAcceptIncomingRequest(int userId, AcceptFriendRequestRequest request, ObjectOutputStream out) throws IOException {
    FriendRequestActionResponse response = new FriendRequestActionResponse();
    try {
        boolean accepted = friendService.acceptIncomingRequest(
                request.getRequestId(), userId);

        response.setSuccess(accepted);
        response.setMessage(accepted ? "Friend request accepted successfully" : "Request not found or already processed");
    } catch (SQLException | IllegalArgumentException ex) {
        response.setSuccess(false);
        response.setMessage(ex.getMessage());
        ex.printStackTrace();
    }

    out.writeObject(response);
    out.flush();
}
    
    public void handleDeclineIncomingRequest(int userId, DeclineFriendRequestRequest request, ObjectOutputStream out) throws IOException {
    FriendRequestActionResponse response =
            new FriendRequestActionResponse();

    try {
        boolean declined = friendService.declineIncomingRequest(
                request.getRequestId(), userId);

        response.setSuccess(declined);
        response.setMessage(declined ? "Friend request declined successfully" : "Request not found or already processed");
    } catch (SQLException | IllegalArgumentException ex) {
        response.setSuccess(false);
        response.setMessage(ex.getMessage());
        ex.printStackTrace();
    }

    out.writeObject(response);
    out.flush();
}
    
    
public void handleRemoveFriend(int userId, RemoveFriendRequest request, ObjectOutputStream out) throws IOException {
    RemoveFriendResponse response = new RemoveFriendResponse();

    try {
        boolean removed = friendService.removeFriend( userId, request.getFriendId());
        response.setSuccess(removed);
        response.setMessage(removed ? "Friend removed successfully" : "Friendship not found");

    } catch (SQLException | IllegalArgumentException ex) {

        response.setSuccess(false);
        response.setMessage(ex.getMessage());
        ex.printStackTrace();
    }

    out.writeObject(response);
    out.flush();
}
}