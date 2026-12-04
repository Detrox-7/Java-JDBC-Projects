import java.sql.*;
import java.util.*;

public class StudentDAO {
    private final Connection conn;

    public StudentDAO(Connection c) {
        conn = c;
    }

    public void addStudent(Student s) throws SQLException {
        String q = "INSERT INTO students(name,email,age,course,marks) VALUES(?,?,?,?,?)";
        try (PreparedStatement p = conn.prepareStatement(q)) {
            p.setString(1, s.getName());
            p.setString(2, s.getEmail());
            p.setInt(3, s.getAge());
            p.setString(4, s.getCourse());
            p.setDouble(5, s.getMarks());
            p.executeUpdate();
        }
    }

    public List<Student> getAllStudents() throws SQLException {
        List<Student> list = new ArrayList<>();
        try (PreparedStatement p = conn.prepareStatement("SELECT * FROM students"); ResultSet r = p.executeQuery()) {
            while (r.next()) {
                Student s = new Student(r.getString("name"), r.getString("email"), r.getInt("age"),
                        r.getString("course"), r.getDouble("marks"));
                s.setId(r.getInt("id"));
                list.add(s);
            }
        }
        return list;
    }
}
