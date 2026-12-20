/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.shared.dto;

import java.io.Serializable;
import java.sql.Timestamp;

/**
 *
 * @author OMAR
 */
public class OutgoingFriendRequestDTO implements Serializable{
    
     private static final long serialVersionUID = 1L;

    private int requestId;
    private int receiverId;
    private String email;
    private Timestamp createdAt;

    public OutgoingFriendRequestDTO() {
    }

    public OutgoingFriendRequestDTO(
            int requestId,
            int receiverId,
            String email,
            Timestamp createdAt) {

        this.requestId = requestId;
        this.receiverId = receiverId;
        this.email = email;
        this.createdAt = createdAt;
    }

    public int getRequestId() {
        return requestId;
    }

    public void setRequestId(int requestId) {
        this.requestId = requestId;
    }

    public int getReceiverId() {
        return receiverId;
    }

    public void setReceiverId(int receiverId) {
        this.receiverId = receiverId;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}