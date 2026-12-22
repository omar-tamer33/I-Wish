package handlers.chat;

import com.iwish.server.dao.ContributionDAO;
import com.iwish.shared.dto.ContributionItemDTO;
import com.iwish.shared.dto.ConversationDTO;
import com.iwish.shared.dto.SecretChatMessageDTO;
import database.DatabaseConnection;
import dto.requests.SecretChatRequest;
import dto.response.SecretChatResponse;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Answers secret chat requests for the user logged in on this connection. */
public final class SecretChatRequestHandler {

    private SecretChatRequestHandler() {
    }

    public static SecretChatResponse handle(int userId, SecretChatRequest request) {
        SecretChatResponse response = new SecretChatResponse();
        if (userId <= 0) {
            response.setMessage("Please sign in again.");
            return response;
        }
        try (Connection con = DatabaseConnection.getConnection()) {
            switch (request.getAction()) {
                case GET_CONVERSATIONS -> {
                    List<ConversationDTO> list = new ArrayList<>();
                    ContributionDAO dao = new ContributionDAO(con);
                    for (long giftId : SecretChatHandler.getGiftIdsForMember(userId)) {
                        ContributionItemDTO item = dao.findItem(giftId);
                        if (item == null || item.getOwnerId() == userId) continue;
                        ConversationDTO conversation = new ConversationDTO();
                        conversation.setGiftId(giftId);
                        conversation.setTitle(item.getGiftName() + " - " + item.getOwnerName());
                        list.add(conversation);
                    }
                    response.setConversations(list);
                }
                case GET_MESSAGES -> {
                    List<SecretChatMessageDTO> messages = new ArrayList<>();
                    for (SecretChatHandler.StoredMessage stored
                            : SecretChatHandler.getMessagesForMember(request.getGiftId(), userId)) {
                        SecretChatMessageDTO message = new SecretChatMessageDTO();
                        message.setMessageId(stored.getMessageId());
                        message.setSenderId(stored.getSenderId());
                        message.setSenderName(stored.getSenderId() == userId
                                ? "You" : nameOf(con, stored.getSenderId()));
                        message.setMessage(stored.getMessage());
                        message.setTimestamp(stored.getTimestamp());
                        messages.add(message);
                    }
                    response.setMessages(messages);
                }
                case SEND_MESSAGE ->
                    SecretChatHandler.saveMessage(request.getGiftId(), userId, request.getMessage());
                default -> {
                    response.setMessage("Unsupported action.");
                    return response;
                }
            }
            response.setSuccess(true);
        } catch (Exception e) {
            e.printStackTrace();
            response.setMessage(e.getMessage());
        }
        return response;
    }

    private static String nameOf(Connection con, int userId) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("SELECT full_name FROM users WHERE id = ?")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : "Member";
            }
        }
    }
}
