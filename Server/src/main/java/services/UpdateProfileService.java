package services;

import com.iwish.server.dao.UserDAO;
import dto.requests.UpdateProfileRequest;
import dto.response.UpdateProfileResponse;

import java.sql.SQLException;
import java.time.LocalDate;

public class UpdateProfileService {

    private final UserDAO userDAO = new UserDAO();

    public UpdateProfileResponse updateProfile(
            UpdateProfileRequest request) {

        if (request == null || request.getUserId() <= 0) {

            return new UpdateProfileResponse(
                    false,
                    "Invalid update request."
            );
        }

        String fullName = request.getFullName();

        if (fullName == null || fullName.isBlank()) {

            return new UpdateProfileResponse(
                    false,
                    "Full name is required."
            );
        }

        fullName = fullName.trim();

        if (fullName.length() > 100) {

            return new UpdateProfileResponse(
                    false,
                    "Full name cannot exceed 100 characters."
            );
        }

        LocalDate birthDate = request.getBirthDate();

        if (birthDate == null) {

            return new UpdateProfileResponse(
                    false,
                    "Birthday is required."
            );
        }

        if (birthDate.isAfter(LocalDate.now())) {

            return new UpdateProfileResponse(
                    false,
                    "Birthday cannot be in the future."
            );
        }

        String avatarId = request.getAvatarId();

        if (!isValidAvatar(avatarId)) {

            return new UpdateProfileResponse(
                    false,
                    "Please select a valid avatar."
            );
        }

        try {

            boolean updated = userDAO.updateUserProfile(
                    request.getUserId(),
                    fullName,
                    birthDate,
                    avatarId
            );

            if (!updated) {

                return new UpdateProfileResponse(
                        false,
                        "User profile was not found."
                );
            }

            return new UpdateProfileResponse(
                    true,
                    "Profile updated successfully."
            );

        } catch (SQLException e) {

            e.printStackTrace();

            return new UpdateProfileResponse(
                    false,
                    "Failed to update profile."
            );
        }
    }

    private boolean isValidAvatar(String avatarId) {

        return "avatar1".equals(avatarId)
                || "avatar2".equals(avatarId)
                || "avatar3".equals(avatarId)
                || "avatar4".equals(avatarId)
                || "avatar5".equals(avatarId)
                || "avatar6".equals(avatarId);
    }
}
