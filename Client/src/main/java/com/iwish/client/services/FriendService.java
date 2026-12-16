/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.client.services;

import com.iwish.client.network.ServerConnection;
import com.iwish.shared.dto.FriendDTO;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author OMAR
 */
public class FriendService {
    
    private final ServerConnection connection;
    
    public FriendService(ServerConnection connection){
        this.connection = connection;
    }
    
    public List<FriendDTO> getFriends() throws IOException {
    
        List<FriendDTO> friends = new ArrayList<>();
        
        connection.sendMessage("GET_FRIENDS");
        
        String status = connection.receiveMessage();
        System.out.println("Server response: [" + status + "]");
        
        if (!"SUCCESS".equals(status)) {
            throw new IOException("Failed to retrive friends");
            
        }
        
        int count = Integer.parseInt(connection.receiveMessage());
        
        for (int i = 0; i < count; i++) {
            FriendDTO friend = new FriendDTO();
            
            friend.setId(Integer.parseInt(connection.receiveMessage()));
            friend.setFullName(connection.receiveMessage());
            friend.setEmail(connection.receiveMessage());
            String avatar = connection.receiveMessage();
            if ("null".equals(avatar)) {
                friend.setAvatarUrl(null);
            }else{
                friend.setAvatarUrl(avatar);
            }
            friend.setBirthDate(LocalDate.parse(connection.receiveMessage()));
            friends.add(friend);
        }
        return friends;
    }
    
}
