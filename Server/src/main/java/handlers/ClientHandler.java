 
package handlers;

import dto.requests.LoginRequest;
import dto.response.LoginResponse;
import handlers.authentication.LoginHandler;

import dto.requests.RegisterRequest;
import dto.response.RegisterResponse;
import handlers.authentication.RegisterHandler;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;

public class ClientHandler extends Thread {

    private final Socket clientSocket;

    private final LoginHandler loginHandler =
            new LoginHandler();

    private final RegisterHandler registerHandler =
        new RegisterHandler();
    
    
    public ClientHandler(Socket clientSocket) {
        this.clientSocket = clientSocket;
    }

    @Override
    public void run() {

        try (
            Socket socket = clientSocket;
            DataInputStream input =
                    new DataInputStream(socket.getInputStream());
            DataOutputStream output =
                    new DataOutputStream(socket.getOutputStream())
        ) {

            String requestType = input.readUTF();

            if (requestType.equals("LOGIN")) {

                String email = input.readUTF();
                String password = input.readUTF();

                LoginRequest request =
                        new LoginRequest(email, password);

                LoginResponse response =
                        loginHandler.handleLogin(request);

                output.writeBoolean(response.isSuccess());
                output.writeUTF(response.getMessage());
                output.flush();

            } 
            
            else if (requestType.equals("REGISTER")) {

    String fullName = input.readUTF();
    String email = input.readUTF();
    String password = input.readUTF();
    String birthdayMonth = input.readUTF();
    int birthdayDay = input.readInt();
    String avatarId = input.readUTF();

    RegisterRequest request = new RegisterRequest(
            fullName,
            email,
            password,
            birthdayMonth,
            birthdayDay,
            avatarId
    );

    RegisterResponse response =
            registerHandler.handleRegister(request);

    output.writeBoolean(response.isSuccess());
    output.writeUTF(response.getMessage());
    output.flush();
}
            else {

                output.writeBoolean(false);
                output.writeUTF("Unsupported request");
                output.flush();
            }

        } catch (IOException e) {
            System.out.println(
                    "Client communication error: " + e.getMessage()
            );
        }
    }
}
