/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dto.response;

import com.iwish.shared.dto.ChatMessageDTO;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author OMAR
 */
public class ChatHistoryResponse implements Serializable{
    private static final long serialVersionUID = 1L;

    private boolean success;
    private String message;
    private List<ChatMessageDTO> messages;

    public ChatHistoryResponse() {
        this.messages = new ArrayList<>();
    }

    public ChatHistoryResponse(boolean success, String message, List<ChatMessageDTO> messages) {
        this.success = success;
        this.message = message;
        this.messages = messages != null ? messages : new ArrayList<>();
    }
    
    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public List<ChatMessageDTO> getMessages() {
        return messages;
    }
}
