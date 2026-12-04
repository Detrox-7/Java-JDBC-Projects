import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Centralized JDBC connection utility.
 */
public final class DBConnection {

    private static final String URL =
            "jdbc:mysql://localhost:3306/bankdb?useSSL=false&serverTimezone=Asia/Kolkata";
    private static final String USER = "root";

    // Replace this value with your MySQL password.
    private static final String PASSWORD = "your_password";

    private DBConnection() {
        // Utility class; do not instantiate.
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
