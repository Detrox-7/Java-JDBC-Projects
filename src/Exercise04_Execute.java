import java.sql.*;

public class Exercise04_Execute {
    public static void main(String[] a) {
        try (Connection c = DBConnection.getConnection(); Statement s = c.createStatement()) {
            boolean result = s.execute("SELECT id,name FROM students");
            if (result)
                try (ResultSet r = s.getResultSet()) {
                    while (r.next())
                        System.out.println(r.getInt(1) + " - " + r.getString(2));
                }
            else
                System.out.println("Update count: " + s.getUpdateCount());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
