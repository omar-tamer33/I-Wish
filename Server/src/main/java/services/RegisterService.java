
package services;

import com.iwish.server.dao.UserDAO;
import dto.requests.RegisterRequest;
import dto.response.RegisterResponse;
import utils.PasswordHasher;

import java.sql.SQLException;
import java.security.GeneralSecurityException;
import java.time.Month;
import java.util.Locale;

public class RegisterService {

    private final UserDAO userDAO = new UserDAO();

    public RegisterResponse register(RegisterRequest request) {

        if (request == null ||
            request.getFullName() == null ||
            request.getEmail() == null ||
            request.getPassword() == null ||
            request.getBirthdayMonth() == null ||
            request.getAvatarId() == null) {

            return new RegisterResponse(
                    false, "All registration fields are required."
            );
        }

        String fullName = request.getFullName().trim();
        String email = request.getEmail().trim();
        String password = request.getPassword();
        String birthdayMonth = request.getBirthdayMonth().trim();
        int birthdayDay = request.getBirthdayDay();
        String avatarId = request.getAvatarId().trim();

        if (fullName.isEmpty() ||
            email.isEmpty() ||
            password.isEmpty() ||
            birthdayMonth.isEmpty() ||
            avatarId.isEmpty()) {

            return new RegisterResponse(
                    false, "All registration fields are required."
            );
        }

        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            return new RegisterResponse(
                    false, "Please enter a valid email address."
            );
        }

        if (!isValidBirthday(birthdayMonth, birthdayDay)) {
            return new RegisterResponse(
                    false, "Please enter a valid birthday."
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
                    birthdayMonth,
                    birthdayDay,
                    avatarId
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

            return new RegisterResponse(
                    false, "Registration failed due to a server error."
            );
        }
    }

    private boolean isValidBirthday(String monthName, int day) {

        if (day < 1) {
            return false;
        }

        try {
            Month month = Month.valueOf(
                    monthName.toUpperCase(Locale.ROOT)
            );

            return day <= month.length(true);

        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
