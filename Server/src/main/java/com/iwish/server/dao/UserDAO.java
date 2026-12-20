package com.iwish.server.dao;
import models.User;
import database.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDAO {

    private static final String FIND_USER_BY_EMAIL =
            "SELECT PASSWORD_HASH FROM APP_USERS WHERE EMAIL = ?";

    private static final String FIND_USER_ID_BY_EMAIL =
            "SELECT USER_ID FROM APP_USERS WHERE EMAIL = ?";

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

    public int findUserIdByEmail(String email) throws SQLException {

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(FIND_USER_ID_BY_EMAIL)) {

            statement.setString(1, email);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return resultSet.getInt("USER_ID");
                }

                return -1;
            }
        }
    }

    public boolean emailExists(String email) throws SQLException {

        String query = "SELECT 1 FROM APP_USERS WHERE EMAIL = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(query)) {

            statement.setString(1, email);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    public boolean insertUser(
            String fullName,
            String email,
            String passwordHash,
            String birthdayMonth,
            int birthdayDay,
            String avatarId) throws SQLException {

        String query =
                "INSERT INTO APP_USERS "
                + "(FULL_NAME, EMAIL, PASSWORD_HASH, "
                + "BIRTHDAY_MONTH, BIRTHDAY_DAY, AVATAR_ID) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(query)) {

            statement.setString(1, fullName);
            statement.setString(2, email);
            statement.setString(3, passwordHash);
            statement.setString(4, birthdayMonth);
            statement.setInt(5, birthdayDay);
            statement.setString(6, avatarId);

            return statement.executeUpdate() == 1;
        }
    }

    public boolean insertUser(String email, String passwordHash)
            throws SQLException {

        String query =
                "INSERT INTO APP_USERS (EMAIL, PASSWORD_HASH) VALUES (?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(query)) {

            statement.setString(1, email);
            statement.setString(2, passwordHash);

            return statement.executeUpdate() == 1;
        }
    }
    
    public User findUserById(int userId) throws SQLException {

    String query =
            "SELECT USER_ID, FULL_NAME, EMAIL, "
            + "BIRTHDAY_MONTH, BIRTHDAY_DAY, AVATAR_ID "
            + "FROM APP_USERS WHERE USER_ID = ?";

    try (Connection connection = DatabaseConnection.getConnection();
         PreparedStatement statement =
                 connection.prepareStatement(query)) {

        statement.setInt(1, userId);

        try (ResultSet resultSet = statement.executeQuery()) {

            if (resultSet.next()) {

                return new User(
                        resultSet.getInt("USER_ID"),
                        resultSet.getString("FULL_NAME"),
                        resultSet.getString("EMAIL"),
                        resultSet.getString("BIRTHDAY_MONTH"),
                        resultSet.getInt("BIRTHDAY_DAY"),
                        resultSet.getString("AVATAR_ID")
                );
            }

            return null;
        }
    }
}
}