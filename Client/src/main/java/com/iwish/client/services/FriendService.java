
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.client.services;

import com.iwish.client.network.ServerConnection;
import com.iwish.client.utils.Session;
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
import java.util.List;

/**
 *
 * @author OMAR
 */
public class FriendService {

    public FriendService() {
    }

    public List<FriendDTO> getFriends() throws IOException, ClassNotFoundException {

        String token = Session.getSessionToken();

        if (token == null || token.isBlank()) {
            throw new IOException("You are not logged in.");
        }

        Object received = ServerConnection.send(
                "GET_FRIENDS:" + token
        );

        if (!(received instanceof FriendResponse)) {
            throw new IOException("Invalid response from server");
        }

        FriendResponse response = (FriendResponse) received;

        if (!response.isSuccess()) {
            throw new IOException(response.getMessage());
        }

        return response.getFriends();
    }

    public SendFriendRequestResponse sendFriendRequest(String email)
            throws IOException, ClassNotFoundException {

        SendFriendRequestRequest request = new SendFriendRequestRequest(email);

        Object received = ServerConnection.send(request);

        if (!(received instanceof SendFriendRequestResponse)) {
            throw new IOException("Invalid response from the server");
        }

        return (SendFriendRequestResponse) received;
    }

    public List<OutgoingFriendRequestDTO> getOutgoingRequests()
            throws IOException, ClassNotFoundException {

        Object received = ServerConnection.send("GET_OUTGOING_REQUESTS");

        if (!(received instanceof OutgoingFriendRequestResponse)) {
            throw new IOException("Invalid response from server");
        }

        OutgoingFriendRequestResponse response =
                (OutgoingFriendRequestResponse) received;

        if (!response.isSuccess()) {
            throw new IOException(response.getMessage());
        }

        return response.getRequests();
    }

    public CancelFriendRequestResponse cancelOutgoingRequest(int requestId)
            throws IOException, ClassNotFoundException {

        CancelFriendRequestRequest request =
                new CancelFriendRequestRequest(requestId);

        Object received = ServerConnection.send(request);

        if (!(received instanceof CancelFriendRequestResponse)) {
            throw new IOException("Invalid response from server");
        }

        CancelFriendRequestResponse response =
                (CancelFriendRequestResponse) received;

        return response;
    }

    public List<IncomingFriendRequestDTO> getIncomingRequests()
            throws IOException, ClassNotFoundException {

        Object received = ServerConnection.send("GET_INCOMING_REQUESTS");

        if (!(received instanceof IncomingFriendRequestResponse)) {
            throw new IOException("Invalid response from server");
        }

        IncomingFriendRequestResponse response =
                (IncomingFriendRequestResponse) received;

        if (!response.isSuccess()) {
            throw new IOException(response.getMessage());
        }

        return response.getRequests();
    }

    public FriendRequestActionResponse acceptIncomingRequest(int requestId)
            throws IOException, ClassNotFoundException {

        AcceptFriendRequestRequest request =
                new AcceptFriendRequestRequest(requestId);

        Object received = ServerConnection.send(request);

        if (!(received instanceof FriendRequestActionResponse)) {
            throw new IOException("Invalid response from server");
        }

        return (FriendRequestActionResponse) received;
    }

    public FriendRequestActionResponse declineIncomingRequest(int requestId)
            throws IOException, ClassNotFoundException {

        DeclineFriendRequestRequest request =
                new DeclineFriendRequestRequest(requestId);

        Object received = ServerConnection.send(request);

        if (!(received instanceof FriendRequestActionResponse)) {
            throw new IOException("Invalid response from server");
        }

        return (FriendRequestActionResponse) received;
    }

    public RemoveFriendResponse removeFriend(int friendId)
            throws IOException, ClassNotFoundException {

        RemoveFriendRequest request = new RemoveFriendRequest(friendId);

        Object received = ServerConnection.send(request);

        if (!(received instanceof RemoveFriendResponse)) {
            throw new IOException("Invalid response from server");
        }

        return (RemoveFriendResponse) received;
    }
}
