/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.client.services;

import com.iwish.client.network.ServerConnection;
import com.iwish.shared.dto.FriendDTO;
import dto.response.FriendResponse;
import java.io.IOException;
import java.util.List;

/**
 *
 * @author OMAR
 */
public class FriendService {
    
    
    public FriendService(){
    }
    
    public List<FriendDTO> getFriends() throws IOException, ClassNotFoundException {
        Object received = ServerConnection.send("GET_FRIENDS");
        if (!(received instanceof FriendResponse)) {
            throw new IOException("Invalid response from server");
        }
        
        FriendResponse response = (FriendResponse) received;
        
        if (!response.isSuccess()) {
            throw new IOException(response.getMessage());
        }
        return response.getFriends();
    }
    
}
