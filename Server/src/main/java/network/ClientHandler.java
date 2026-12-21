package network;

import dto.requests.AcceptFriendRequestRequest;
import dto.requests.CancelFriendRequestRequest;
import dto.requests.DeclineFriendRequestRequest;
import dto.requests.SendFriendRequestRequest;
import dto.requests.LoginRequest;
import dto.requests.RegisterRequest;
import dto.requests.ProfileRequest;
import dto.requests.NotificationRequest;
import dto.requests.ContributionRequest;
import dto.requests.UpdateProfileRequest;
import dto.requests.VideoRequest;
import dto.response.LoginResponse;                         // CONFIRM this import path

import handlers.UpdateProfileHandler;
import handlers.authentication.LoginHandler;
import handlers.authentication.RegisterHandler;
import handlers.ProfileHandler;
import handlers.friends.FriendHandler;
import handlers.notifications.NotificationHandler;
import handlers.contributions.ContributionHandler;
import handlers.contributions.VideoHandler;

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

    // The user who logged in on THIS connection. -1 means nobody has logged in yet.
    private int currentUserId = -1;

    // TEST ONLY: put a user id here (1, 4...) to test the friends screens without logging in.
    // Keep it -1 when you push.
    private static final int TEST_USER_ID = -1;

    public ClientHandler(Socket client) {
        this.client = client;
    }

    private int userId() {
        return currentUserId > 0 ? currentUserId : TEST_USER_ID;
    }

    /** Friends calls need a logged-in user. Answers "NOT_LOGGED_IN" and returns false if there is none. */
    private boolean requireLogin(ObjectOutputStream out) throws IOException {
        if (userId() > 0) {
            return true;
        }
        out.reset();
        out.writeObject("NOT_LOGGED_IN");
        out.flush();
        return false;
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

                        // remember who logged in on this connection
                        // CONFIRM these names: use what your LoginResponse really has
                        if (response instanceof LoginResponse loginResponse && loginResponse.isSuccess()) {
                            currentUserId = loginResponse.getUserId();
                            System.out.println("Logged in on this connection: user " + currentUserId);
                        }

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

                    } else if (request instanceof VideoRequest videoRequest) {

                        response = VideoHandler.handle(videoRequest);

                    } else if (request instanceof SendFriendRequestRequest sendRequest) {

                        if (!requireLogin(out)) continue;
                        friendHandler.handleSendFriendRequest(userId(), sendRequest, out);
                        continue;

                    } else if (request instanceof CancelFriendRequestRequest cancelRequest) {

                        if (!requireLogin(out)) continue;
                        friendHandler.handleCancelOutgoingRequest(userId(), cancelRequest, out);
                        continue;

                    } else if (request instanceof AcceptFriendRequestRequest acceptRequest) {

                        if (!requireLogin(out)) continue;
                        friendHandler.handleAcceptIncomingRequest(userId(), acceptRequest, out);
                        continue;

                    } else if (request instanceof DeclineFriendRequestRequest declineRequest) {

                        if (!requireLogin(out)) continue;
                        friendHandler.handleDeclineIncomingRequest(userId(), declineRequest, out);
                        continue;

                    } else if (request instanceof String command) {

                        if ("PING".equals(command)) {

                            response = "PONG";

                        } else if ("GET_FRIENDS".equals(command)) {

                            if (!requireLogin(out)) continue;
                            friendHandler.handleGetFriends(userId(), out);
                            continue;

                        } else if ("GET_OUTGOING_REQUESTS".equals(command)) {

                            if (!requireLogin(out)) continue;
                            friendHandler.handleGetOutgoingRequests(userId(), out);
                            continue;

                        } else if ("GET_INCOMING_REQUESTS".equals(command)) {

                            if (!requireLogin(out)) continue;
                            friendHandler.handleGetIncomingRequests(userId(), out);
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