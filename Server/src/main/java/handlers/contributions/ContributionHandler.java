/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package handlers.contributions;

/**
 *
 * @author shima
 */


import com.iwish.server.dao.ContributionDAO;
import com.iwish.server.dao.NotificationEvents;
import database.DatabaseConnection;
import dto.requests.ContributionRequest;
import com.iwish.shared.dto.ContributionItemDTO;
import dto.response.ContributionResponse;
import handlers.chat.SecretChatHandler;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class ContributionHandler {
    private static final Object LOCK = new Object();   
    private static final long MAX_VIDEO_BYTES = 50L * 1024 * 1024;
    private static final Path VIDEO_DIR = Paths.get("videos");

    public static ContributionResponse handle(ContributionRequest request) {
        try (Connection con = DatabaseConnection.getConnection()) {
            return switch (request.getAction()) {
                case GET_CONTRIBUTION_INFO -> info(con, request);
                case CONTRIBUTE -> contribute(con, request);
            };
        } catch (Exception e) {
            e.printStackTrace();
            return reply(false, "Server error: " + e.getMessage(), null);
        }
    }

    private static ContributionResponse info(Connection con, ContributionRequest request) throws Exception {
        ContributionDAO dao = new ContributionDAO(con);
        List<ContributionItemDTO> items = new ArrayList<>();
        for (long id : request.getItemIds()) {
            ContributionItemDTO item = dao.findItem(id);
            if (item != null) items.add(item);
        }
        return reply(true, "OK", items);
    }

    private static ContributionResponse contribute(Connection con, ContributionRequest request) throws Exception {
        if (request.getAmounts().isEmpty()) return reply(false, "Nothing to contribute.", null);

        synchronized (LOCK) {
            ContributionDAO dao = new ContributionDAO(con);

            
            for (Map.Entry<Long, BigDecimal> entry : request.getAmounts().entrySet()) {
                ContributionItemDTO item = dao.findItem(entry.getKey());
                BigDecimal amount = entry.getValue();
                if (item == null) return reply(false, "Gift not found.", null);
                if (item.getOwnerId() == request.getUserId())
                    return reply(false, "You can't contribute to your own gift.", null);
                if (item.isCompleted() || item.getRemaining().signum() == 0)
                    return reply(false, item.getGiftName() + " is already fully funded.", null);
                if (amount == null || amount.signum() <= 0)
                    return reply(false, "The amount must be positive.", null);
                if (amount.compareTo(item.getRemaining()) > 0)
                    return reply(false, "The amount for " + item.getGiftName()
                            + " is more than the remaining " + item.getRemaining() + ".", null);
            }

           
            String videoPath = saveVideo(request);
            con.setAutoCommit(false);
            try {
                NotificationEvents events = new NotificationEvents(con);
                for (Map.Entry<Long, BigDecimal> entry : request.getAmounts().entrySet()) {
                    long id = dao.insert(entry.getKey(), request.getUserId(),
                            entry.getValue().setScale(2, RoundingMode.HALF_UP), videoPath);
                    events.contributionAdded(id);
                }
                con.commit();
            } catch (Exception e) {
                con.rollback();
                deleteQuietly(videoPath);   
                throw e;
            }
        }
        // every contributor joins the gift's secret chat
        for (long giftId : request.getAmounts().keySet()) {
            try {
                SecretChatHandler.addMember(giftId, request.getUserId());
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return reply(true, "Contribution saved.", null);
    }

    private static String saveVideo(ContributionRequest request) throws IOException {
        byte[] bytes = request.getVideoBytes();
        if (bytes == null || bytes.length == 0) return null;   
        if (bytes.length > MAX_VIDEO_BYTES) throw new IOException("The video is bigger than 50 MB.");
        String name = request.getVideoFileName() == null ? "" : request.getVideoFileName();
        String ext = name.contains(".") ? name.substring(name.lastIndexOf('.')).toLowerCase() : ".mp4";
        if (!ext.matches("\\.[a-z0-9]{2,4}")) ext = ".mp4";
        Files.createDirectories(VIDEO_DIR);
        Path file = VIDEO_DIR.resolve(UUID.randomUUID() + ext);
        Files.write(file, bytes);
        return file.toString();
    }

    private static void deleteQuietly(String path) {
        try {
            if (path != null) Files.deleteIfExists(Paths.get(path));
        } catch (IOException ignored) {
        }
    }

    private static ContributionResponse reply(boolean success, String message, List<ContributionItemDTO> items) {
        ContributionResponse response = new ContributionResponse();
        response.setSuccess(success);
        response.setMessage(message);
        if (items != null) response.setItems(items);
        return response;
    }
}