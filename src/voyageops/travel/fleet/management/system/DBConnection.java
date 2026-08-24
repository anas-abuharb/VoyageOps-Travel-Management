package voyageops.travel.fleet.management.system;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DBConnection {

    // database configuration
    private static final String URL = "jdbc:mysql://localhost:3306/voyage_ops_db";
    private static final String USER = "root";
    private static final String PASS = "";

    // establishes a database connection with driver registration
    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL Driver not found in classpath: " + e.getMessage());
        }
        return DriverManager.getConnection(URL, USER, PASS);
    }

    // validates user login credentials
    public static boolean validateLogin(String username, String password) {
        String query = "SELECT id FROM users WHERE username = ? AND password = ?";
        try (Connection conn = getConnection(); 
             PreparedStatement pst = conn.prepareStatement(query)) {
            
            pst.setString(1, username);
            pst.setString(2, password);
            
            try (ResultSet rs = pst.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.err.println("Database authentication error: " + e.getMessage());
            return false;
        }
    }

    // persists booking information
    public static boolean saveBooking(String content) {
        String query = "INSERT INTO bookings (content) VALUES (?)";
        try (Connection conn = getConnection(); 
             PreparedStatement pst = conn.prepareStatement(query)) {
            
            pst.setString(1, content);
            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Database insert error: " + e.getMessage());
            return false;
        }
    }
}
