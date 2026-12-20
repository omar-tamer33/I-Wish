package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.DatabaseMetaData;

public class DatabaseConnection {

    private static final String URL =
            "jdbc:derby://localhost:1527/IWISH_DB";

    private static final String USER = "root";
    private static final String PASSWORD = "root";

    // Establish database connection
    public static Connection getConnection() throws SQLException {

        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    // Print Derby database and JDBC driver versions
    public static void printDatabaseVersion() throws SQLException {

        try (Connection connection = getConnection()) {

            DatabaseMetaData metadata = connection.getMetaData();

            System.out.println(
                    "Derby Version: "
                    + metadata.getDatabaseProductVersion()
            );

            System.out.println(
                    "JDBC Driver Version: "
                    + metadata.getDriverVersion()
            );
        }
    }
}