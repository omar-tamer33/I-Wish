/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.server.dao;

/**
 *
 * @author shima
 */


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class NotifFriendRequestDAO {
    private final Connection connection;

    public NotifFriendRequestDAO(Connection connection) {
        this.connection = connection;
    }

    /** Only the receiver can answer, and only while the request is still pending. */
    public boolean respond(long requestId, int userId, boolean accept) throws SQLException {
        String sql = "UPDATE friend_requests SET status = ?, responded_at = CURRENT_TIMESTAMP "
                + "WHERE id = ? AND receiver_id = ? AND status = 'pending'";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, accept ? "accepted" : "declined");
            ps.setLong(2, requestId);
            ps.setInt(3, userId);
            return ps.executeUpdate() == 1;
        }
    }
}
