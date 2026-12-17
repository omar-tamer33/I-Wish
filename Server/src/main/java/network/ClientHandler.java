/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package network;

import java.io.EOFException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
/**
 *
 * @author shima
 */



public class ClientHandler {

    private final Socket client;

    public ClientHandler(Socket client) {
        this.client = client;
    }

    public void serve() {

        try (client;
             ObjectOutputStream out = new ObjectOutputStream(client.getOutputStream());
             ObjectInputStream in = new ObjectInputStream(client.getInputStream())) {

            out.flush();

            while (true) {
                Object message = in.readObject();

                // Handle the received object here

            }

        } catch (EOFException | java.net.SocketException e) {
            System.out.println("Client disconnected");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
