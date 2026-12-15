
package database;

import java.sql.Connection;    //connection database
import java.sql.DriverManager;    //for open connection 
import java.sql.SQLException;   //handle ex


public class DatabaseConnection {
    
    private static final String URL =
"jdbc:derby://localhost:1527/IWISH_DB";
    
    private static final String USER = "root";
    private static final String PASSWORD = "root";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
    
}
