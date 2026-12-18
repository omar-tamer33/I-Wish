/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.shared.dto;

import java.io.Serializable;
import java.time.LocalDate;

/**
 *
 * @author OMAR
 */
public class FriendDTO implements Serializable{
    private static final long serialVersionUID = 1L;
    private int id;
    private String fullName;
    private String email;
    private String avatarUrl;
    private LocalDate birthDate;
    
      public FriendDTO(int id, String fullName, String email, String avatarUrl, LocalDate birthDate) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.avatarUrl = avatarUrl;
        this.birthDate = birthDate;
    }

    public FriendDTO() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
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

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }

  
}
