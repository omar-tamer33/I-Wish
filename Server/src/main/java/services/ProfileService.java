package services;

import com.iwish.server.dao.UserDAO;
import dto.requests.ProfileRequest;
import dto.response.ProfileResponse;
import models.User;

import java.sql.SQLException;

public class ProfileService {

    private final UserDAO userDAO = new UserDAO();

    public ProfileResponse getProfile(ProfileRequest request) {

        if (request == null || request.getUserId() <= 0) {

            return new ProfileResponse(
                    false,
                    "Invalid user ID.",
                    null
            );
        }

        try {

            User user = userDAO.findUserById(request.getUserId());

            if (user == null) {

                return new ProfileResponse(
                        false,
                        "User profile not found.",
                        null
                );
            }

            return new ProfileResponse(
                    true,
                    "Profile loaded successfully.",
                    user
            );

        } catch (SQLException e) {

            return new ProfileResponse(
                    false,
                    "Failed to load user profile.",
                    null
            );
        }
    }
}