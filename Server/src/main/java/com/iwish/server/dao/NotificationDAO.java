/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.server.dao;

/**
 *
 * @author shima
 */


import dto.response.NotificationDTO;
import enums.NotificationType;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import models.Notification;

public class NotificationDAO {
    private final Connection connection;

    public NotificationDAO(Connection connection) {
        this.connection = connection;
    }

    /** All notifications of one user, newest first, ready for the screens. */
    public List<NotificationDTO> findFor(int userId) throws SQLException {
        String sql = "SELECT n.id, n.type, n.friend_request_id, n.wishlist_item_id, n.progress_percent, n.read_at, "
                + "f.status, u.full_name, u.email, u.avatar_url, "
                + "w.name_snapshot, w.image_url_snapshot, w.currency, "
                + "(SELECT SUM(c.amount) FROM contributions c WHERE c.wishlist_item_id = w.id) AS funded "
                + "FROM notifications n "
                + "LEFT JOIN friend_requests f ON f.id = n.friend_request_id "
                + "LEFT JOIN users u ON u.id = n.actor_id "
                + "LEFT JOIN wishlist_items w ON w.id = n.wishlist_item_id "
                + "WHERE n.recipient_id = ? ORDER BY n.created_at DESC";
        List<NotificationDTO> list = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet r = ps.executeQuery()) {
                while (r.next()) {
                    NotificationDTO dto = new NotificationDTO();
                    dto.setId(r.getLong("id"));
                    dto.setType(NotificationType.valueOf(r.getString("type")));
                    dto.setFriendRequestId(getLongOrNull(r, "friend_request_id"));
                    dto.setPending("PENDING".equals(r.getString("status")));
                    dto.setActorName(r.getString("full_name"));
                    dto.setActorEmail(r.getString("email"));
                    dto.setActorAvatarUrl(r.getString("avatar_url"));
                    Long itemId = getLongOrNull(r, "wishlist_item_id");
                    dto.setWishlistItemId(itemId);
                    dto.setGiftName(r.getString("name_snapshot"));
                    dto.setGiftImageUrl(r.getString("image_url_snapshot"));
                    dto.setProgress(r.getInt("progress_percent")); // null becomes 0
                    dto.setUnread(r.getTimestamp("read_at") == null);
                    BigDecimal funded = r.getBigDecimal("funded");
                    dto.setFundedAmount(funded == null ? BigDecimal.ZERO : funded);
                    dto.setCurrency(r.getString("currency"));
                    dto.setContributors(contributorNames(itemId));
                    list.add(dto);
                }
            }
        }
        return list;
    }

    private String contributorNames(Long itemId) throws SQLException {
        if (itemId == null) return null;
        String sql = "SELECT DISTINCT x.full_name FROM contributions c "
                + "JOIN users x ON x.id = c.contributor_id WHERE c.wishlist_item_id = ?";
        List<String> names = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, itemId);
            try (ResultSet r = ps.executeQuery()) {
                while (r.next()) names.add(r.getString(1));
            }
        }
        return String.join(", ", names);
    }

    /** Creates a notification (the server calls this when something happens). */
    public void insert(Notification n) throws SQLException {
        String sql = "INSERT INTO notifications(recipient_id, actor_id, type, friend_request_id, "
                + "wishlist_item_id, contribution_id, progress_percent, title, body) "
                + "VALUES (?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, n.getRecipientId());
            setIntOrNull(ps, 2, n.getActorId());
            ps.setString(3, n.getType().name());
            setLongOrNull(ps, 4, n.getFriendRequestId());
            setLongOrNull(ps, 5, n.getWishlistItemId());
            setLongOrNull(ps, 6, n.getContributionId());
            setIntOrNull(ps, 7, n.getProgressPercent());
            ps.setString(8, n.getTitle());
            ps.setString(9, n.getBody());
            ps.executeUpdate();
        }
    }

    public void markAllRead(int userId) throws SQLException {
        String sql = "UPDATE notifications SET read_at = CURRENT_TIMESTAMP "
                + "WHERE recipient_id = ? AND read_at IS NULL";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        }
    }

    // helpers for columns that can be NULL
    private static Long getLongOrNull(ResultSet r, String column) throws SQLException {
        long value = r.getLong(column);
        return r.wasNull() ? null : value;
    }

    private static void setLongOrNull(PreparedStatement ps, int index, Long value) throws SQLException {
        if (value == null) ps.setNull(index, Types.BIGINT);
        else ps.setLong(index, value);
    }

    private static void setIntOrNull(PreparedStatement ps, int index, Integer value) throws SQLException {
        if (value == null) ps.setNull(index, Types.INTEGER);
        else ps.setInt(index, value);
    }
}