
package com.iwish.shared.dto;

import java.io.Serializable;
import java.time.LocalDate;

public class FriendDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private int id;
    private String fullName;
    private String email;
    private String avatarId;
    private LocalDate birthDate;

    public FriendDTO() {
    }

    public FriendDTO(
            int id,
            String fullName,
            String email,
            String avatarId,
            LocalDate birthDate) {

        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.avatarId = avatarId;
        this.birthDate = birthDate;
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

    public String getAvatarId() {
        return avatarId;
    }

    public void setAvatarId(String avatarId) {
        this.avatarId = avatarId;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }
}
