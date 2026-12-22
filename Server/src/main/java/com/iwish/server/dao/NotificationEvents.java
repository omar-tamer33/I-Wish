/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.server.dao;

/**
 *
 * @author shima
 */


import com.iwish.server.dao.NotificationDAO;
import enums.NotificationType;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import models.Notification;

/**
 * Creates notification rows when something happens.
 * Call it with the SAME Connection that saved the action, before commit().
 */
public class NotificationEvents {
    private final Connection connection;
    private final NotificationDAO notifications;

    public NotificationEvents(Connection connection) {
        this.connection = connection;
        this.notifications = new NotificationDAO(connection);
    }

    /** Call right after a friend request row was inserted. */
    public void friendRequestSent(long requestId) throws SQLException {
        String sql = "SELECT f.requester_id, f.receiver_id, u.full_name FROM friend_requests f "
                + "JOIN users u ON u.id = f.requester_id WHERE f.id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, requestId);
            try (ResultSet r = ps.executeQuery()) {
                if (!r.next()) return;
                Notification n = new Notification();
                n.setRecipientId(r.getInt("receiver_id"));
                n.setActorId(r.getInt("requester_id"));
                n.setType(NotificationType.FRIEND_REQUEST);
                n.setFriendRequestId(requestId);
                n.setTitle("New friend request");
                n.setBody(r.getString("full_name") + " wants to be your friend.");
                notifications.insert(n);
            }
        }
    }

    /** Call right after a contribution row was inserted. */
    public void contributionAdded(long contributionId) throws SQLException {
        String sql = "SELECT c.wishlist_item_id, c.contributor_id, w.owner_id, w.target_price, "
                + "w.name_snapshot, w.status, u.full_name, "
                + "(SELECT SUM(x.amount) FROM contributions x WHERE x.wishlist_item_id = c.wishlist_item_id) AS total "
                + "FROM contributions c JOIN wishlist_items w ON w.id = c.wishlist_item_id "
                + "JOIN users u ON u.id = c.contributor_id WHERE c.id = ?";
        long itemId; int contributorId; int ownerId; String giftName, status, contributorName;
        BigDecimal target, total;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, contributionId);
            try (ResultSet r = ps.executeQuery()) {
                if (!r.next()) return;
                itemId = r.getLong("wishlist_item_id");
                contributorId = r.getInt("contributor_id");
                ownerId = r.getInt("owner_id");
                giftName = r.getString("name_snapshot");
                status = r.getString("status");
                contributorName = r.getString("full_name");
                target = r.getBigDecimal("target_price");
                total = r.getBigDecimal("total");
            }
        }

        int percent = total.multiply(BigDecimal.valueOf(100))
                .divide(target, 0, RoundingMode.DOWN).min(BigDecimal.valueOf(100)).intValue();
        List<Integer> contributors = contributorIds(itemId);

        // 1) tell everyone else who contributed to the same gift
        for (int id : contributors) {
            if (id == contributorId) continue;
            notifications.insert(build(id, contributorId, NotificationType.NEW_CONTRIBUTION,
                    itemId, contributionId, percent, "New contribution",
                    contributorName + " also contributed to " + giftName + "."));
        }

        // 2) the gift just became fully funded
        if (total.compareTo(target) >= 0 && !"COMPLETED".equals(status)) {
            try (PreparedStatement ps = connection.prepareStatement(
                    "UPDATE wishlist_items SET status = 'COMPLETED', completed_at = CURRENT_TIMESTAMP WHERE id = ?")) {
                ps.setLong(1, itemId);
                ps.executeUpdate();
            }
            notifications.insert(build(ownerId, null, NotificationType.MY_GIFT_COMPLETED,
                    itemId, null, 100, "Your gift is completed!", giftName + " is fully funded."));
            for (int id : contributors) {
                notifications.insert(build(id, ownerId, NotificationType.FRIEND_GIFT_COMPLETED,
                        itemId, null, 100, "A gift you joined is completed", giftName + " is fully funded."));
            }
        }
    }

    private List<Integer> contributorIds(long itemId) throws SQLException {
        List<Integer> ids = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(
                "SELECT DISTINCT contributor_id FROM contributions WHERE wishlist_item_id = ?")) {
            ps.setLong(1, itemId);
            try (ResultSet r = ps.executeQuery()) {
                while (r.next()) ids.add(r.getInt(1));
            }
        }
        return ids;
    }

    private Notification build(int recipient, Integer actor, NotificationType type, Long itemId,
            Long contributionId, int percent, String title, String body) {
        Notification n = new Notification();
        n.setRecipientId(recipient);
        n.setActorId(actor);
        n.setType(type);
        n.setWishlistItemId(itemId);
        n.setContributionId(contributionId);
        n.setProgressPercent(percent);
        n.setTitle(title);
        n.setBody(body);
        return n;
    }
}
