package mortgage.db;
import java.sql.*;

public class DBConnector {
    private static final String URL = "jdbc:mysql://127.0.0.1:3306/mortgage_app?serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASS = "Snh2Dgt$100";

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver"); // מונע שגיאת דרייבר
        } catch (ClassNotFoundException e) {
            throw new SQLException("Connector JAR missing!");
        }
        return DriverManager.getConnection(URL, USER, PASS);
    }
}