import java.sql.*;

public class Exercise03_ExecuteUpdate {
    public static void main(String[] a) {
        try (Connection c = DBConnection.getConnection()) {
            try (PreparedStatement p = c
                    .prepareStatement("INSERT INTO students(name,email,age,course,marks) VALUES(?,?,?,?,?)")) {
                p.setString(1, "Neha");
                p.setString(2, "neha.practice@mail.com");
                p.setInt(3, 20);
                p.setString(4, "Java");
                p.setDouble(5, 82.5);
                System.out.println("Inserted: " + p.executeUpdate());
            }
            try (PreparedStatement p = c.prepareStatement("UPDATE students SET marks=? WHERE email=?")) {
                p.setDouble(1, 91);
                p.setString(2, "neha.practice@mail.com");
                System.out.println("Updated: " + p.executeUpdate());
            }
            try (PreparedStatement p = c.prepareStatement("DELETE FROM students WHERE email=?")) {
                p.setString(1, "neha.practice@mail.com");
                System.out.println("Deleted: " + p.executeUpdate());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
