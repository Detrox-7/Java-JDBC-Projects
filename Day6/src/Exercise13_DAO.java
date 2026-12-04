import java.sql.*;

public class Exercise13_DAO {
    public static void main(String[] a) {
        try (Connection c = DBConnection.getConnection()) {
            StudentDAO dao = new StudentDAO(c);
            dao.addStudent(new Student("David", "david.dao@mail.com", 23, "Java", 92.5));
            System.out.println("Added through DAO.");
            for (Student s : dao.getAllStudents())
                System.out.println(s.getId() + " | " + s.getName() + " | " + s.getEmail() + " | " + s.getCourse()
                        + " | " + s.getMarks());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
