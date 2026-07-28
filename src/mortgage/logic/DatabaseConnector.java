package mortgage.logic;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnector {
    // Replace 'password' with your actual MySQL password
    private static final String URL = "jdbc:mysql://localhost:3306/mortgage_system";
    private static final String USER = "root";
    private static final String PASSWORD = "password"; 

    public static Connection getConnection() throws SQLException {
        try {
            // Loading the driver manually for older Java versions
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL Driver not found!", e);
        }
    }
}