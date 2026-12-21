/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package services;

import com.iwish.shared.dto.ChatMessageDTO;
import dto.requests.GetChatHistoryRequest;
import dto.requests.SendChatMessageRequest;
import dto.response.ChatHistoryResponse;
import dto.response.SendChatMessageResponse;
import java.time.LocalDateTime;
import java.util.List;
import storage.ChatFileStorage;

/**
 *
 * @author OMAR
 */
public class ChatService {
    private final ChatFileStorage chatStorage = new ChatFileStorage();
    private final FriendService friendService = new FriendService();

    public SendChatMessageResponse sendMessage(int senderId, SendChatMessageRequest request) {
        try {
            if (senderId <= 0 || request == null) {
                return new SendChatMessageResponse(false, "Invalid message request.");
            }

            int receiverId = request.getReceiverId();
            String message = request.getMessage();

            if (message == null || message.isBlank()) {
                return new SendChatMessageResponse(false, "Message cannot be empty.");
            }

            if (message.length() > 5000) {
                return new SendChatMessageResponse(false, "Message is too long.");
            }

            if (!friendService.isFriend(senderId, receiverId)) {
                return new SendChatMessageResponse(false, "You can only message your friends.");
            }

            ChatMessageDTO chatMessage = new ChatMessageDTO(
                    senderId,
                    receiverId,
                    message.trim(),
                    LocalDateTime.now()
            );

            chatStorage.saveMessage(senderId, receiverId, chatMessage);

            return new SendChatMessageResponse(true, "Message sent successfully.");

        } catch (Exception e) {
            e.printStackTrace();
            return new SendChatMessageResponse(false, "Failed to send message.");
        }
    }

    public ChatHistoryResponse getChatHistory(int userId, GetChatHistoryRequest request) {

        try {
            if (userId <= 0 || request == null) {
                return new ChatHistoryResponse(false, "Invalid request.", null);
            }

            int friendId = request.getFriendId();

            if (!friendService.isFriend(userId, friendId)) {
                return new ChatHistoryResponse(false, "You can only view chats with your friends.", null);
            }

            List<ChatMessageDTO> messages = chatStorage.getMessages(userId, friendId);

            return new ChatHistoryResponse(true, "Chat history loaded successfully.", messages);

        } catch (Exception e) {
            e.printStackTrace();
            return new ChatHistoryResponse(false, "Failed to load chat history.", null);
        }
    }
}
