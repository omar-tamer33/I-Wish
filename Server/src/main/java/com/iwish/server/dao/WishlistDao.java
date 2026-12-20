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
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import models.WishList;

/**
 *
 * @author Hany
 */
public class WishlistDao {
    private static final String FIND_BY_OWNER = 
            "SELECT l.id, l.name, "
          + "(SELECT COUNT(*) FROM wishlist_items i "
          + "   WHERE i.wishlist_id = l.id) AS wish_count, "
          + "(SELECT COUNT(*) FROM wishlist_items i "
          + "   WHERE i.wishlist_id = l.id AND EXISTS "
          + "   (SELECT 1 FROM contributions c WHERE c.wishlist_item_id = i.id))"
          + "   AS protected_wishes, "
          + "(SELECT SUM(c.amount) FROM contributions c "
          + "   JOIN wishlist_items i ON c.wishlist_item_id = i.id "
          + "   WHERE i.wishlist_id = l.id) AS protected_total "
          + "FROM wishlists l WHERE l.owner_id = ? ORDER BY l.name";
    
    public List<WishList> findByOwner(int ownerId) throws SQLException {
        try (Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(FIND_BY_OWNER)){
            ps.setInt(1, ownerId);
            try(ResultSet rs = ps.executeQuery()){
                List<WishList> lists = new ArrayList<>();
                while (rs.next()){
                    lists.add(new WishList(
                            rs.getLong("id"),
                            rs.getString("name"),
                            rs.getInt("wish_count"),
                            rs.getInt("protected_wishes"),
                            rs.getDouble("protected_total")));
                }
                return lists;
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
    
    private boolean nameExists(Connection con, int ownerId, String name,
                               long excludeId) throws SQLException {
        return count(con, "SELECT COUNT(*) FROM wishlists "
                + "WHERE owner_id = ? AND UPPER(name) = ? AND id <> ?",
                ownerId, name.toUpperCase(Locale.ROOT), excludeId) > 0;
    }
    
    public void create(int ownerId, String name) throws SQLException {
        try(Connection con = DatabaseConnection.getConnection()){
            if (nameExists(con, ownerId, name, 0)) {
                throw new IllegalArgumentException(
                        "You already have a list with this name.");
            }
            try(PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO wishlists (owner_id, name) VALUES (?, ?)")) {
                ps.setInt(1, ownerId);
                ps.setString(2, name);
                ps.executeUpdate();
            }
        }
    }
    
    public void rename(int ownerId, long listId, String name) throws SQLException {
        try(Connection con = DatabaseConnection.getConnection()){
            if (nameExists(con, ownerId, name, listId)) {
                throw new IllegalArgumentException(
                        "You already have a list with this name.");
            }
            try (PreparedStatement ps = con.prepareStatement(
                    "UPDATE wishlists SET name = ? WHERE id = ? AND owner_id = ?")) {
                ps.setString(1, name);
                ps.setLong(2, listId);
                ps.setInt(3, ownerId);
                if (ps.executeUpdate() == 0) {
                    throw new IllegalArgumentException("List not found.");
                }
            }
        }
    }
    
    private void run (Connection con, String sql, Object... params)throws SQLException{
        try(PreparedStatement ps = con.prepareStatement(sql)){
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            ps.executeUpdate();
        }
    }
    
    public void delete (int ownerId, long listId) throws SQLException {
        try (Connection con = DatabaseConnection.getConnection()){
            con.setAutoCommit(false);
            try{
                if(count(con, "SELECT COUNT(*) FROM wishlists "
                        + "WHERE id = ? AND owner_id = ?", listId, ownerId) == 0){
                    throw new IllegalArgumentException("List not found.");
                }
                if(count(con, "SELECT COUNT(*) FROM contributions c "
                        + "JOIN wishlist_items i ON c.wishlist_item_id = i.id "
                        + "WHERE i.wishlist_id = ?", listId) > 0){
                    throw new IllegalArgumentException(
                            "This list has contributions and can't be deleted.");
                }
                run(con, "DELETE FROM wishlist_items WHERE wishlist_id = ?", listId);
                run(con, "DELETE FROM wishlists WHERE id = ?", listId);
                con.commit();
            }catch (SQLException | RuntimeException e){
                con.rollback();
                throw e;
            }
        }
    }
}
