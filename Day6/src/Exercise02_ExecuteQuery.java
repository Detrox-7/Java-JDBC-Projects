import java.sql.*;

public class Exercise02_ExecuteQuery {
    public static void main(String[] a) {
        try (Connection c = DBConnection.getConnection();
                PreparedStatement p = c.prepareStatement("SELECT id,name,email,age FROM students");
                ResultSet r = p.executeQuery()) {
            while (r.next())
                System.out.println(r.getInt("id") + " | " + r.getString("name") + " | " + r.getString("email") + " | "
                        + r.getInt("age"));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
