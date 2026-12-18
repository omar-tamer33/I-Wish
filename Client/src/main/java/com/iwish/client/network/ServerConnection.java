/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.client.network;

/**
 *
 * @author shima
 */


import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;

public final class ServerConnection {
    private static final String HOST = "127.0.0.1"; // the server PC's IP if it is another PC
    private static final int PORT = 5005;           // must match the server

    private static Socket socket;
    private static ObjectOutputStream out;
    private static ObjectInputStream in;

    private ServerConnection() { }

    /** Sends one object and waits for the answer. One request at a time. */
    public static synchronized Object send(Object request) throws IOException, ClassNotFoundException {
        try {
            if (socket == null) connect();
            out.writeObject(request);
            out.reset();
            out.flush();
            return in.readObject();
        } catch (IOException e) {
            close(); // the next request will connect again
            throw e;
        }
    }

    private static void connect() throws IOException {
        socket = new Socket();
        socket.connect(new InetSocketAddress(HOST, PORT), 5000); 
        socket.setSoTimeout(10000);                              
        out = new ObjectOutputStream(socket.getOutputStream());
        out.flush();
        in = new ObjectInputStream(socket.getInputStream());
    }

    public static synchronized void close() {
        try {
            if (socket != null) socket.close();
        } catch (IOException ignored) {
        }
        socket = null;
    }
}