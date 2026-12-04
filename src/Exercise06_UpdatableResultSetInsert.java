import java.sql.*;

public class Exercise06_UpdatableResultSetInsert {
    public static void main(String[] a) {
        try (Connection c = DBConnection.getConnection();
                Statement s = c.createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_UPDATABLE);
                ResultSet r = s.executeQuery("SELECT id,name,email,age,course,marks FROM students")) {
            r.moveToInsertRow();
            r.updateString("name", "Karan");
            r.updateString("email", "karan.insert@mail.com");
            r.updateInt("age", 21);
            r.updateString("course", "JDBC");
            r.updateDouble("marks", 88);
            r.insertRow();
            r.moveToCurrentRow();
            System.out.println("Student inserted.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
