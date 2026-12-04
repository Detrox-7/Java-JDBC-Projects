import java.sql.*;

public class Exercise05_UpdatableResultSetUpdate {
    public static void main(String[] a) {
        try (Connection c = DBConnection.getConnection();
                Statement s = c.createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_UPDATABLE);
                ResultSet r = s.executeQuery("SELECT id,name,marks FROM students")) {
            while (r.next())
                if (r.getInt("id") == 1) {
                    r.updateDouble("marks", 95.5);
                    r.updateRow();
                    System.out.println("Marks updated.");
                    return;
                }
            System.out.println("Student id 1 not found.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
