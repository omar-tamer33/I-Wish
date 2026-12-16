
package network;

import handlers.ClientHandler;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class ServerNetwork {

    private static final int PORT = 5555;

    public void start() {

        try (ServerSocket serverSocket =
                     new ServerSocket(PORT)) {

            System.out.println(
                    "i-Wish Server started on port " + PORT
            );

            while (true) {

                Socket clientSocket = serverSocket.accept();

                System.out.println("New client connected!");

                ClientHandler handler =
                        new ClientHandler(clientSocket);

                handler.start();
            }

        } catch (IOException e) {
            System.out.println(
                    "Network error: " + e.getMessage()
            );
        }
    }
}
