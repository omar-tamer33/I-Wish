package network;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class Server {

    public static final int PORT = 5005;

    public void start() {

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {

            System.out.println("Server listening on port " + PORT);

            while (true) {

                Socket client = serverSocket.accept();

                System.out.println(
                    "Client connected: " + client.getInetAddress()
                );

                new Thread(() -> {
                    new ClientHandler(client).serve();
                }).start();
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        new Server().start();
    }
}