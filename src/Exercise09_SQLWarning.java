import java.sql.*;

public class Exercise09_SQLWarning {
    public static void main(String[] a) {
        try (Connection c = DBConnection.getConnection(); Statement s = c.createStatement()) {
            s.execute("SELECT 1");
            SQLWarning w = s.getWarnings();
            if (w == null)
                System.out.println("No SQLWarning was reported.");
            while (w != null) {
                System.out.println("Warning: " + w.getMessage());
                w = w.getNextWarning();
            }
            s.clearWarnings();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
