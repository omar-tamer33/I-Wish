/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.server.dao;

import com.iwish.shared.dto.IncomingFriendRequestDTO;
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
public class IncomingFriendRequestDAO {
   public boolean acceptIncomingRequest(int requestId, int userId) throws SQLException {

        String sql =
                "UPDATE FRIEND_REQUESTS "
                + "SET STATUS = 'accepted', "
                + "RESPONDED_AT = CURRENT_TIMESTAMP "
                + "WHERE ID = ? "
                + "AND RECEIVER_ID = ? "
                + "AND STATUS = 'pending'";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, requestId);
            ps.setInt(2, userId);

            return ps.executeUpdate() > 0;
        }
    }
   
   public boolean declineIncomingRequest(int requestId, int userId) throws SQLException {

    
    String deleteNotifications =
            "DELETE FROM NOTIFICATIONS WHERE FRIEND_REQUEST_ID IN ("
            + "SELECT ID FROM FRIEND_REQUESTS "
            + "WHERE ID = ? AND RECEIVER_ID = ? AND STATUS = 'pending')";

    String sql =
            "DELETE FROM FRIEND_REQUESTS "
            + "WHERE ID = ? "
            + "AND RECEIVER_ID = ? "
            + "AND STATUS = 'pending'";

    try (Connection con = DatabaseConnection.getConnection()) {
        con.setAutoCommit(false);
        try (PreparedStatement del = con.prepareStatement(deleteNotifications);
             PreparedStatement ps = con.prepareStatement(sql)) {

            del.setInt(1, requestId);
            del.setInt(2, userId);
            del.executeUpdate();

            ps.setInt(1, requestId);
            ps.setInt(2, userId);
            boolean deleted = ps.executeUpdate() > 0;

            con.commit();
            return deleted;
        } catch (SQLException e) {
            con.rollback();
            throw e;
        }
    }
}
   
   public List<IncomingFriendRequestDTO> getIncomingRequests(int userId) throws SQLException {
       String sql =
            "SELECT FR.ID, FR.REQUESTER_ID, "
            + "U.FULL_NAME, U.EMAIL, U.AVATAR_URL, FR.CREATED_AT "
            + "FROM FRIEND_REQUESTS FR "
            + "JOIN USERS U ON FR.REQUESTER_ID = U.ID "
            + "WHERE FR.RECEIVER_ID = ? "
            + "AND FR.STATUS = 'pending' "
            + "ORDER BY FR.CREATED_AT DESC";

    List<IncomingFriendRequestDTO> requests = new ArrayList<>();

    try (Connection con = DatabaseConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setInt(1, userId);

        try (ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                IncomingFriendRequestDTO request =
                        new IncomingFriendRequestDTO(
                                rs.getInt("ID"),
                                rs.getInt("REQUESTER_ID"),
                                rs.getString("FULL_NAME"),
                                rs.getString("EMAIL"),
                                rs.getString("AVATAR_URL"),
                                rs.getTimestamp("CREATED_AT")
                        );

                requests.add(request);
            }
        }
    }

    return requests;
}
}