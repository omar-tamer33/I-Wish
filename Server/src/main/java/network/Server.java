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
 * @author OMAR
 */
public class Server {
    
    private static final int PORT = 5000;
    
    public static void main(String[] args) {
        try {
            ServerSocket serverSocket = new ServerSocket(PORT);
            while (true) {
                Socket s = serverSocket.accept();
                 ClientHandler handler = new ClientHandler(s);
                 handler.start();
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
    
}
