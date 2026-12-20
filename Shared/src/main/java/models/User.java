
package models;

import java.io.Serializable;
import java.time.LocalDate;

public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    private int userId;
    private String fullName;
    private String email;
    private LocalDate birthDate;
    private String avatarId;

    public User() {
    }

    public User(
            int userId,
            String fullName,
            String email,
            LocalDate birthDate,
            String avatarId) {

        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.birthDate = birthDate;
        this.avatarId = avatarId;
    }


    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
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

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }

    public String getAvatarId() {
        return avatarId;
    }

    public void setAvatarId(String avatarId) {
        this.avatarId = avatarId;
    }

    //  old code that reads month and day

    public String getBirthdayMonth() {
        return birthDate == null ? null
                : birthDate.getMonth().name();
    }

    public int getBirthdayDay() {
        return birthDate == null ? 0
                : birthDate.getDayOfMonth();
    }
}
