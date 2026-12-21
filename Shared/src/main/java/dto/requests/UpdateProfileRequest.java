
package dto.requests;

import java.io.Serializable;
import java.time.LocalDate;

public class UpdateProfileRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    private int userId;
    private String fullName;
    private LocalDate birthDate;
    private String avatarUrl;

    public UpdateProfileRequest() {
    }

    public UpdateProfileRequest(
            int userId,
            String fullName,
            LocalDate birthDate,
            String avatarUrl) {

        this.userId = userId;
        this.fullName = fullName;
        this.birthDate = birthDate;
        this.avatarUrl = avatarUrl;
    }

    public int getUserId() {
        return userId;
    }

    public String getFullName() {
        return fullName;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }
}
