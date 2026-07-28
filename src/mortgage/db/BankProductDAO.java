package mortgage.db;

import mortgage.model.MortgageRoute;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BankProductDAO {
    public List<MortgageRoute> getAvailableProducts() {
        List<MortgageRoute> products = new ArrayList<>();
        // השאילתה מתאימה לטבלה המאוחדת
        String query = "SELECT track_name, base_interest, max_years FROM loan_products WHERE is_available = 1";

        try (Connection conn = DBConnector.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query);
             ResultSet rs = pstmt.executeQuery()) {

        	while (rs.next()) {
        	    // הדפסת דיבאג קריטית - אם לא תראה את זה בקונסול, הנתונים לא נטענו
        	    System.out.println("DEBUG: Found route in DB: " + rs.getString("track_name"));
        	    
        	    // וודא שזה תואם לקונסטרקטור שהוספנו (שם, ריבית, שנים)
        	    products.add(new MortgageRoute(
        	        rs.getString("track_name"),
        	        rs.getDouble("base_interest"),
        	        rs.getInt("max_years")
        	    ));
        	}
        	// שורה זו תגיד לנו אם הבעיה נפתרה
        	System.out.println(">>> Database Check: Found " + products.size() + " routes in mortgage_app.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return products;
    }
}