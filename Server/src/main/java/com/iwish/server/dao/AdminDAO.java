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
import java.util.UUID;

/**
 *
 * @author shima
 */

public class AdminDAO {

    public int countUsers() throws SQLException {
        return count("SELECT COUNT(*) FROM users");
    }

    public int countActiveWishes() throws SQLException {
        return count("SELECT COUNT(*) FROM wishlist_items WHERE UPPER(status) = 'ACTIVE'");
    }

    public int countCompletedGifts() throws SQLException {
        return count("SELECT COUNT(*) FROM wishlist_items WHERE UPPER(status) = 'COMPLETED'");
    }

    
    public void insertCatalogProduct(String name, BigDecimal price, String imageUrl) throws SQLException {
        String sql = "INSERT INTO catalog_products (provider, external_id, name, current_price, currency, image_url) "
                + "VALUES ('MANUAL', ?, ?, ?, 'USD', ?)";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, UUID.randomUUID().toString());
            ps.setString(2, name);
            ps.setBigDecimal(3, price);
            ps.setString(4, imageUrl);
            ps.executeUpdate();
        }
    }

    private int count(String sql) throws SQLException {
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }
}
