/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.server.dao;

/**
 *
 * @author shima
 */


import dto.response.NotifBirthdayDTO;
import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class NotifUserDAO {
    private final Connection connection;

    public NotifUserDAO(Connection connection) {
        this.connection = connection;
    }

    /** The friend whose birthday comes next, or null if the user has no friends. */
    public NotifBirthdayDTO nearestBirthday(int userId) throws SQLException {
        String sql = "SELECT u.id, u.full_name, u.avatar_url, u.birth_date FROM users u "
                + "WHERE u.id IN ("
                + "SELECT receiver_id FROM friend_requests WHERE requester_id = ? AND status = 'ACCEPTED' "
                + "UNION "
                + "SELECT requester_id FROM friend_requests WHERE receiver_id = ? AND status = 'ACCEPTED')";
        LocalDate today = LocalDate.now();
        NotifBirthdayDTO nearest = null;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, userId);
            try (ResultSet r = ps.executeQuery()) {
                while (r.next()) {
                    LocalDate born = r.getDate("birth_date").toLocalDate();
                    LocalDate next = born.withYear(today.getYear());
                    if (next.isBefore(today)) next = born.withYear(today.getYear() + 1);
                    long days = ChronoUnit.DAYS.between(today, next);
                    if (nearest == null || days < nearest.getDaysLeft()) {
                        nearest = new NotifBirthdayDTO();
                        nearest.setFriendId(r.getInt("id"));
                        nearest.setFriendName(r.getString("full_name"));
                        nearest.setAvatarUrl(r.getString("avatar_url"));
                        nearest.setDate(next);
                        nearest.setDaysLeft(days);
                    }
                }
            }
        }
        return nearest;
    }
}
