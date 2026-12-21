/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dto.requests;

import java.io.Serializable;

/**
 *
 * @author OMAR
 */
public class SendChatMessageRequest implements Serializable{
    
    private static final long serialVersionUID = 1L;
    private int receiverId;
    private String message;

    public SendChatMessageRequest() {
    }

    public SendChatMessageRequest(int receiverId, String message) {
        this.receiverId = receiverId;
        this.message = message;
    }

    public int getReceiverId() {
        return receiverId;
    }

    public void setReceiverId(int receiverId) {
        this.receiverId = receiverId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}