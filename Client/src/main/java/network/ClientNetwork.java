
package network;

import dto.response.LoginResponse;

import dto.requests.RegisterRequest;
import dto.response.RegisterResponse;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;

public class ClientNetwork {

    private static final String HOST = "localhost";
    private static final int PORT = 5555;

    public LoginResponse login(String email, String password)
            throws IOException {

        try (
            Socket socket = new Socket(HOST, PORT);

            DataOutputStream output =
                    new DataOutputStream(socket.getOutputStream());

            DataInputStream input =
                    new DataInputStream(socket.getInputStream())
        ) {

            output.writeUTF("LOGIN");
            output.writeUTF(email);
            output.writeUTF(password);
            output.flush();

            boolean success = input.readBoolean();
            String message = input.readUTF();

            return new LoginResponse(success, message);
        }
    }
    
    
    public RegisterResponse register(RegisterRequest request) throws IOException {
        
    try (Socket socket = new Socket(HOST, PORT);
         DataOutputStream output =
                 new DataOutputStream(socket.getOutputStream());
         DataInputStream input =
                 new DataInputStream(socket.getInputStream())) {

        output.writeUTF("REGISTER");

        output.writeUTF(request.getFullName());
        output.writeUTF(request.getEmail());
        output.writeUTF(request.getPassword());
        output.writeUTF(request.getBirthdayMonth());
        output.writeInt(request.getBirthdayDay());
        output.writeUTF(request.getAvatarId());

        output.flush();

        boolean success = input.readBoolean();
        String message = input.readUTF();

        return new RegisterResponse(success, message);
    }
    }
}
