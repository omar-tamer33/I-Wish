/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.shared.dto;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 *
 * @author OMAR
 */
public class ChatMessageDTO implements Serializable{
    
    private static final long serialVersionUID = 1L;

    private int senderId;
    private int receiverId;
    private String message;
    private LocalDateTime sentAt;

    public ChatMessageDTO() {
    }

    public ChatMessageDTO(int senderId, int receiverId, String message, LocalDateTime sentAt) {
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.message = message;
        this.sentAt = sentAt;
    }

    public int getSenderId() {
        return senderId;
    }

    public void setSenderId(int senderId) {
        this.senderId = senderId;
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

    public LocalDateTime getSentAt() {
        return sentAt;
    }

    public void setSentAt(LocalDateTime sentAt) {
        this.sentAt = sentAt;
    }
}