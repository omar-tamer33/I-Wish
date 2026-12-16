/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package network;

import handlers.friends.FriendHandler;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.net.Socket;

/**
 *
 * @author OMAR
 */
public class ClientHandler extends Thread{
    private final Socket socket;
    private BufferedReader dis;
    private PrintStream ps;
    
    private final FriendHandler friendHandler = new FriendHandler();

   public ClientHandler(Socket cs) {
       this.socket = cs;
        try {
            dis = new BufferedReader(new InputStreamReader(cs.getInputStream()));
            ps = new PrintStream(cs.getOutputStream(), true);
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
   
   @Override
    public void run() {
        try {
            String command = dis.readLine();
            while (command != null) {
                switch (command) {
                    case "GET_FRIENDS":
                        friendHandler.handleGetFriends(2, ps);
                        break;
                    default:
                        throw new AssertionError();
                }
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        }finally {
    try {
        socket.close();
    } catch (IOException ex) {
        ex.printStackTrace();
    }
}
    }
}
