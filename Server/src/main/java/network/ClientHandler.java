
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
import dto.requests.GetChatHistoryRequest;
import dto.requests.RemoveFriendRequest;
import dto.requests.SendChatMessageRequest;
import dto.requests.UpdateProfileRequest;
import dto.requests.VideoRequest;
import dto.requests.ProfileRequest;
import dto.requests.RegisterRequest;
import dto.requests.SendFriendRequestRequest;
import dto.requests.SecretChatRequest;

import dto.response.AddWishResponse;
import dto.response.GetWishesResponse;
import dto.response.ListResponse;
import dto.response.LoginResponse;
import dto.response.SecretChatResponse;

import com.iwish.shared.dto.SecretChatMessageDTO;
import com.iwish.shared.dto.ContributionItemDTO;
import com.iwish.shared.dto.ConversationDTO;
import com.iwish.server.dao.ContributionDAO;

import database.DatabaseConnection;

import handlers.ProfileHandler;
import handlers.UpdateProfileHandler;
import handlers.authentication.LoginHandler;
import handlers.authentication.RegisterHandler;
import handlers.chat.ChatHandler;
import handlers.chat.SecretChatHandler;
import handlers.friends.FriendHandler;
import handlers.notifications.NotificationHandler;
import handlers.catalog.CatalogHandler;
import handlers.contributions.ContributionHandler;
import handlers.contributions.VideoHandler;
import handlers.wishlist.ListHandler;
import handlers.wishlist.WishHandler;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.net.SocketException;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author shima
 */
public class ClientHandler {

    private final Socket client;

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

                        if (response instanceof LoginResponse loginResponse
                                && loginResponse.isSuccess()) {

                            currentUserId = loginResponse.getUserId();

                            System.out.println(
                                    "Logged in on this connection: user "
                                    + currentUserId
                            );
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

                    // =========================
                    // Secret Chat
                    // =========================

                    } else if (request instanceof SecretChatRequest secretChatRequest) {

                        SecretChatResponse secretChatResponse =
                                new SecretChatResponse();

                        int authenticatedUserId = userId();

                        if (authenticatedUserId <= 0) {

                            secretChatResponse.setSuccess(false);
                            secretChatResponse.setMessage(
                                    "Please login before using secret chat."
                            );

                        } else if (secretChatRequest.getAction()
                                == SecretChatRequest.Action.JOIN_AFTER_CONTRIBUTION) {

                            Long giftId = secretChatRequest.getGiftId();

                            if (giftId == null || giftId <= 0) {

                                secretChatResponse.setSuccess(false);
                                secretChatResponse.setMessage(
                                        "Invalid gift ID."
                                );

                            } else {

                                try (Connection con =
                                        DatabaseConnection.getConnection()) {

                                    ContributionDAO contributionDAO =
                                            new ContributionDAO(con);

                                    ContributionItemDTO item =
                                            contributionDAO.findItem(giftId);

                                    if (item == null) {

                                        secretChatResponse.setSuccess(false);
                                        secretChatResponse.setMessage(
                                                "Gift not found."
                                        );

                                    } else if (item.getOwnerId()
                                            == authenticatedUserId) {

                                        secretChatResponse.setSuccess(false);
                                        secretChatResponse.setMessage(
                                                "Gift owner cannot join the secret chat."
                                        );

                                    } else if (!contributionDAO.hasContributed(
                                            giftId, authenticatedUserId)) {

                                        secretChatResponse.setSuccess(false);
                                        secretChatResponse.setMessage(
                                                "You must contribute to join this secret chat."
                                        );

                                    } else {

                                        boolean added =
                                                SecretChatHandler.addMember(
                                                        giftId,
                                                        authenticatedUserId
                                                );

                                        secretChatResponse.setSuccess(true);

                                        secretChatResponse.setMessage(
                                                added
                                                        ? "You joined the secret chat successfully."
                                                        : "You are already a member of this secret chat."
                                        );
                                    }

                                } catch (Exception e) {

                                    e.printStackTrace();

                                    secretChatResponse.setSuccess(false);
                                    secretChatResponse.setMessage(
                                            "Failed to join secret chat."
                                    );
                                }
                            }

                        } else if (secretChatRequest.getAction()
                                == SecretChatRequest.Action.GET_CONVERSATIONS) {

                            try {

                                List<ConversationDTO> conversations =
                                        new ArrayList<>();

                                for (Long giftId :
                                        SecretChatHandler.getGiftIdsForMember(
                                                authenticatedUserId
                                        )) {

                                    ConversationDTO conversation =
                                            new ConversationDTO();

                                    conversation.setConversationId(
                                            "GIFT_" + giftId
                                    );

                                    conversation.setType(
                                            enums.ConversationType.SECRET_GROUP
                                    );

                                    conversation.setTitle(
                                            "Secret Group " + giftId
                                    );

                                    conversation.setSubtitle(
                                            "Private group chat"
                                    );

                                    conversation.setGiftId(giftId);
                                    conversation.setUnreadCount(0);

                                    conversation.setParticipantCount(
                                            SecretChatHandler.getMembers(
                                                    giftId
                                            ).size()
                                    );

                                    List<SecretChatHandler.StoredMessage> messages =
                                            SecretChatHandler.getMessagesForMember(
                                                    giftId,
                                                    authenticatedUserId
                                            );

                                    if (!messages.isEmpty()) {

                                        conversation.setLastMessage(
                                                messages.get(
                                                        messages.size() - 1
                                                ).getMessage()
                                        );
                                    }

                                    conversations.add(conversation);
                                }

                                secretChatResponse.setConversations(
                                        conversations
                                );

                                secretChatResponse.setSuccess(true);

                                secretChatResponse.setMessage(
                                        "Secret conversations loaded successfully."
                                );

                            } catch (IOException e) {

                                e.printStackTrace();

                                secretChatResponse.setSuccess(false);

                                secretChatResponse.setMessage(
                                        "Failed to load secret conversations: "
                                        + e.getMessage()
                                );
                            }

                        } else if (secretChatRequest.getAction()
                                == SecretChatRequest.Action.GET_MESSAGES) {

                            Long giftId = secretChatRequest.getGiftId();

                            if (giftId == null || giftId <= 0) {

                                secretChatResponse.setSuccess(false);
                                secretChatResponse.setMessage(
                                        "Invalid gift ID."
                                );

                            } else {

                                try {

                                    List<SecretChatHandler.StoredMessage> storedMessages =
                                            SecretChatHandler.getMessagesForMember(
                                                    giftId,
                                                    authenticatedUserId
                                            );

                                    List<SecretChatMessageDTO> messages =
                                            new ArrayList<>();

                                    for (SecretChatHandler.StoredMessage stored
                                            : storedMessages) {

                                        SecretChatMessageDTO messageDTO =
                                                new SecretChatMessageDTO();

                                        messageDTO.setMessageId(
                                                stored.getMessageId()
                                        );

                                        messageDTO.setConversationId(
                                                "GIFT_" + giftId
                                        );

                                        messageDTO.setSenderId(
                                                stored.getSenderId()
                                        );

                                        messageDTO.setSenderName(
                                                "User " + stored.getSenderId()
                                        );

                                        messageDTO.setMessage(
                                                stored.getMessage()
                                        );

                                        messageDTO.setTimestamp(
                                                stored.getTimestamp()
                                        );

                                        messages.add(messageDTO);
                                    }

                                    secretChatResponse.setSuccess(true);

                                    secretChatResponse.setMessage(
                                            "Messages loaded successfully."
                                    );

                                    secretChatResponse.setMessages(messages);

                                } catch (SecurityException e) {

                                    secretChatResponse.setSuccess(false);
                                    secretChatResponse.setMessage(
                                            "You are not a member of this secret chat."
                                    );

                                } catch (IOException e) {

                                    e.printStackTrace();

                                    secretChatResponse.setSuccess(false);
                                    secretChatResponse.setMessage(
                                            "Could not load secret chat messages."
                                    );
                                }
                            }

                        } else if (secretChatRequest.getAction()
                                == SecretChatRequest.Action.SEND_MESSAGE) {

                            Long giftId = secretChatRequest.getGiftId();
                            String message = secretChatRequest.getMessage();

                            if (giftId == null || giftId <= 0) {

                                secretChatResponse.setSuccess(false);
                                secretChatResponse.setMessage(
                                        "Invalid gift ID."
                                );

                            } else if (message == null || message.isBlank()) {

                                secretChatResponse.setSuccess(false);
                                secretChatResponse.setMessage(
                                        "Message cannot be empty."
                                );

                            } else {

                                try {

                                    SecretChatHandler.StoredMessage stored =
                                            SecretChatHandler.saveMessage(
                                                    giftId,
                                                    authenticatedUserId,
                                                    message.trim()
                                            );

                                    SecretChatMessageDTO messageDTO =
                                            new SecretChatMessageDTO();

                                    messageDTO.setMessageId(
                                            stored.getMessageId()
                                    );

                                    messageDTO.setConversationId(
                                            "GIFT_" + giftId
                                    );

                                    messageDTO.setSenderId(
                                            authenticatedUserId
                                    );

                                    messageDTO.setSenderName(
                                            "User " + authenticatedUserId
                                    );

                                    messageDTO.setMessage(
                                            stored.getMessage()
                                    );

                                    messageDTO.setTimestamp(
                                            stored.getTimestamp()
                                    );

                                    List<SecretChatMessageDTO> sentMessages =
                                            new ArrayList<>();

                                    sentMessages.add(messageDTO);

                                    secretChatResponse.setSuccess(true);

                                    secretChatResponse.setMessage(
                                            "Message sent successfully."
                                    );

                                    secretChatResponse.setMessages(
                                            sentMessages
                                    );

                                } catch (SecurityException e) {

                                    secretChatResponse.setSuccess(false);
                                    secretChatResponse.setMessage(
                                            "You are not a member of this secret chat."
                                    );

                                } catch (IllegalArgumentException e) {

                                    secretChatResponse.setSuccess(false);
                                    secretChatResponse.setMessage(
                                            e.getMessage()
                                    );

                                } catch (IOException e) {

                                    e.printStackTrace();

                                    secretChatResponse.setSuccess(false);
                                    secretChatResponse.setMessage(
                                            "Could not save your message."
                                    );
                                }
                            }

                        } else {

                            secretChatResponse.setSuccess(false);
                            secretChatResponse.setMessage(
                                    "This chat action is not implemented yet."
                            );
                        }

                        response = secretChatResponse;

                    // =========================
                    // Existing Video and Chat Features
                    // =========================

                    } else if (request instanceof VideoRequest videoRequest) {

                        response = VideoHandler.handle(videoRequest);

                    } else if (request instanceof SendChatMessageRequest sendChatMessageRequest){

                        chatHandler.handleSendMessage(
                                userId(),
                                sendChatMessageRequest,
                                out
                        );

                        continue;

                    } else if (request instanceof GetChatHistoryRequest historyRequest) {

                        chatHandler.handleGetChatHistory(
                                userId(),
                                historyRequest,
                                out
                        );

                        continue;

                    } else if (request instanceof CatalogRequest catalogRequest) {

                        response = catalogHandler.handle(catalogRequest);

                    } else if (request instanceof AddWishRequest addWishRequest) {

                        try {

                            response = wishHandler.handle(addWishRequest);

                        } catch (Exception e) {

                            e.printStackTrace();

                            response = AddWishResponse.error(
                                    "Server error. Please try again."
                            );
                        }

                    } else if (request instanceof GetWishesRequest getWishesRequest) {

                        try {

                            response = wishHandler.handle(getWishesRequest);

                        } catch (Exception e) {

                            e.printStackTrace();

                            response = GetWishesResponse.error(
                                    "Server error. Please try again."
                            );
                        }

                    } else if (request instanceof ListRequest listRequest) {

                        try {

                            response = listHandler.handle(listRequest);

                        } catch (Exception e) {

                            e.printStackTrace();

                            response = ListResponse.error(
                                    "Server error. Please try again."
                            );
                        }

                    } else if (request instanceof SendFriendRequestRequest sendRequest) {

                        if (!requireLogin(out)) continue;

                        friendHandler.handleSendFriendRequest(
                                userId(),
                                sendRequest,
                                out
                        );

                        continue;

                    } else if (request instanceof CancelFriendRequestRequest cancelRequest) {

                        friendHandler.handleCancelOutgoingRequest(
                                userId(),
                                cancelRequest,
                                out
                        );

                        continue;

                    } else if (request instanceof AcceptFriendRequestRequest acceptRequest) {

                        friendHandler.handleAcceptIncomingRequest(
                                userId(),
                                acceptRequest,
                                out
                        );

                        continue;

                    } else if (request instanceof DeclineFriendRequestRequest declineRequest) {

                        friendHandler.handleDeclineIncomingRequest(
                                userId(),
                                declineRequest,
                                out
                        );

                        continue;

                    } else if (request instanceof RemoveFriendRequest removeFriendRequest) {

                        friendHandler.handleRemoveFriend(
                                userId(),
                                removeFriendRequest,
                                out
                        );

                        continue;

                    } else if (request instanceof String command) {

                        if ("PING".equals(command)) {

                            response = "PONG";

                        } else if ("GET_FRIENDS".equals(command)) {

                            friendHandler.handleGetFriends(
                                    userId(),
                                    out
                            );

                            continue;

                        } else if ("GET_OUTGOING_REQUESTS".equals(command)) {

                            friendHandler.handleGetOutgoingRequests(
                                    userId(),
                                    out
                            );

                            continue;

                        } else if ("GET_INCOMING_REQUESTS".equals(command)) {

                            friendHandler.handleGetIncomingRequests(
                                    userId(),
                                    out
                            );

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
