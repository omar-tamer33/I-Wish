/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package handlers.friends;

import com.iwish.shared.dto.FriendDTO;
import dto.response.FriendResponse;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.sql.SQLException;
import java.util.List;
import services.FriendService;

/**
 *
 * @author OMAR
 */
public class FriendHandler {
    private final FriendService friendService = new FriendService();

    public void handleGetFriends(int userId, ObjectOutputStream out)
            throws IOException {

        FriendResponse response = new FriendResponse();

        try {
            List<FriendDTO> friends = friendService.getFriends(userId);

            response.setSuccess(true);
            response.setMessage("Friends loaded successfully");
            response.setFriends(friends);

        } catch (SQLException ex) {

            response.setSuccess(false);
            response.setMessage("Failed to retrieve friends");

            System.getLogger(FriendHandler.class.getName())
                    .log(System.Logger.Level.ERROR, "Could not retrieve friends", ex);
        }

        out.writeObject(response);
        out.flush();
    }
}