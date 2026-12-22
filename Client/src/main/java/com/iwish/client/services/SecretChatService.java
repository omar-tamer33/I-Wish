package com.iwish.client.services;

import com.iwish.client.network.ServerConnection;
import dto.requests.SecretChatRequest;
import dto.response.SecretChatResponse;
import java.io.IOException;

public class SecretChatService {

    public SecretChatResponse getConversations() throws IOException, ClassNotFoundException {
        return send(SecretChatRequest.Action.GET_CONVERSATIONS, null, null);
    }

    public SecretChatResponse getMessages(long giftId) throws IOException, ClassNotFoundException {
        return send(SecretChatRequest.Action.GET_MESSAGES, giftId, null);
    }

    public SecretChatResponse sendMessage(long giftId, String text) throws IOException, ClassNotFoundException {
        return send(SecretChatRequest.Action.SEND_MESSAGE, giftId, text);
    }

    private SecretChatResponse send(SecretChatRequest.Action action, Long giftId, String text)
            throws IOException, ClassNotFoundException {
        SecretChatRequest request = new SecretChatRequest(action);
        request.setGiftId(giftId);
        request.setMessage(text);
        Object response = ServerConnection.send(request);
        if (response instanceof SecretChatResponse secret) {
            if (!secret.isSuccess()) throw new IOException(secret.getMessage());
            return secret;
        }
        throw new IOException("Invalid response from server.");
    }
}
