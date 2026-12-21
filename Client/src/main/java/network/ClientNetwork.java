
package network;

import com.iwish.client.network.ServerConnection;
import com.iwish.client.utils.Session;

import dto.requests.LoginRequest;
import dto.requests.RegisterRequest;
import dto.requests.ProfileRequest;
import dto.requests.UpdateProfileRequest;
import dto.requests.SecretChatRequest;

import dto.response.LoginResponse;
import dto.response.RegisterResponse;
import dto.response.ProfileResponse;
import dto.response.UpdateProfileResponse;
import dto.response.SecretChatResponse;

import java.io.IOException;

public class ClientNetwork {

    private Object sendRequest(Object request) throws IOException {

        try {
            return ServerConnection.send(request);

        } catch (ClassNotFoundException e) {
            throw new IOException(
                    "Could not read server response.", e
            );
        }
    }

    // =========================
    // Existing Client Requests
    // =========================

    public LoginResponse login(String email, String password)
            throws IOException {

        LoginRequest request =
                new LoginRequest(email, password);

        Object response = sendRequest(request);

        if (response instanceof LoginResponse) {
            return (LoginResponse) response;
        }

        throw new IOException("Invalid login response from server.");
    }

    public RegisterResponse register(RegisterRequest request)
            throws IOException {

        Object response = sendRequest(request);

        if (response instanceof RegisterResponse) {
            return (RegisterResponse) response;
        }

        throw new IOException(
                "Invalid registration response from server."
        );
    }

    public ProfileResponse getProfile(int userId)
            throws IOException {

        ProfileRequest request =
                new ProfileRequest(userId);

        Object response = sendRequest(request);

        if (response instanceof ProfileResponse) {
            return (ProfileResponse) response;
        }

        throw new IOException(
                "Invalid profile response from server."
        );
    }

    public UpdateProfileResponse updateProfile(
            UpdateProfileRequest request) throws IOException {

        Object response = sendRequest(request);

        if (response instanceof UpdateProfileResponse) {
            return (UpdateProfileResponse) response;
        }

        throw new IOException(
                "Invalid update profile response from server."
        );
    }

    // =========================
    // Secret Chat Requests
    // =========================

    public SecretChatResponse sendSecretChatMessage(
            long giftId, String message) throws IOException {

        if (Session.getCurrentUserId() <= 0) {
            throw new IOException("You are not logged in.");
        }

        SecretChatRequest request = new SecretChatRequest();

        request.setAction(
                SecretChatRequest.Action.SEND_MESSAGE
        );

        request.setGiftId(giftId);
        request.setMessage(message);

        Object response = sendRequest(request);

        if (response instanceof SecretChatResponse) {
            return (SecretChatResponse) response;
        }

        throw new IOException(
                "Invalid secret chat response from server."
        );
    }

    public SecretChatResponse joinSecretGroupAfterContribution(
            long giftId) throws IOException {

        if (Session.getCurrentUserId() <= 0) {
            throw new IOException("You are not logged in.");
        }

        SecretChatRequest request = new SecretChatRequest();

        request.setAction(
                SecretChatRequest.Action.JOIN_AFTER_CONTRIBUTION
        );

        request.setGiftId(giftId);

        Object response = sendRequest(request);

        if (response instanceof SecretChatResponse) {
            return (SecretChatResponse) response;
        }

        throw new IOException(
                "Invalid secret chat join response from server."
        );
    }

    public SecretChatResponse getSecretConversations()
            throws IOException {

        if (Session.getCurrentUserId() <= 0) {
            return null;
        }

        SecretChatRequest request =
                new SecretChatRequest(
                        SecretChatRequest.Action.GET_CONVERSATIONS
                );

        Object response = sendRequest(request);

        if (response instanceof SecretChatResponse) {
            return (SecretChatResponse) response;
        }

        return null;
    }

    public SecretChatResponse getSecretChatMessages(long giftId)
            throws IOException {

        if (Session.getCurrentUserId() <= 0 || giftId <= 0) {
            return null;
        }

        SecretChatRequest request =
                new SecretChatRequest(
                        SecretChatRequest.Action.GET_MESSAGES
                );

        request.setGiftId(giftId);

        Object response = sendRequest(request);

        if (response instanceof SecretChatResponse) {
            return (SecretChatResponse) response;
        }

        return null;
    }
}
