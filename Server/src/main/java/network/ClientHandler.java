
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package network;

import handlers.friends.FriendHandler;
import java.io.EOFException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import dto.requests.NotificationRequest;
import handlers.notifications.NotificationHandler;
import dto.requests.ContributionRequest;
import handlers.contributions.ContributionHandler;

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

                System.out.println("Received from client: " + message);

                if (message instanceof NotificationRequest) {

                    NotificationRequest request = (NotificationRequest) message;

                    out.writeObject(NotificationHandler.handle(request));
                    out.reset();
                    out.flush();

                }
                else if (message instanceof ContributionRequest) {

                 out.writeObject(ContributionHandler.handle((ContributionRequest) message));
                 out.reset();
                 out.flush();

                 }
                else {

                    String command = (String) message;

                    if ("PING".equals(message)) {
                        out.writeObject("PONG");
                        out.flush();
                    }

                    switch (command) {
                        case "GET_FRIENDS":
                            int userId = 2;
                            friendHandler.handleGetFriends(userId, out);
                            break;

                        default:
                            throw new AssertionError();
                           
                    }
                }
            }

        } catch (EOFException | java.net.SocketException e) {
            System.out.println("Client disconnected");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
