
package dto.requests;

import java.io.Serializable;
import java.time.LocalDate;

public class RegisterRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    private String fullName;
    private String email;
    private String password;
    private LocalDate birthDate;
    private String avatarId;

    public RegisterRequest() {
    }

    public RegisterRequest(
            String fullName,
            String email,
            String password,
            LocalDate birthDate,
            String avatarId) {

        this.fullName = fullName;
        this.email = email;
        this.password = password;
        this.birthDate = birthDate;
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

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public String getAvatarId() {
        return avatarId;
    }
}
