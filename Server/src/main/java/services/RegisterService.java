
package services;

import com.iwish.server.dao.UserDAO;
import dto.requests.RegisterRequest;
import dto.response.RegisterResponse;
import utils.PasswordHasher;

import java.sql.SQLException;
import java.security.GeneralSecurityException;
import java.time.LocalDate;

public class RegisterService {

    private final UserDAO userDAO = new UserDAO();

    public RegisterResponse register(RegisterRequest request) {

        if (request == null ||
            request.getFullName() == null ||
            request.getEmail() == null ||
            request.getPassword() == null ||
            request.getBirthDate() == null ||
            request.getAvatarUrl() == null) {

            return new RegisterResponse(
                    false, "All registration fields are required."
            );
        }

        String fullName = request.getFullName().trim();
        String email = request.getEmail().trim();
        String password = request.getPassword();
        LocalDate birthDate = request.getBirthDate();
        String avatarUrl = request.getAvatarUrl().trim();

        if (fullName.isEmpty() ||
            email.isEmpty() ||
            password.isEmpty() ||
            avatarUrl.isEmpty()) {

            return new RegisterResponse(
                    false, "All registration fields are required."
            );
        }

        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            return new RegisterResponse(
                    false, "Please enter a valid email address."
            );
        }

        if (birthDate.isAfter(LocalDate.now())) {
            return new RegisterResponse(
                    false, "Birthday cannot be in the future."
            );
        }

        try {

            if (userDAO.emailExists(email)) {
                return new RegisterResponse(
                        false, "Email already exists."
                );
            }

            String passwordHash =
                    PasswordHasher.hashPassword(password);

            boolean inserted = userDAO.insertUser(
                    fullName,
                    email,
                    passwordHash,
                    birthDate,
                    avatarUrl
            );

            if (inserted) {
                return new RegisterResponse(
                        true, "Account created successfully!"
                );
            }

            return new RegisterResponse(
                    false, "Could not create account. Please try again."
            );

        } catch (SQLException | GeneralSecurityException e) {

            e.printStackTrace();

            return new RegisterResponse(
                    false, "Registration failed due to a server error."
            );
        }
    }
}
