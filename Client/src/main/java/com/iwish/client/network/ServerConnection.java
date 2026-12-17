/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.client.network;



import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.net.Socket;

/**
 *
 * @author OMAR
 */
public class ServerConnection {
    private static final String HOST = "localhost";
    private static final int PORT = 5000;

    private Socket socket;
    private BufferedReader dis;
    private PrintStream ps;
    
    public void connect() throws IOException {

    socket = new Socket(HOST, PORT);

    dis = new BufferedReader(
        new InputStreamReader(socket.getInputStream())
    );

    ps = new PrintStream(socket.getOutputStream(), true);

    System.out.println("Connected to server");
}
    
    public String receiveMessage() throws IOException {

    return dis.readLine();

}
    
    public void sendMessage(String message) {
        ps.println(message);
}
    
    public void disconnect() throws IOException {

     if (socket != null && !socket.isClosed()) {
        socket.close();
     }

}
}

