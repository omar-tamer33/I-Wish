/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package services;

import com.iwish.server.dao.FriendDAO;
import com.iwish.shared.dto.FriendDTO;
import java.sql.SQLException;
import java.util.List;

/**
 *
 * @author OMAR
 */
public class FriendService {
    private final FriendDAO friendDAO = new FriendDAO();
    
    public List<FriendDTO> getFriends(int userId) throws SQLException{
        if (userId > 0) {
            return friendDAO.getFriends(userId);
        }else {
            throw new IllegalArgumentException("Invalid user ID");
        }
    }
}
