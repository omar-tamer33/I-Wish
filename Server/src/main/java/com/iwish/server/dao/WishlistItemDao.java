/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.server.dao;

import database.DatabaseConnection;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import models.Wish;

/**
 *
 * @author Hany
 */
public class WishlistItemDao {

    // The wish keeps a copy (snapshot) of the product, taken on the Server.
    private static final String INSERT_FROM_CATALOG =
            "INSERT INTO wishlist_items (owner_id, wishlist_id, catalog_product_id, "
          + "name_snapshot, description_snapshot, category_snapshot, target_price, "
          + "currency, image_url_snapshot, product_url_snapshot) "
          + "SELECT CAST(? AS INT), CAST(? AS BIGINT), id, name, description, category, "
          + "current_price, currency, image_url, product_url "
          + "FROM catalog_products WHERE id = ?";

    private static final String FIND_BY_LIST =
            "SELECT i.id, i.wishlist_id, i.name_snapshot, i.description_snapshot, "
          + "i.image_url_snapshot, i.product_url_snapshot, i.target_price, "
          + "i.currency, i.status, "
          + "(SELECT SUM(c.amount) FROM contributions c "
          + "   WHERE c.wishlist_item_id = i.id) AS funded "
          + "FROM wishlist_items i "
          + "WHERE i.wishlist_id = ? AND i.owner_id = ? "
          + "ORDER BY i.id DESC";   // newest first

    public void add(int ownerId, long catalogProductId, long listId) throws SQLException {
        try (Connection con = DatabaseConnection.getConnection()) {
            if (count(con, "SELECT COUNT(*) FROM wishlists WHERE id = ? AND owner_id = ?",
                    listId, ownerId) == 0) {
                throw new IllegalArgumentException("List not found.");
            }
            if (count(con, "SELECT COUNT(*) FROM wishlist_items "
                    + "WHERE wishlist_id = ? AND catalog_product_id = ?",
                    listId, catalogProductId) > 0) {
                throw new IllegalArgumentException("This gift is already in that list.");
            }
            try (PreparedStatement ps = con.prepareStatement(INSERT_FROM_CATALOG)) {
                ps.setInt(1, ownerId);
                ps.setLong(2, listId);
                ps.setLong(3, catalogProductId);
                if (ps.executeUpdate() == 0) {
                    throw new IllegalArgumentException(
                            "This gift is no longer in the catalog.");
                }
            }
        }
    }

    public List<Wish> findByList(int ownerId, long listId) throws SQLException {
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(FIND_BY_LIST)) {
            ps.setLong(1, listId);
            ps.setInt(2, ownerId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Wish> wishes = new ArrayList<>();
                while (rs.next()) {
                    BigDecimal target = rs.getBigDecimal("target_price");
                    wishes.add(new Wish(
                            rs.getLong("id"),
                            rs.getLong("wishlist_id"),
                            rs.getString("name_snapshot"),
                            rs.getString("description_snapshot"),
                            rs.getString("image_url_snapshot"),
                            rs.getString("product_url_snapshot"),
                            target == null ? null : target.doubleValue(),
                            rs.getString("currency"),
                            rs.getString("status"),
                            rs.getDouble("funded")));   // null becomes 0
                }
                return wishes;
            }
        }
    }

    public void update(int ownerId, long wishId, String name, long listId)
            throws SQLException {
        try (Connection con = DatabaseConnection.getConnection()) {
            if (count(con, "SELECT COUNT(*) FROM wishlists WHERE id = ? AND owner_id = ?",
                    listId, ownerId) == 0) {
                throw new IllegalArgumentException("List not found.");
            }
            if (count(con, "SELECT COUNT(*) FROM wishlist_items "
                    + "WHERE wishlist_id = ? AND id <> ? AND catalog_product_id = "
                    + "(SELECT catalog_product_id FROM wishlist_items WHERE id = ?)",
                    listId, wishId, wishId) > 0) {
                throw new IllegalArgumentException("This gift is already in that list.");
            }
            try (PreparedStatement ps = con.prepareStatement(
                    "UPDATE wishlist_items SET name_snapshot = ?, wishlist_id = ?, "
                  + "updated_at = CURRENT_TIMESTAMP WHERE id = ? AND owner_id = ?")) {
                ps.setString(1, name);
                ps.setLong(2, listId);
                ps.setLong(3, wishId);
                ps.setInt(4, ownerId);
                if (ps.executeUpdate() == 0) {
                    throw new IllegalArgumentException("Wish not found.");
                }
            }
        }
    }

    public void delete(int ownerId, long wishId) throws SQLException {
        try (Connection con = DatabaseConnection.getConnection()) {
            if (count(con, "SELECT COUNT(*) FROM contributions WHERE wishlist_item_id = ?",
                    wishId) > 0) {
                throw new IllegalArgumentException(
                        "This wish has contributions and can't be removed.");
            }
            try (PreparedStatement ps = con.prepareStatement(
                    "DELETE FROM wishlist_items WHERE id = ? AND owner_id = ?")) {
                ps.setLong(1, wishId);
                ps.setInt(2, ownerId);
                if (ps.executeUpdate() == 0) {
                    throw new IllegalArgumentException("Wish not found.");
                }
            }
        }
    }

    private int count(Connection con, String sql, Object... params) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }
}
