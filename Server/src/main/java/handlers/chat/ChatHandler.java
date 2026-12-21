/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package handlers.chat;

import dto.requests.GetChatHistoryRequest;
import dto.requests.SendChatMessageRequest;
import dto.response.ChatHistoryResponse;
import dto.response.SendChatMessageResponse;
import java.io.IOException;
import java.io.ObjectOutputStream;
import services.ChatService;

/**
 *
 * @author OMAR
 */
public class ChatHandler {
    private final ChatService chatService = new ChatService();

    public void handleSendMessage(int senderId, SendChatMessageRequest request, ObjectOutputStream out) throws IOException {
        SendChatMessageResponse response = chatService.sendMessage(senderId, request);

        out.reset();
        out.writeObject(response);
        out.flush();
    }

    public void handleGetChatHistory(int userId, GetChatHistoryRequest request, ObjectOutputStream out) throws IOException {
        ChatHistoryResponse response = chatService.getChatHistory(userId, request);
        out.reset();
        out.writeObject(response);
        out.flush();
    }
}