import java.sql.*;

public class Exercise12_BatchProcessing {
    public static void main(String[] a) {
        String q = "INSERT INTO students(name,email,age,course,marks) VALUES(?,?,?,?,?)";
        try (Connection c = DBConnection.getConnection(); PreparedStatement p = c.prepareStatement(q)) {
            c.setAutoCommit(false);
            try {
                add(p, "Alice", "alice.batch@mail.com", 20, "Java", 90);
                add(p, "Bob", "bob.batch@mail.com", 22, "JDBC", 85);
                add(p, "Charlie", "charlie.batch@mail.com", 21, "SQL", 88);
                int[] n = p.executeBatch();
                c.commit();
                System.out.println("Batch entries: " + n.length);
            } catch (Exception e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(true);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static void add(PreparedStatement p, String n, String email, int age, String course, double marks)
            throws SQLException {
        p.setString(1, n);
        p.setString(2, email);
        p.setInt(3, age);
        p.setString(4, course);
        p.setDouble(5, marks);
        p.addBatch();
    }
}
