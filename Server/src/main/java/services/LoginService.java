package services;

import com.iwish.server.dao.UserDAO;
import dto.requests.LoginRequest;
import dto.response.LoginResponse;
import utils.PasswordHasher;

import java.sql.SQLException;
import java.security.GeneralSecurityException;

public class LoginService {

    private final UserDAO userDAO = new UserDAO();

    public LoginResponse login(LoginRequest request) {

        if (request == null ||
            request.getEmail() == null ||
            request.getPassword() == null ||
            request.getEmail().trim().isEmpty() ||
            request.getPassword().isEmpty()) {

            return new LoginResponse(
                    false,
                    "Email and password are required."
            );
        }

        try {

            String email = request.getEmail().trim();
            String password = request.getPassword();

            String storedHash =
                    userDAO.findPasswordHashByEmail(email);

            if (storedHash == null) {
                return new LoginResponse(
                        false,
                        "Invalid email or password."
                );
            }

            boolean passwordMatches =
                    PasswordHasher.verifyPassword(password, storedHash);

            if (!passwordMatches) {
                return new LoginResponse(
                        false,
                        "Invalid email or password."
                );
            }

            int userId = userDAO.findUserIdByEmail(email);

            if (userId == -1) {
                return new LoginResponse(
                        false,
                        "Invalid email or password."
                );
            }

            return new LoginResponse(
                    true,
                    "Login successful!",
                    userId
            );

        } catch (SQLException | GeneralSecurityException e) {

            return new LoginResponse(
                    false,
                    "Login failed due to a server error."
            );
        }
    }
}