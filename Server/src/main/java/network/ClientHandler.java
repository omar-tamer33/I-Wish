/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package network;

import dto.requests.AcceptFriendRequestRequest;
import dto.requests.CancelFriendRequestRequest;
import dto.requests.DeclineFriendRequestRequest;
import dto.requests.SendFriendRequestRequest;
import handlers.friends.FriendHandler;
import java.io.EOFException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
/**
 *
 * @author shima
 */



public class ClientHandler {

    private final Socket client;
    private final FriendHandler friendHandler = new FriendHandler();

    public ClientHandler(Socket client) {
        this.client = client;
    }

    public void serve() {

        try (client;
             ObjectOutputStream out = new ObjectOutputStream(client.getOutputStream());
             ObjectInputStream in = new ObjectInputStream(client.getInputStream())) {

            out.flush();

            while (true) {
                Object message = in.readObject();

                
                 if ("GET_FRIENDS".equals(message)) {

                    int userId = 4;

                    friendHandler.handleGetFriends(userId, out);
                    continue;
                }

                if (message instanceof SendFriendRequestRequest) {

                    SendFriendRequestRequest request = (SendFriendRequestRequest) message;

                    int userId = 2;

                    friendHandler.handleSendFriendRequest(
                            userId,
                            request,
                            out
                    );

                }
                
                if ("GET_OUTGOING_REQUESTS".equals(message)) {
                    int userId = 2;
                    friendHandler.handleGetOutgoingRequests(userId, out);
                    continue;
                }
                
                if (message instanceof CancelFriendRequestRequest) {
                    CancelFriendRequestRequest request = (CancelFriendRequestRequest) message;
                    int userId = 2;
                    friendHandler.handleCancelOutgoingRequest(userId, request, out);
                    continue;
                }
                
                if ("GET_INCOMING_REQUESTS".equals(message)) {
                    int userId = 4;
                    friendHandler.handleGetIncomingRequests(userId, out);
                    continue;
                }
                
                if (message instanceof AcceptFriendRequestRequest) {
                    AcceptFriendRequestRequest request = (AcceptFriendRequestRequest) message;
                    int userId = 4;
                    friendHandler.handleAcceptIncomingRequest(userId, request, out);
                    continue;
                }
                
                if (message instanceof DeclineFriendRequestRequest) {
                    DeclineFriendRequestRequest request = (DeclineFriendRequestRequest) message;
                    int userId = 4;
                    friendHandler.handleDeclineIncomingRequest(userId, request, out);
                    continue;
                }
            }
        } catch (EOFException | java.net.SocketException e) {
            
            System.out.println("Client disconnected");
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
