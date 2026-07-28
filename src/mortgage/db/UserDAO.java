package mortgage.db;

import mortgage.model.User;
import java.sql.*;
import javax.swing.JOptionPane;

public class UserDAO {
	public int saveUser(User user) {
	    String sql = "INSERT INTO users (username, total_loan_amount, down_payment, monthly_income) VALUES (?, ?, ?, ?)";

	    try (Connection conn = DBConnector.getConnection();
	         PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
	        
	        pstmt.setString(1, "GuestUser"); 
	        pstmt.setDouble(2, user.getTotalLoanAmount());
	        pstmt.setDouble(3, user.getDownPayment());
	        pstmt.setDouble(4, user.getMonthlyIncome());
	        
	        pstmt.executeUpdate();

	        // שליפת ה-ID האוטומטי שנוצר
	        try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
	            if (generatedKeys.next()) {
	                return generatedKeys.getInt(1);
	            }
	        }
	    } catch (SQLException e) {
	        System.err.println("DB Error: " + e.getMessage());
	    }
	    return -1;
	}
}