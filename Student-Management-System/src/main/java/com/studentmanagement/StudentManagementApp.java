package com.studentmanagement;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.Scanner;

/**
 * Menu-driven Student Management System using JDBC and MySQL.
 */
public class StudentManagementApp {
    private static final Scanner SCANNER = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("======================================");
        System.out.println("       STUDENT MANAGEMENT SYSTEM");
        System.out.println("======================================");

        try (Connection ignored = DBConnection.getConnection()) {
            System.out.println("Database connection successful.");
        } catch (SQLException e) {
            System.err.println("Database connection failed: " + e.getMessage());
            System.err.println("Check MySQL, schema, username, password, and Connector/J.");
            return;
        }

        boolean running = true;
        while (running) {
            showMenu();
            int choice = readInt("Enter your choice: ");

            try {
                switch (choice) {
                    case 1 -> addStudent();
                    case 2 -> viewAllStudents();
                    case 3 -> searchStudent();
                    case 4 -> updateStudent();
                    case 5 -> deleteStudent();
                    case 6 -> displayTableMetadata();
                    case 7 -> {
                        running = false;
                        System.out.println("Thank you for using Student Management System.");
                    }
                    default -> System.out.println("Invalid choice. Please select 1 to 7.");
                }
            } catch (SQLException e) {
                System.err.println("Database operation failed: " + e.getMessage());
            }
            System.out.println();
        }
    }

    private static void showMenu() {
        System.out.println("""

                ------------ MAIN MENU ------------
                1. Add New Student
                2. View All Students
                3. Search Student by ID or Name
                4. Update Student Details
                5. Delete Student
                6. Display Table Metadata
                7. Exit
                -----------------------------------
                """);
    }

    private static void addStudent() throws SQLException {
        System.out.println("\n--- Add New Student ---");
        String name = readNonBlank("Enter student name: ");
        String email = readEmail("Enter email: ");
        int age = readPositiveInt("Enter age: ");
        String course = readNonBlank("Enter course: ");
        double marks = readMarks("Enter marks (0-100): ");

        String sql = """
                INSERT INTO students (name, email, age, course, marks)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name);
            statement.setString(2, email);
            statement.setInt(3, age);
            statement.setString(4, course);
            statement.setDouble(5, marks);

            int rows = statement.executeUpdate();
            System.out.println(rows == 1 ? "Student added successfully." : "Student was not added.");
        }
    }

    private static void viewAllStudents() throws SQLException {
        System.out.println("\n--- All Students ---");
        String sql = "SELECT id, name, email, age, course, marks FROM students ORDER BY id";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            printStudents(resultSet);
        }
    }

    private static void searchStudent() throws SQLException {
        System.out.println("\n1. Search by ID");
        System.out.println("2. Search by name");
        int choice = readInt("Choose search type: ");

        String sql;
        try (Connection connection = DBConnection.getConnection()) {
            if (choice == 1) {
                sql = "SELECT id, name, email, age, course, marks FROM students WHERE id = ?";
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    statement.setInt(1, readPositiveInt("Enter student ID: "));
                    try (ResultSet resultSet = statement.executeQuery()) {
                        printStudents(resultSet);
                    }
                }
            } else if (choice == 2) {
                sql = """
                        SELECT id, name, email, age, course, marks
                        FROM students
                        WHERE name LIKE ?
                        ORDER BY name
                        """;
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    statement.setString(1, "%" + readNonBlank("Enter full or partial name: ") + "%");
                    try (ResultSet resultSet = statement.executeQuery()) {
                        printStudents(resultSet);
                    }
                }
            } else {
                System.out.println("Invalid search option.");
            }
        }
    }

    private static void updateStudent() throws SQLException {
        System.out.println("\n--- Update Student ---");
        int id = readPositiveInt("Enter student ID to update: ");

        String findSql = "SELECT id, name, email, age, course, marks FROM students WHERE id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement findStatement = connection.prepareStatement(findSql)) {
            findStatement.setInt(1, id);

            try (ResultSet resultSet = findStatement.executeQuery()) {
                if (!resultSet.next()) {
                    System.out.println("No student found with ID " + id + ".");
                    return;
                }
                System.out.printf("Current record: %s | %s | %d | %s | %.2f%n",
                        resultSet.getString("name"),
                        resultSet.getString("email"),
                        resultSet.getInt("age"),
                        resultSet.getString("course"),
                        resultSet.getDouble("marks"));
            }

            System.out.println("Enter the new details.");
            String name = readNonBlank("New name: ");
            String email = readEmail("New email: ");
            int age = readPositiveInt("New age: ");
            String course = readNonBlank("New course: ");
            double marks = readMarks("New marks (0-100): ");

            String updateSql = """
                    UPDATE students
                    SET name = ?, email = ?, age = ?, course = ?, marks = ?
                    WHERE id = ?
                    """;
            try (PreparedStatement updateStatement = connection.prepareStatement(updateSql)) {
                updateStatement.setString(1, name);
                updateStatement.setString(2, email);
                updateStatement.setInt(3, age);
                updateStatement.setString(4, course);
                updateStatement.setDouble(5, marks);
                updateStatement.setInt(6, id);

                int rows = updateStatement.executeUpdate();
                System.out.println(rows == 1
                        ? "Student details updated successfully."
                        : "No student record was updated.");
            }
        }
    }

    private static void deleteStudent() throws SQLException {
        System.out.println("\n--- Delete Student ---");
        int id = readPositiveInt("Enter student ID to delete: ");
        String sql = "DELETE FROM students WHERE id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            int rows = statement.executeUpdate();
            System.out.println(rows == 1
                    ? "Student deleted successfully."
                    : "No student found with ID " + id + ".");
        }
    }

    private static void displayTableMetadata() throws SQLException {
        System.out.println("\n--- Student Table Metadata ---");
        String sql = "SELECT * FROM students";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            ResultSetMetaData metadata = resultSet.getMetaData();

            System.out.println("Total columns: " + metadata.getColumnCount());
            System.out.printf("%-5s %-22s %-22s%n", "No.", "Column Name", "SQL Data Type");
            System.out.println("-".repeat(52));

            for (int i = 1; i <= metadata.getColumnCount(); i++) {
                System.out.printf("%-5d %-22s %-22s%n",
                        i, metadata.getColumnName(i), metadata.getColumnTypeName(i));
            }
        }
    }

    private static void printStudents(ResultSet resultSet) throws SQLException {
        boolean found = false;
        System.out.printf("%-5s %-20s %-28s %-5s %-18s %-8s%n",
                "ID", "NAME", "EMAIL", "AGE", "COURSE", "MARKS");
        System.out.println("-".repeat(92));

        while (resultSet.next()) {
            found = true;
            System.out.printf("%-5d %-20s %-28s %-5d %-18s %-8.2f%n",
                    resultSet.getInt("id"),
                    resultSet.getString("name"),
                    resultSet.getString("email"),
                    resultSet.getInt("age"),
                    resultSet.getString("course"),
                    resultSet.getDouble("marks"));
        }

        if (!found) {
            System.out.println("No student records found.");
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = SCANNER.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    private static int readPositiveInt(String prompt) {
        while (true) {
            int value = readInt(prompt);
            if (value > 0) {
                return value;
            }
            System.out.println("Value must be greater than zero.");
        }
    }

    private static double readMarks(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                double marks = Double.parseDouble(SCANNER.nextLine().trim());
                if (Double.isFinite(marks) && marks >= 0 && marks <= 100) {
                    return marks;
                }
            } catch (NumberFormatException ignored) {
                // Show the same validation message below.
            }
            System.out.println("Enter a number from 0 to 100.");
        }
    }

    private static String readNonBlank(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = SCANNER.nextLine().trim();
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println("This field cannot be empty.");
        }
    }

    private static String readEmail(String prompt) {
        while (true) {
            String email = readNonBlank(prompt);
            if (email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
                return email;
            }
            System.out.println("Please enter a valid email address.");
        }
    }
}
