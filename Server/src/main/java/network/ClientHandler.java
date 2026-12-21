
package network;

import dto.requests.LoginRequest;
import dto.response.LoginResponse;
import dto.requests.RegisterRequest;
import dto.requests.ProfileRequest;
import dto.requests.NotificationRequest;
import dto.requests.ContributionRequest;
import dto.requests.UpdateProfileRequest;
import dto.requests.SecretChatRequest;

import dto.response.SecretChatResponse;
import dto.response.FriendResponse;

import com.iwish.shared.dto.SecretChatMessageDTO;
import com.iwish.server.dao.ContributionDAO;
import com.iwish.shared.dto.ContributionItemDTO;

import handlers.UpdateProfileHandler;
import handlers.authentication.LoginHandler;
import handlers.authentication.RegisterHandler;
import handlers.ProfileHandler;
import handlers.friends.FriendHandler;
import handlers.notifications.NotificationHandler;
import handlers.contributions.ContributionHandler;
import handlers.chat.SecretChatHandler;

import database.DatabaseConnection;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.net.SocketException;
import java.sql.Connection;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;

public class ClientHandler {

    private final Socket client;

    private static final Map<String, Integer> ACTIVE_SESSIONS =
            new ConcurrentHashMap<>();

    private final LoginHandler loginHandler = new LoginHandler();
    private final RegisterHandler registerHandler = new RegisterHandler();
    private final ProfileHandler profileHandler = new ProfileHandler();
    private final FriendHandler friendHandler = new FriendHandler();

    private final UpdateProfileHandler updateProfileHandler =
            new UpdateProfileHandler();

    public ClientHandler(Socket client) {
        this.client = client;
    }

    private int getAuthenticatedUserId(String token) {

        if (token == null || token.isBlank()) {
            return -1;
        }

        return ACTIVE_SESSIONS.getOrDefault(token, -1);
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

                    System.out.println(
                            "Received from client: " + request
                    );

                    Object response;

                    if (request instanceof LoginRequest loginRequest) {

                        LoginResponse loginResponse =
                                loginHandler.handleLogin(loginRequest);

                        if (loginResponse.isSuccess()
                                && loginResponse.getUserId() > 0) {

                            String token = UUID.randomUUID().toString();

                            ACTIVE_SESSIONS.put(
                                    token,
                                    loginResponse.getUserId()
                            );

                            loginResponse.setSessionToken(token);
                        }

                        response = loginResponse;

                    } else if (request instanceof RegisterRequest registerRequest) {

                        response =
                                registerHandler.handleRegister(registerRequest);

                    } else if (request instanceof ProfileRequest profileRequest) {

                        response =
                                profileHandler.handleGetProfile(profileRequest);

                    } else if (request instanceof UpdateProfileRequest updateRequest) {

                        response =
                                updateProfileHandler.handleUpdateProfile(updateRequest);

                    } else if (request instanceof NotificationRequest notificationRequest) {

                        response =
                                NotificationHandler.handle(notificationRequest);

                    } else if (request instanceof ContributionRequest contributionRequest) {

                        response =
                                ContributionHandler.handle(contributionRequest);

                    } else if (request instanceof SecretChatRequest secretChatRequest) {

                        SecretChatResponse secretChatResponse =
                                new SecretChatResponse();

                        int authenticatedUserId =
                                getAuthenticatedUserId(
                                        secretChatRequest.getSessionToken()
                                );

                        if (authenticatedUserId <= 0) {

                            secretChatResponse.setSuccess(false);
                            secretChatResponse.setMessage(
                                    "Unauthorized: Invalid session."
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

                                List<com.iwish.shared.dto.ConversationDTO> conversations
                                        = new ArrayList<>();

                                for (Long giftId :
                                        SecretChatHandler.getGiftIdsForMember(
                                                authenticatedUserId)) {

                                    com.iwish.shared.dto.ConversationDTO conversation
                                            = new com.iwish.shared.dto.ConversationDTO();

                                    conversation.setConversationId("GIFT_" + giftId);
                                    conversation.setType(enums.ConversationType.SECRET_GROUP);
                                    conversation.setTitle("Secret Group " + giftId);
                                    conversation.setSubtitle("Private group chat");
                                    conversation.setGiftId(giftId);
                                    conversation.setUnreadCount(0);

                                    conversation.setParticipantCount(
                                            SecretChatHandler.getMembers(giftId).size()
                                    );

                                    List<SecretChatHandler.StoredMessage> messages
                                            = SecretChatHandler.getMessagesForMember(
                                                    giftId,
                                                    authenticatedUserId
                                            );

                                    if (!messages.isEmpty()) {
                                        conversation.setLastMessage(
                                                messages.get(messages.size() - 1).getMessage()
                                        );
                                    }

                                    conversations.add(conversation);
                                }

                                secretChatResponse.setConversations(conversations);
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
                                    secretChatResponse.setMessages(sentMessages);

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

                    } else if (request instanceof String friendsRequest
                            && friendsRequest.startsWith("GET_FRIENDS:")) {

                        String token = friendsRequest.substring(
                                "GET_FRIENDS:".length()
                        );

                        int authenticatedUserId =
                                getAuthenticatedUserId(token);

                        if (authenticatedUserId <= 0) {

                            FriendResponse friendResponse =
                                    new FriendResponse();

                            friendResponse.setSuccess(false);
                            friendResponse.setMessage(
                                    "Unauthorized: Invalid session."
                            );
                            friendResponse.setFriends(new ArrayList<>());

                            out.reset();
                            out.writeObject(friendResponse);
                            out.flush();

                        } else {

                            friendHandler.handleGetFriends(
                                    authenticatedUserId,
                                    out
                            );
                        }

                        continue;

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
