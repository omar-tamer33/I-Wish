/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package handlers.friends;

import com.iwish.shared.dto.FriendDTO;
import java.io.PrintStream;
import java.sql.SQLException;
import java.util.List;
import services.FriendService;

/**
 *
 * @author OMAR
 */
public class FriendHandler {
    private final FriendService friendService = new FriendService();
    
    public void handleGetFriends(int userId, PrintStream ps){
        try {
            List<FriendDTO> friends = friendService.getFriends(userId);
            ps.println("SUCCESS");
            ps.println(friends.size());
            for (FriendDTO friend : friends) {
                  ps.println(friend.getId());
                  ps.println(friend.getFullName());
                  ps.println(friend.getEmail());
                  ps.println(friend.getAvatarUrl());
                  ps.println(friend.getBirthDate());
            }
        } catch (SQLException ex) {
            ps.println("ERROR");
            System.getLogger(FriendHandler.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }
}
