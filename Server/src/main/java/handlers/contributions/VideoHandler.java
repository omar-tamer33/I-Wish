/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package handlers.contributions;

/**
 *
 * @author shima
 */
import database.DatabaseConnection;
import dto.requests.VideoRequest;
import dto.response.VideoResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class VideoHandler {
    private static final Path DEFAULT_VIDEO = Paths.get("videos", "default.mp4");

    public static VideoResponse handle(VideoRequest request) {
        try (Connection con = DatabaseConnection.getConnection()) {
            long giftId = request.getGiftId();
            int userId = request.getUserId();

            
            int ownerId;
            String status;
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT owner_id, status FROM wishlist_items WHERE id = ?")) {
                ps.setLong(1, giftId);
                try (ResultSet r = ps.executeQuery()) {
                    if (!r.next()) return fail("Gift not found.");
                    ownerId = r.getInt("owner_id");
                    status = r.getString("status");
                }
            }
            if (!"COMPLETED".equals(status)) return fail("This gift is not completed yet.");

            
            boolean allowed = ownerId == userId;
            if (!allowed) {
                try (PreparedStatement ps = con.prepareStatement(
                        "SELECT COUNT(*) FROM contributions WHERE wishlist_item_id = ? AND contributor_id = ?")) {
                    ps.setLong(1, giftId);
                    ps.setInt(2, userId);
                    try (ResultSet r = ps.executeQuery()) {
                        r.next();
                        allowed = r.getInt(1) > 0;
                    }
                }
            }
            if (!allowed) return fail("You are not part of this gift.");

            
            Path file = DEFAULT_VIDEO;
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT video_path FROM contributions WHERE wishlist_item_id = ? AND video_path IS NOT NULL "
                    + "ORDER BY created_at DESC, id DESC FETCH FIRST 1 ROWS ONLY")) {
                ps.setLong(1, giftId);
                try (ResultSet r = ps.executeQuery()) {
                    if (r.next()) {
                        Path custom = Paths.get(r.getString("video_path"));
                        if (Files.exists(custom)) file = custom;   
                    }
                }
            }
            if (!Files.exists(file)) return fail("No video available. Put a default.mp4 in the server's videos folder.");

            return new VideoResponse(true, "OK", file.getFileName().toString(), Files.readAllBytes(file));
        } catch (Exception e) {
            e.printStackTrace();
            return fail("Server error: " + e.getMessage());
        }
    }

    private static VideoResponse fail(String message) {
        return new VideoResponse(false, message, null, null);
    }
}
