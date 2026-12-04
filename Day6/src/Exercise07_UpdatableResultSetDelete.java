import java.sql.*;

public class Exercise07_UpdatableResultSetDelete {
    public static void main(String[] a) {
        try (Connection c = DBConnection.getConnection();
                Statement s = c.createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_UPDATABLE);
                ResultSet r = s.executeQuery("SELECT id,name FROM students")) {
            if (r.absolute(1)) {
                System.out.println("Deleting " + r.getString("name"));
                r.deleteRow();
            } else
                System.out.println("No rows.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
