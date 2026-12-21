/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.server.dao;

/**
 *
 * @author shima
 */


import com.iwish.shared.dto.ContributionItemDTO;
import java.math.BigDecimal;
import java.sql.*;

public class ContributionDAO {
    private final Connection connection;

    public ContributionDAO(Connection connection) {
        this.connection = connection;
    }

    
    public ContributionItemDTO findItem(long itemId) throws SQLException {
        String sql = "SELECT w.id, w.owner_id, w.name_snapshot, w.image_url_snapshot, w.target_price, "
                + "w.currency, w.status, u.full_name, "
                + "(SELECT SUM(c.amount) FROM contributions c WHERE c.wishlist_item_id = w.id) AS funded "
                + "FROM wishlist_items w JOIN users u ON u.id = w.owner_id WHERE w.id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, itemId);
            try (ResultSet r = ps.executeQuery()) {
                if (!r.next()) return null;
                BigDecimal funded = r.getBigDecimal("funded");
                return new ContributionItemDTO(r.getLong("id"), r.getInt("owner_id"), r.getString("full_name"),
                        r.getString("name_snapshot"), r.getString("image_url_snapshot"),
                        r.getBigDecimal("target_price"), funded == null ? BigDecimal.ZERO : funded,
                        r.getString("currency"), "COMPLETED".equals(r.getString("status")));
            }
        }
    }

    
    public long insert(long itemId, int contributorId, BigDecimal amount, String videoPath) throws SQLException {
        String sql = "INSERT INTO contributions (wishlist_item_id, contributor_id, amount, video_path) VALUES (?,?,?,?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, itemId);
            ps.setInt(2, contributorId);
            ps.setBigDecimal(3, amount);
            if (videoPath == null) ps.setNull(4, Types.VARCHAR);
            else ps.setString(4, videoPath);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getLong(1);
            }
        }
    }
    
    public boolean hasContributed(long itemId, int contributorId)
        throws SQLException {

    String sql = "SELECT 1 FROM contributions "
            + "WHERE wishlist_item_id = ? AND contributor_id = ?";

    try (PreparedStatement ps = connection.prepareStatement(sql)) {

        ps.setLong(1, itemId);
        ps.setInt(2, contributorId);

        try (ResultSet rs = ps.executeQuery()) {
            return rs.next();
        }
    }
}
    
}
