/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.server.dao;


import database.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;


public class sendFriendRequestDAO {

    public String sendFriendRequest(int requesterId, String recipientEmail)
            throws SQLException {

        String findUserSQL =
                "SELECT ID FROM USERS "
                + "WHERE EMAIL = ? AND IS_ACTIVE = TRUE";

        String checkRequestSQL =
                "SELECT STATUS FROM FRIEND_REQUESTS "
                + "WHERE (REQUESTER_ID = ? AND RECEIVER_ID = ?) "
                + "OR (REQUESTER_ID = ? AND RECEIVER_ID = ?)";

        String insertSQL =
                "INSERT INTO FRIEND_REQUESTS "
                + "(REQUESTER_ID, RECEIVER_ID, STATUS, CREATED_AT, RESPONDED_AT) "
                + "VALUES (?, ?, 'pending', CURRENT_TIMESTAMP, NULL)";

        try (Connection con = DatabaseConnection.getConnection()) {

            int receiverId;

            try (PreparedStatement ps = con.prepareStatement(findUserSQL)) {

                ps.setString(1, recipientEmail.trim());

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        return "No active user found with this email.";
                    }

                    receiverId = rs.getInt("ID");
                }
            }

            if (requesterId == receiverId) {
                return "You cannot send a friend request to yourself.";
            }

            try (PreparedStatement ps =
                    con.prepareStatement(checkRequestSQL)) {

                ps.setInt(1, requesterId);
                ps.setInt(2, receiverId);
                ps.setInt(3, receiverId);
                ps.setInt(4, requesterId);

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {

                        String status = rs.getString("STATUS");

                        if ("accepted".equalsIgnoreCase(status)) {
                            return "You are already friends.";
                        }

                        if ("pending".equalsIgnoreCase(status)) {
                            return "A pending friend request already exists.";
                        }
                    }
                }
            }

                        con.setAutoCommit(false);
            try {
                long requestId;
                try (PreparedStatement ps = con.prepareStatement(insertSQL, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, requesterId);
                    ps.setInt(2, receiverId);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        keys.next();
                        requestId = keys.getLong(1);
                    }
                }

                new NotificationEvents(con).friendRequestSent(requestId);

                con.commit();
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }

            return "Friend request sent successfully.";
        }
    }
}
