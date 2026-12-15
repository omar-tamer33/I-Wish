
package dao;

import database.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDAO {

    private static final String FIND_USER_BY_EMAIL =
            "SELECT PASSWORD_HASH FROM APP_USERS WHERE EMAIL = ?";

    public String findPasswordHashByEmail(String email)
            throws SQLException {

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(FIND_USER_BY_EMAIL)) {

            statement.setString(1, email);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return resultSet.getString("PASSWORD_HASH");
                }

                return null;
            }
        }
    }


public boolean insertUser(String email, String passwordHash)
        throws SQLException {

    String query = "INSERT INTO APP_USERS (EMAIL, PASSWORD_HASH) "
            + "VALUES (?, ?)";

    try (Connection connection = DatabaseConnection.getConnection();
         PreparedStatement statement =
                 connection.prepareStatement(query)) {

        statement.setString(1, email);
        statement.setString(2, passwordHash);

        return statement.executeUpdate() == 1;
    }
}


}

