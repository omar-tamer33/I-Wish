
package database;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseInitializer {

    public static void initialize() throws SQLException {

        String query = "CREATE TABLE APP_USERS ("
                + "USER_ID INT NOT NULL GENERATED ALWAYS AS IDENTITY PRIMARY KEY, "
                + "EMAIL VARCHAR(255) NOT NULL UNIQUE, "
                + "PASSWORD_HASH VARCHAR(255) NOT NULL"
                + ")";

        try (Connection connection = DatabaseConnection.getConnection()) {

            boolean tableExists;

            try (ResultSet tables = connection.getMetaData()
                    .getTables(null, null, "APP_USERS", new String[]{"TABLE"})) {

                tableExists = tables.next();
            }

            if (!tableExists) {
                try (Statement statement = connection.createStatement()) {
                    statement.executeUpdate(query);
                    
                }
            }
            System.out.println("APP_USERS table is ready!");
        }
    }
}
