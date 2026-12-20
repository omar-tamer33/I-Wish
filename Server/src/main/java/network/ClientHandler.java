
package network;

import dto.requests.LoginRequest;
import dto.requests.RegisterRequest;
import dto.requests.ProfileRequest;
import dto.requests.NotificationRequest;
import dto.requests.ContributionRequest;
import dto.requests.UpdateProfileRequest;
import handlers.UpdateProfileHandler;

import handlers.authentication.LoginHandler;
import handlers.authentication.RegisterHandler;
import handlers.ProfileHandler;
import handlers.friends.FriendHandler;
import handlers.notifications.NotificationHandler;
import handlers.contributions.ContributionHandler;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.net.SocketException;

public class ClientHandler {

    private final Socket client;

    private final LoginHandler loginHandler = new LoginHandler();
    private final RegisterHandler registerHandler = new RegisterHandler();
    private final ProfileHandler profileHandler = new ProfileHandler();
    private final FriendHandler friendHandler = new FriendHandler();
    private final UpdateProfileHandler updateProfileHandler = new UpdateProfileHandler();

    public ClientHandler(Socket client) {
        this.client = client;
    }

    public void serve() {

        try (
            Socket socket = client;
            ObjectOutputStream out =
                    new ObjectOutputStream(socket.getOutputStream())
        ) {

            out.flush();

            try (ObjectInputStream in =
                    new ObjectInputStream(socket.getInputStream())) {

                while (true) {

                    Object request;

                    try {
                        request = in.readObject();
                    } catch (EOFException e) {
                        break;
                    }

                    System.out.println("Received from client: " + request);

                    Object response;

                    if (request instanceof LoginRequest loginRequest) {

                        response = loginHandler.handleLogin(loginRequest);

                    } else if (request instanceof RegisterRequest registerRequest) {

                        response = registerHandler.handleRegister(registerRequest);

                    } else if (request instanceof ProfileRequest profileRequest) {

                        response = profileHandler.handleGetProfile(profileRequest);
                        
                    } else if (request instanceof UpdateProfileRequest updateRequest) {

                        response = updateProfileHandler.handleUpdateProfile(updateRequest);

                    } else if (request instanceof NotificationRequest notificationRequest) {

                        response = NotificationHandler.handle(notificationRequest);

                    } else if (request instanceof ContributionRequest contributionRequest) {

                        response = ContributionHandler.handle(contributionRequest);

                    } else if (request instanceof String command) {

                        if ("PING".equals(command)) {

                            response = "PONG";

                        } else if ("GET_FRIENDS".equals(command)) {

                            int userId = 2;

                            out.reset();
                            friendHandler.handleGetFriends(userId, out);
                            continue;

                        } else {

                            throw new IOException(
                                    "Unsupported command: " + command
                            );
                        }

                    } else {

                        throw new IOException(
                                "Unsupported request type: "
                                + (request == null
                                    ? "null"
                                    : request.getClass().getName())
                        );
                    }

                    out.reset();
                    out.writeObject(response);
                    out.flush();
                }
            }

        } catch (SocketException e) {

            System.out.println("Client disconnected.");

        } catch (ClassNotFoundException e) {

            System.out.println(
                    "Unknown request object: " + e.getMessage()
            );

        } catch (IOException e) {

            System.out.println(
                    "Client communication error: " + e.getMessage()
            );
        }
    }
}
