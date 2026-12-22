/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package storage;

import com.iwish.shared.dto.ChatMessageDTO;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author OMAR
 */
public class ChatFileStorage {
    
    private static final String CHAT_DIRECTORY = "data/chats";

    public synchronized void saveMessage(int userId, int friendId, ChatMessageDTO message) throws IOException {
        Path filePath = getConversationPath(userId, friendId);

        Files.createDirectories(filePath.getParent());

        List<ChatMessageDTO> messages = getMessages(userId, friendId);
        messages.add(message);

        try (ObjectOutputStream out = new ObjectOutputStream(
                Files.newOutputStream(filePath, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING))) {
            out.writeObject(messages);
        }
    }

    @SuppressWarnings("unchecked")
    public synchronized List<ChatMessageDTO> getMessages(int userId, int friendId) throws IOException {
        Path filePath = getConversationPath(userId, friendId);

        if (!Files.exists(filePath)) {
            return new ArrayList<>();
        }

        try (ObjectInputStream in = new ObjectInputStream(
                Files.newInputStream(filePath))) {

            return (List<ChatMessageDTO>) in.readObject();

        } catch (ClassNotFoundException | ClassCastException e) {
            throw new IOException("Could not read chat history.", e);
        }
    }

    private Path getConversationPath(int userId, int friendId) {

        int firstId = Math.min(userId, friendId);
        int secondId = Math.max(userId, friendId);

        return Paths.get(CHAT_DIRECTORY, firstId + "_" + secondId + ".dat");
    }
}
