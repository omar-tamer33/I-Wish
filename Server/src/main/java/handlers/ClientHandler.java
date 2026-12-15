
package handlers;

import dto.requests.LoginRequest;
import dto.response.LoginResponse;
import handlers.authentication.LoginHandler;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;

public class ClientHandler extends Thread {

    private final Socket clientSocket;

    private final LoginHandler loginHandler =
            new LoginHandler();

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

            } else {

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
