/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.server.dao;

import com.iwish.shared.dto.OutgoingFriendRequestDTO;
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
public class OutgoingFriendRequestDAO {
      public List<OutgoingFriendRequestDTO> getOutgoingRequests(int userId)
            throws SQLException {

        String sql =
                "SELECT FR.ID, FR.RECEIVER_ID, U.EMAIL, FR.CREATED_AT "
                + "FROM FRIEND_REQUESTS FR "
                + "JOIN USERS U ON FR.RECEIVER_ID = U.ID "
                + "WHERE FR.REQUESTER_ID = ? "
                + "AND FR.STATUS = 'pending' "
                + "ORDER BY FR.CREATED_AT DESC";

        List<OutgoingFriendRequestDTO> requests = new ArrayList<>();

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    OutgoingFriendRequestDTO request =
                            new OutgoingFriendRequestDTO(
                                    rs.getInt("ID"),
                                    rs.getInt("RECEIVER_ID"),
                                    rs.getString("EMAIL"),
                                    rs.getTimestamp("CREATED_AT")
                            );

                    requests.add(request);
                }
            }
        }

        return requests;
    }
      
    public boolean cancelOutgoingRequest(int requestId, int userId)
        throws SQLException {

    String deleteNotifications =
            "DELETE FROM NOTIFICATIONS WHERE FRIEND_REQUEST_ID IN ("
            + "SELECT ID FROM FRIEND_REQUESTS "
            + "WHERE ID = ? AND REQUESTER_ID = ? AND STATUS = 'pending')";

    String sql =
            "DELETE FROM FRIEND_REQUESTS "
            + "WHERE ID = ? "
            + "AND REQUESTER_ID = ? "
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
}
