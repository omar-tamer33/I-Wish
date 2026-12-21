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
public class IncomingFriendRequestDTO implements Serializable{
    private static final long serialVersionUID = 1L;

    private int requestId;
    private int requesterId;
    private String fullName;
    private String email;
    private String avatarUrl;
    private Timestamp createdAt;

    public IncomingFriendRequestDTO() {
    }

    public IncomingFriendRequestDTO(
            int requestId,
            int requesterId,
            String fullName,
            String email,
            String avatarUrl,
            Timestamp createdAt) {

        this.requestId = requestId;
        this.requesterId = requesterId;
        this.fullName = fullName;
        this.email = email;
        this.avatarUrl = avatarUrl;
        this.createdAt = createdAt;
    }

    public int getRequestId() {
        return requestId;
    }

    public void setRequestId(int requestId) {
        this.requestId = requestId;
    }

    public int getRequesterId() {
        return requesterId;
    }

    public void setRequesterId(int requesterId) {
        this.requesterId = requesterId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}
