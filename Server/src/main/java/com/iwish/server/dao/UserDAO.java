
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

    private static final String FIND_USER_BY_EMAIL =
            "SELECT PASSWORD_HASH FROM USERS WHERE EMAIL = ?";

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

    public boolean insertUser(
            String fullName,
            String email,
            String passwordHash,
            LocalDate birthDate,
            String avatarId) throws SQLException {

        String query =
                "INSERT INTO USERS "
                + "(FULL_NAME, EMAIL, PASSWORD_HASH, "
                + "BIRTH_DATE, AVATAR_ID, AVATAR_URL) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(query)) {

            statement.setString(1, fullName);
            statement.setString(2, email);
            statement.setString(3, passwordHash);
            statement.setDate(4, Date.valueOf(birthDate));
            statement.setString(5, avatarId);
            statement.setString(6, avatarUrl(avatarId));

            return statement.executeUpdate() == 1;
        }
    }

  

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
                + "AVATAR_ID = ?, "
                + "AVATAR_URL = ? "
                + "WHERE ID = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(query)) {

            statement.setString(1, fullName);
            statement.setDate(2, Date.valueOf(birthDate));
            statement.setString(3, avatarId);
            statement.setString(4, avatarUrl(avatarId));
            statement.setInt(5, userId);

            return statement.executeUpdate() == 1;
        }
    }

    /** Friends, chat and notification screens read AVATAR_URL, not AVATAR_ID. */
    private static String avatarUrl(String avatarId) {
        String file = switch (avatarId == null ? "" : avatarId) {
            case "avatar1" -> "peeps-avatar-alpha (4).png";
            case "avatar2" -> "Gemini_Generated_Image_vyar1qvyar1qvyar (3).png";
            case "avatar3" -> "Gemini_Generated_Image_vyar1qvyar1qvyar (1).png";
            case "avatar4" -> "Gemini_Generated_Image_vyar1qvyar1qvyar (2).png";
            case "avatar5" -> "Gemini_Generated_Image_vyar1qvyar1qvyar.png";
            case "avatar6" -> "jonna-1796810988624.png";
            default -> null;
        };
        return file == null ? null : "/images/Avatars/" + file;
    }
}
