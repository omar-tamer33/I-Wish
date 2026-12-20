package network;

import dto.requests.LoginRequest;
import dto.requests.RegisterRequest;
import dto.requests.ProfileRequest;

import dto.response.LoginResponse;
import dto.response.RegisterResponse;
import dto.response.ProfileResponse;
import dto.requests.UpdateProfileRequest;
import dto.response.UpdateProfileResponse;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;

public class ClientNetwork {

    private static final String HOST = "127.0.0.1";
    private static final int PORT = 5005;

    private Object sendRequest(Object request) throws IOException {

        try (Socket socket = new Socket()) {

            socket.connect(
                    new InetSocketAddress(HOST, PORT),
                    5000
            );

            socket.setSoTimeout(10000);

            ObjectOutputStream output =
                    new ObjectOutputStream(socket.getOutputStream());

            output.flush();

            ObjectInputStream input =
                    new ObjectInputStream(socket.getInputStream());

            output.writeObject(request);
            output.flush();

            return input.readObject();

        } catch (ClassNotFoundException e) {

            throw new IOException(
                    "Could not read server response.", e
            );
        }
    }

    // LOGIN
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

    // REGISTER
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

    // GET USER PROFILE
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
    
    
}