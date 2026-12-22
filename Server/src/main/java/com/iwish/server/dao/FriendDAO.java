/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.server.dao;

import com.iwish.shared.dto.FriendDTO;
import database.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author OMAR
 */
public class FriendDAO {
    public List<FriendDTO> getFriends(int userId) throws SQLException {

    List<FriendDTO> friends = new ArrayList<>();
    
    Connection con = null;
    PreparedStatement ps = null;
    ResultSet rs = null;

    String sql =
    "SELECT U.ID, U.FULL_NAME, U.EMAIL, " +
    "U.AVATAR_URL, U.BIRTH_DATE " +
    "FROM USERS U " +
    "JOIN FRIEND_REQUESTS F " +
    "ON U.ID = CASE " +
    "WHEN F.REQUESTER_ID = ? THEN F.RECEIVER_ID " +
    "ELSE F.REQUESTER_ID END " +
    "WHERE (F.REQUESTER_ID = ? OR F.RECEIVER_ID = ?) " +
    "AND F.STATUS = 'accepted' " +
    "AND U.IS_ACTIVE = TRUE";
    
    try {
    con = DatabaseConnection.getConnection();

    ps = con.prepareStatement(sql);

    ps.setInt(1, userId);
    ps.setInt(2, userId);
    ps.setInt(3, userId);

    rs = ps.executeQuery();

    while (rs.next()) {

        FriendDTO friend = new FriendDTO();

        friend.setId(rs.getInt("ID"));
        friend.setFullName(rs.getString("FULL_NAME"));
        friend.setEmail(rs.getString("EMAIL"));
        friend.setAvatarUrl(rs.getString("AVATAR_URL"));
        friend.setBirthDate(rs.getDate("BIRTH_DATE").toLocalDate());

        friends.add(friend);
    }

}finally {
    try {
        if (rs != null) rs.close();
    } finally {
        try {
            if (ps != null) ps.close();
        } finally {
            if (con != null) con.close();
        }
    }
}
return friends;
    }
    
    
    public boolean removeFriend(int userId, int friendId) throws SQLException {

    if (userId <= 0 || friendId <= 0 || userId == friendId) {
        throw new IllegalArgumentException("Invalid user IDs");
    }

    String updateNotifications =
            "UPDATE NOTIFICATIONS SET FRIEND_REQUEST_ID = NULL " +
            "WHERE FRIEND_REQUEST_ID IN (" +
            "SELECT ID FROM FRIEND_REQUESTS " +
            "WHERE STATUS = 'accepted' " +
            "AND ((REQUESTER_ID = ? AND RECEIVER_ID = ?) " +
            "OR (REQUESTER_ID = ? AND RECEIVER_ID = ?)))";

    String deleteFriendship =
            "DELETE FROM FRIEND_REQUESTS " +
            "WHERE STATUS = 'accepted' " +
            "AND ((REQUESTER_ID = ? AND RECEIVER_ID = ?) " +
            "OR (REQUESTER_ID = ? AND RECEIVER_ID = ?))";

    try (Connection con = DatabaseConnection.getConnection()) {

        con.setAutoCommit(false);

        try {
            // Preserve notifications but remove their FK reference.
            try (PreparedStatement ps = con.prepareStatement(updateNotifications)) {
                ps.setInt(1, userId);
                ps.setInt(2, friendId);
                ps.setInt(3, friendId);
                ps.setInt(4, userId);
                ps.executeUpdate();
            }

            // Delete the friendship.
            int deleted;

            try (PreparedStatement ps = con.prepareStatement(deleteFriendship)) {
                ps.setInt(1, userId);
                ps.setInt(2, friendId);
                ps.setInt(3, friendId);
                ps.setInt(4, userId);

                deleted = ps.executeUpdate();
            }

            con.commit();
            return deleted > 0;

        } catch (SQLException e) {
            con.rollback();
            throw e;
        }
    }
}
    
    
public boolean isFriend(int userId, int friendId) throws SQLException {

    if (userId <= 0 || friendId <= 0 || userId == friendId) {
        return false;
    }

    String sql =
            "SELECT 1 FROM FRIEND_REQUESTS " +
            "WHERE STATUS = 'accepted' " +
            "AND ((REQUESTER_ID = ? AND RECEIVER_ID = ?) " +
            "OR (REQUESTER_ID = ? AND RECEIVER_ID = ?))";

    try (Connection con = DatabaseConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setInt(1, userId);
        ps.setInt(2, friendId);
        ps.setInt(3, friendId);
        ps.setInt(4, userId);

        try (ResultSet rs = ps.executeQuery()) {
            return rs.next();
        }
    }
}
}
