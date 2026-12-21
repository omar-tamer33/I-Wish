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
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import models.CatalogProduct;

/**
 *
 * @author Hany
 */
public class CatalogDao {
    private static final String SELECT =
            "SELECT id, provider, external_id, name, category, description, "
          + "current_price, currency, image_url, product_url, last_synced_at "
          + "FROM catalog_products";
    public List<CatalogProduct> findAll(String category) throws SQLException{
        boolean filtered = category != null && !category.isBlank();
        String sql = SELECT + 
                (filtered ? " WHERE category = ?" : "") + " ORDER BY name";
        try(Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)){
            if(filtered){
                ps.setString(1, category.trim());
            }
            try (ResultSet rs = ps.executeQuery()){
                List<CatalogProduct> list = new ArrayList<>();
                while(rs.next()){
                    list.add(map(rs));
                }
                return list;
            }
        }
    }
    
    public Optional<CatalogProduct> findById(long id) throws SQLException {
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT + " WHERE id = ?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }
    
    private CatalogProduct map(ResultSet rs) throws SQLException {
        CatalogProduct p = new CatalogProduct();
        p.setId(rs.getLong("id"));
        p.setProvider(rs.getString("provider"));
        p.setExternalId(rs.getString("external_id"));
        p.setName(rs.getString("name"));
        p.setCategory(rs.getString("category"));
        p.setDescription(rs.getString("description"));
        Double price = rs.getObject("current_price", Double.class);
        p.setCurrent_price(price);
        p.setCurrency(rs.getString("currency"));
        p.setImageUrl(rs.getString("image_url"));
        p.setProductUrl(rs.getString("product_url"));
        Timestamp synced = rs.getTimestamp("last_synced_at");
        p.setLastSyncedAt(synced == null ? null : synced.toLocalDateTime());
        return p;
    }
}
