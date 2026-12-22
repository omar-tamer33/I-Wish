
package handlers.chat;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.nio.file.DirectoryStream;

public class SecretChatHandler {

    private static final Path CHAT_DIRECTORY =
            Paths.get("secret-chat-data");

    private SecretChatHandler() {
    }

    private static void prepare(long giftId) throws IOException {

        if (giftId <= 0) {
            throw new IllegalArgumentException("Invalid gift ID.");
        }

        Files.createDirectories(CHAT_DIRECTORY);
    }

    private static Path getMembersFile(long giftId) {
        return CHAT_DIRECTORY.resolve(giftId + ".members");
    }

    private static Path getMessagesFile(long giftId) {
        return CHAT_DIRECTORY.resolve(giftId + ".messages");
    }

    public static synchronized Map<Integer, Long> getMemberJoinTimes(
            long giftId) throws IOException {

        prepare(giftId);

        Map<Integer, Long> members = new HashMap<>();
        Path file = getMembersFile(giftId);

        if (!Files.exists(file)) {
            return members;
        }

        for (String line :
                Files.readAllLines(file, StandardCharsets.UTF_8)) {

            try {
                String[] parts = line.trim().split("\\|", 2);

                int userId = Integer.parseInt(parts[0]);

                long joinedAt = parts.length == 2
                        ? Long.parseLong(parts[1])
                        : 0L;

                if (userId > 0) {
                    members.put(userId, joinedAt);
                }

            } catch (NumberFormatException ignored) {
            }
        }

        return members;
    }

    public static synchronized Set<Integer> getMembers(long giftId)
            throws IOException {

        return new HashSet<>(
                getMemberJoinTimes(giftId).keySet()
        );
    }

    public static synchronized boolean isMember(
            long giftId, int userId) throws IOException {

        return getMemberJoinTimes(giftId).containsKey(userId);
    }

    public static synchronized long getMemberJoinTime(
            long giftId, int userId) throws IOException {

        Long joinedAt = getMemberJoinTimes(giftId).get(userId);

        return joinedAt == null ? -1L : joinedAt;
    }

    public static synchronized boolean addMember(
            long giftId, int userId) throws IOException {

        prepare(giftId);

        if (userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID.");
        }

        if (isMember(giftId, userId)) {
            return false;
        }

        long joinedAt = System.currentTimeMillis();

        String record = userId + "|" + joinedAt
                + System.lineSeparator();

        Files.writeString(
                getMembersFile(giftId),
                record,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND
        );

        return true;
    }
    
    
    public static synchronized List<Long> getGiftIdsForMember(
        int userId) throws IOException {

    if (userId <= 0) {
        throw new IllegalArgumentException("Invalid user ID.");
    }

    List<Long> giftIds = new ArrayList<>();

    if (!Files.exists(CHAT_DIRECTORY)) {
        return giftIds;
    }

    try (DirectoryStream<Path> files =
            Files.newDirectoryStream(CHAT_DIRECTORY, "*.members")) {

        for (Path file : files) {

            String fileName = file.getFileName().toString();
            String idText = fileName.substring(
                    0, fileName.length() - ".members".length()
            );

            try {
                long giftId = Long.parseLong(idText);

                if (giftId > 0 && isMember(giftId, userId)) {
                    giftIds.add(giftId);
                }

            } catch (NumberFormatException ignored) {
            }
        }
    }

    giftIds.sort(Long::compareTo);

    return giftIds;
}
    

    public static synchronized StoredMessage saveMessage(
            long giftId,
            int senderId,
            String message) throws IOException {

        prepare(giftId);

        if (senderId <= 0) {
            throw new IllegalArgumentException("Invalid sender ID.");
        }

        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("Message is empty.");
        }

        if (!isMember(giftId, senderId)) {
            throw new SecurityException(
                    "You are not allowed to send messages in this secret chat."
            );
        }

        String messageId = UUID.randomUUID().toString();
        long timestamp = System.currentTimeMillis();

        String encodedMessage = Base64.getEncoder().encodeToString(
                message.getBytes(StandardCharsets.UTF_8)
        );

        String line = messageId + "|"
                + timestamp + "|"
                + senderId + "|"
                + encodedMessage
                + System.lineSeparator();

        Files.writeString(
                getMessagesFile(giftId),
                line,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND
        );

        return new StoredMessage(
                messageId, timestamp, senderId, message
        );
    }

    public static synchronized List<StoredMessage> getMessages(
            long giftId) throws IOException {

        prepare(giftId);

        List<StoredMessage> messages = new ArrayList<>();
        Path file = getMessagesFile(giftId);

        if (!Files.exists(file)) {
            return messages;
        }

        for (String line :
                Files.readAllLines(file, StandardCharsets.UTF_8)) {

            try {
                String[] parts = line.split("\\|", 4);

                if (parts.length != 4) {
                    continue;
                }

                String messageId = parts[0];
                long timestamp = Long.parseLong(parts[1]);
                int senderId = Integer.parseInt(parts[2]);

                String message = new String(
                        Base64.getDecoder().decode(parts[3]),
                        StandardCharsets.UTF_8
                );

                messages.add(new StoredMessage(
                        messageId, timestamp, senderId, message
                ));

            } catch (Exception ignored) {
            }
        }

        return messages;
    }

    public static synchronized List<StoredMessage> getMessagesForMember(
            long giftId, int userId) throws IOException {

        List<StoredMessage> visibleMessages = new ArrayList<>();

        long joinedAt = getMemberJoinTime(giftId, userId);

        if (joinedAt < 0) {
            throw new SecurityException(
                    "You are not a member of this secret chat."
            );
        }

        List<StoredMessage> allMessages = getMessages(giftId);

        for (StoredMessage message : allMessages) {

            if (message.getTimestamp() >= joinedAt) {
                visibleMessages.add(message);
            }
        }

        return visibleMessages;
    }

    public static class StoredMessage {

        private final String messageId;
        private final long timestamp;
        private final int senderId;
        private final String message;

        public StoredMessage(
                String messageId,
                long timestamp,
                int senderId,
                String message) {

            this.messageId = messageId;
            this.timestamp = timestamp;
            this.senderId = senderId;
            this.message = message;
        }

        public String getMessageId() {
            return messageId;
        }

        public long getTimestamp() {
            return timestamp;
        }

        public int getSenderId() {
            return senderId;
        }

        public String getMessage() {
            return message;
        }
    }
}
