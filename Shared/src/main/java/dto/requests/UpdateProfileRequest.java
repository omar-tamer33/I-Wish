
package dto.requests;

import java.io.Serializable;
import java.time.LocalDate;

public class UpdateProfileRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    private int userId;
    private String fullName;
    private LocalDate birthDate;
    private String avatarId;

    public UpdateProfileRequest() {
    }

    public UpdateProfileRequest(
            int userId,
            String fullName,
            LocalDate birthDate,
            String avatarId) {

        this.userId = userId;
        this.fullName = fullName;
        this.birthDate = birthDate;
        this.avatarId = avatarId;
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

    public String getAvatarId() {
        return avatarId;
    }
}
