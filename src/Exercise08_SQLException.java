import java.sql.*;

public class Exercise08_SQLException {
    public static void main(String[] a) {
        try (Connection c = DBConnection.getConnection(); Statement s = c.createStatement()) {
            s.executeQuery("SELECT * FROM table_that_does_not_exist");
        } catch (SQLException e) {
            System.out.println("Error Code: " + e.getErrorCode());
            System.out.println("SQL State: " + e.getSQLState());
            System.out.println("Message: " + e.getMessage());
        }
    }
}
