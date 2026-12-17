/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package handlers.notifications;

/**
 *
 * @author shima
 */

import dto.requests.NotificationRequest;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;

public class NotificationServer {
    public static final int PORT = 5005;

    public static void main(String[] args) throws IOException {
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Server listening on port " + PORT);
            while (true) {
                Socket client = serverSocket.accept();
                System.out.println("Client connected: " + client.getInetAddress());
                new Thread(() -> serve(client)).start(); // one thread for each client
            }
        }
    }

    private static void serve(Socket client) {
        try (client;
             ObjectOutputStream out = new ObjectOutputStream(client.getOutputStream());
             ObjectInputStream in = new ObjectInputStream(client.getInputStream())) {
            out.flush();
            while (true) {
                Object message = in.readObject();
                if (message instanceof NotificationRequest) {
                    NotificationRequest request = (NotificationRequest) message;
                    out.writeObject(NotificationHandler.handle(request));
                    out.reset();
                    out.flush();
                } else {
                    System.out.println("Unknown message: " + message);
                }
            }
        } catch (java.io.EOFException | java.net.SocketException e) {
            System.out.println("Client disconnected");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
