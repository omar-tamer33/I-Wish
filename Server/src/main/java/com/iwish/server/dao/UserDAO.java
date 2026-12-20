
package com.iwish.server.dao;

import models.User;
import database.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.time.LocalDate;

public class UserDAO {

    // 1. Get password hash using email
    private static final String FIND_USER_BY_EMAIL =
            "SELECT PASSWORD_HASH FROM USERS WHERE EMAIL = ?";

    // 2. Get user ID using email
    private static final String FIND_USER_ID_BY_EMAIL =
            "SELECT ID FROM USERS WHERE EMAIL = ?";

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
                    return resultSet.getInt("ID");
                }

                return -1;
            }
        }
    }

    // 3. Check if email already exists
    public boolean emailExists(String email) throws SQLException {

        String query = "SELECT 1 FROM USERS WHERE EMAIL = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(query)) {

            statement.setString(1, email);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    // 4. Insert a new user with complete birth date
    public boolean insertUser(
            String fullName,
            String email,
            String passwordHash,
            LocalDate birthDate,
            String avatarId) throws SQLException {

        String query =
                "INSERT INTO USERS "
                + "(FULL_NAME, EMAIL, PASSWORD_HASH, "
                + "BIRTH_DATE, AVATAR_ID) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(query)) {

            statement.setString(1, fullName);
            statement.setString(2, email);
            statement.setString(3, passwordHash);
            statement.setDate(4, Date.valueOf(birthDate));
            statement.setString(5, avatarId);

            return statement.executeUpdate() == 1;
        }
    }

  

    // 6. Find user by ID
    public User findUserById(int userId) throws SQLException {

        String query =
                "SELECT ID, FULL_NAME, EMAIL, "
                + "BIRTH_DATE, AVATAR_ID "
                + "FROM USERS WHERE ID = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(query)) {

            statement.setInt(1, userId);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {

                    Date sqlDate = resultSet.getDate("BIRTH_DATE");

                    LocalDate birthDate = (sqlDate == null)
                            ? null
                            : sqlDate.toLocalDate();

                    return new User(
                            resultSet.getInt("ID"),
                            resultSet.getString("FULL_NAME"),
                            resultSet.getString("EMAIL"),
                            birthDate,
                            resultSet.getString("AVATAR_ID")
                    );
                }

                return null;
            }
        }
    }
    
    
    public boolean updateUserProfile(
            int userId,
            String fullName,
            LocalDate birthDate,
            String avatarId) throws SQLException {

        String query =
                "UPDATE USERS SET "
                + "FULL_NAME = ?, "
                + "BIRTH_DATE = ?, "
                + "AVATAR_ID = ? "
                + "WHERE ID = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(query)) {

            statement.setString(1, fullName);
            statement.setDate(2, Date.valueOf(birthDate));
            statement.setString(3, avatarId);
            statement.setInt(4, userId);

            return statement.executeUpdate() == 1;
        }
    }

}
