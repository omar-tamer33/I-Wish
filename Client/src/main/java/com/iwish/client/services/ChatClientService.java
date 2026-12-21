/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.client.services;

import com.iwish.client.network.ServerConnection;
import com.iwish.shared.dto.ChatMessageDTO;
import dto.requests.GetChatHistoryRequest;
import dto.requests.SendChatMessageRequest;
import dto.response.ChatHistoryResponse;
import dto.response.SendChatMessageResponse;
import java.io.IOException;
import java.util.List;

/**
 *
 * @author OMAR
 */
public class ChatClientService {
    
    public SendChatMessageResponse sendMessage(int receiverId, String message)
            throws IOException, ClassNotFoundException {
        SendChatMessageRequest request = new SendChatMessageRequest(receiverId, message);

        Object received = ServerConnection.send(request);

        if (!(received instanceof SendChatMessageResponse)) {
            throw new IOException("Invalid send message response.");
        }

        return (SendChatMessageResponse) received;
    }

    public List<ChatMessageDTO> getChatHistory(int friendId)
            throws IOException, ClassNotFoundException {

        GetChatHistoryRequest request = new GetChatHistoryRequest(friendId);

        Object received = ServerConnection.send(request);

        if (!(received instanceof ChatHistoryResponse)) {
            throw new IOException("Invalid chat history response.");
        }

        ChatHistoryResponse response = (ChatHistoryResponse) received;

        if (!response.isSuccess()) {
            throw new IOException(response.getMessage());
        }

        return response.getMessages();
    }
}