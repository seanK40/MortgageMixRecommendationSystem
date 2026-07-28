package mortgage.db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class DatabaseSeeder {
    public static void seedUsers() {
        String sql = "INSERT INTO users (full_name, property_value, monthly_income) VALUES (?, ?, ?)";
        
        try (Connection conn = DBConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            for (int i = 1; i <= 1000; i++) {
                pstmt.setString(1, "User " + i);
                pstmt.setDouble(2, 1000000 + (i * 100));
                pstmt.setDouble(3, 5000 + (i * 10));
                pstmt.addBatch(); // מוסיף לערימה
            }
            pstmt.executeBatch(); // מריץ את כל ה-1000 בבת אחת
            System.out.println("Success: 1000 users seeded!");
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        seedUsers();
    }
}