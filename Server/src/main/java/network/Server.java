/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package network;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/**
 *
 * @author shima
 */




public class Server {

    public static final int PORT = 5005;

    public static void main(String[] args) throws IOException {

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {

            System.out.println("Server listening on port " + PORT);

            while (true) {
                Socket client = serverSocket.accept();

                System.out.println("Client connected: " + client.getInetAddress());

                new Thread(() -> {
                    new ClientHandler(client).serve();
                }).start();
            }
        }
    }
}