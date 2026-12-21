package network;

import dto.requests.AcceptFriendRequestRequest;
import dto.requests.AddWishRequest;
import dto.requests.CancelFriendRequestRequest;
import dto.requests.CatalogRequest;
import dto.requests.ContributionRequest;
import dto.requests.DeclineFriendRequestRequest;
import dto.requests.GetWishesRequest;
import dto.requests.ListRequest;
import dto.requests.LoginRequest;
import dto.requests.NotificationRequest;
import dto.requests.ContributionRequest;
import dto.requests.GetChatHistoryRequest;
import dto.requests.RemoveFriendRequest;
import dto.requests.SendChatMessageRequest;
import dto.requests.UpdateProfileRequest;
import dto.requests.VideoRequest;
import dto.requests.ProfileRequest;
import dto.requests.RegisterRequest;
import dto.requests.RemoveFriendRequest;
import dto.requests.SendFriendRequestRequest;
import dto.requests.UpdateProfileRequest;
import dto.requests.VideoRequest;
import dto.response.AddWishResponse;
import dto.response.GetWishesResponse;
import dto.response.ListResponse;
import dto.response.LoginResponse;

import handlers.ProfileHandler;
import handlers.UpdateProfileHandler;
import handlers.authentication.LoginHandler;
import handlers.authentication.RegisterHandler;
import handlers.ProfileHandler;
import handlers.chat.ChatHandler;
import handlers.friends.FriendHandler;
import handlers.notifications.NotificationHandler;
import handlers.catalog.CatalogHandler;
import handlers.contributions.ContributionHandler;
import handlers.contributions.VideoHandler;
import handlers.friends.FriendHandler;
import handlers.notifications.NotificationHandler;
import handlers.wishlist.ListHandler;
import handlers.wishlist.WishHandler;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.net.SocketException;

/**
 *
 * @author shima
 */
public class ClientHandler {

    private final Socket client;
    private int authenticatedUserId = -1;

    private final LoginHandler loginHandler = new LoginHandler();
    private final RegisterHandler registerHandler = new RegisterHandler();
    private final ProfileHandler profileHandler = new ProfileHandler();
    private final UpdateProfileHandler updateProfileHandler = new UpdateProfileHandler();
    private final ChatHandler chatHandler = new ChatHandler();
    private final FriendHandler friendHandler = new FriendHandler();
    private final CatalogHandler catalogHandler = new CatalogHandler();
    private final WishHandler wishHandler = new WishHandler();
    private final ListHandler listHandler = new ListHandler();

    private int currentUserId = -1;

    private static final int TEST_USER_ID = -1;

    public ClientHandler(Socket client) {
        this.client = client;
    }

    private int userId() {
        return currentUserId > 0 ? currentUserId : TEST_USER_ID;
    }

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
                        if (response instanceof LoginResponse loginResponse && loginResponse.isSuccess()) {
                            
                            authenticatedUserId = loginResponse.getUserId();
                            System.out.println("Auth user Id: " + authenticatedUserId);
                        }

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

                    } else if (request instanceof SendChatMessageRequest sendChatMessageRequest){
                        
                        chatHandler.handleSendMessage(authenticatedUserId, sendChatMessageRequest, out);
                        continue;
                    } else if (request instanceof GetChatHistoryRequest historyRequest) {
                        
                        chatHandler.handleGetChatHistory(authenticatedUserId, historyRequest, out);
                        continue;
                    } else if (request instanceof SendFriendRequestRequest sendRequest) {

                        friendHandler.handleSendFriendRequest(authenticatedUserId, sendRequest, out);
                    } else if (request instanceof CatalogRequest catalogRequest) {

                        response = catalogHandler.handle(catalogRequest);

                    } else if (request instanceof AddWishRequest addWishRequest) {

                        try {
                            response = wishHandler.handle(addWishRequest);
                        } catch (Exception e) {
                            e.printStackTrace();
                            response = AddWishResponse.error("Server error. Please try again.");
                        }

                    } else if (request instanceof GetWishesRequest getWishesRequest) {

                        try {
                            response = wishHandler.handle(getWishesRequest);
                        } catch (Exception e) {
                            e.printStackTrace();
                            response = GetWishesResponse.error("Server error. Please try again.");
                        }

                    } else if (request instanceof ListRequest listRequest) {

                        try {
                            response = listHandler.handle(listRequest);
                        } catch (Exception e) {
                            e.printStackTrace();
                            response = ListResponse.error("Server error. Please try again.");
                        }

                    } else if (request instanceof SendFriendRequestRequest sendRequest) {

                        if (!requireLogin(out)) continue;
                        friendHandler.handleSendFriendRequest(userId(), sendRequest, out);
                        continue;

                    } else if (request instanceof CancelFriendRequestRequest cancelRequest) {

                        friendHandler.handleCancelOutgoingRequest(authenticatedUserId, cancelRequest, out);
                        continue;

                    } else if (request instanceof AcceptFriendRequestRequest acceptRequest) {

                        friendHandler.handleAcceptIncomingRequest(authenticatedUserId, acceptRequest, out);
                        continue;

                    } else if (request instanceof DeclineFriendRequestRequest declineRequest) {

                        friendHandler.handleDeclineIncomingRequest(authenticatedUserId, declineRequest, out);
                        continue;

                    } else if (request instanceof RemoveFriendRequest removeFriendRequest) {
                        friendHandler.handleRemoveFriend(authenticatedUserId, removeFriendRequest, out);
                        continue;

                    } else if (request instanceof String command) {

                        if ("PING".equals(command)) {

                            response = "PONG";

                        } else if ("GET_FRIENDS".equals(command)) {

                            friendHandler.handleGetFriends(authenticatedUserId, out);
                            continue;

                        } else if ("GET_OUTGOING_REQUESTS".equals(command)) {

                            friendHandler.handleGetOutgoingRequests(authenticatedUserId, out);
                            continue;

                        } else if ("GET_INCOMING_REQUESTS".equals(command)) {

                            friendHandler.handleGetIncomingRequests(authenticatedUserId, out);
                            continue;

                        } else {

                            throw new IOException("Unsupported command: " + command);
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

            System.out.println("Unknown request object: " + e.getMessage());

        } catch (IOException e) {

            System.out.println("Client communication error: " + e.getMessage());
        }
    }
}