
package database;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseInitializer {

    public static void initialize() throws SQLException {

        String query = "CREATE TABLE APP_USERS ("
                + "USER_ID INT NOT NULL GENERATED ALWAYS AS IDENTITY PRIMARY KEY, "
                + "FULL_NAME VARCHAR(100), "
                + "EMAIL VARCHAR(255) NOT NULL UNIQUE, "
                + "PASSWORD_HASH VARCHAR(255) NOT NULL, "
                + "BIRTHDAY_MONTH VARCHAR(15), "
                + "BIRTHDAY_DAY SMALLINT, "
                + "AVATAR_ID VARCHAR(100)"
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
            
            addColumnIfMissing(connection, "FULL_NAME", "VARCHAR(100)");
            addColumnIfMissing(connection, "BIRTHDAY_MONTH", "VARCHAR(15)");
            addColumnIfMissing(connection, "BIRTHDAY_DAY", "SMALLINT");
            addColumnIfMissing(connection, "AVATAR_ID", "VARCHAR(100)");
            
            System.out.println("APP_USERS table is ready!");
        }
    }
    
    private static void addColumnIfMissing(
            Connection connection,
            String columnName,
            String columnType) throws SQLException {

        boolean columnExists;

        try (ResultSet columns = connection.getMetaData()
                .getColumns(null, null, "APP_USERS", columnName)) {

            columnExists = columns.next();
        }

        if (!columnExists) {
            String query = "ALTER TABLE APP_USERS ADD COLUMN "
                    + columnName + " " + columnType;

            try (Statement statement = connection.createStatement()) {
                statement.executeUpdate(query);
            }
        }
    }    
}
