package dto.requests;

import java.io.Serializable;

public class RegisterRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    private String fullName;
    private String email;
    private String password;
    private String birthdayMonth;
    private int birthdayDay;
    private String avatarId;

    public RegisterRequest() {
    }

    public RegisterRequest(
            String fullName,
            String email,
            String password,
            String birthdayMonth,
            int birthdayDay,
            String avatarId) {

        this.fullName = fullName;
        this.email = email;
        this.password = password;
        this.birthdayMonth = birthdayMonth;
        this.birthdayDay = birthdayDay;
        this.avatarId = avatarId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public String getBirthdayMonth() {
        return birthdayMonth;
    }

    public int getBirthdayDay() {
        return birthdayDay;
    }

    public String getAvatarId() {
        return avatarId;
    }
}