# Student Management System – JDBC Mini Project

A menu-driven Java console application using JDBC and MySQL. It demonstrates CRUD,
parameterized queries, `ResultSet`, `ResultSetMetaData`, input validation, and
try-with-resources.

## Features

1. Add a new student.
2. View all students in a formatted table.
3. Search by student ID or partial/full name.
4. Update student name, email, age, course, and marks.
5. Delete a student.
6. Display table metadata dynamically.
7. Exit.

## Project structure

```text
Student-Management-System/
├── sql/
│   └── student_management_db.sql
└── src/main/java/com/studentmanagement/
    ├── DBConnection.java
    └── StudentManagementApp.java
```

## Requirements

- JDK 21
- MySQL Community Server
- MySQL Workbench (recommended)
- VS Code with Extension Pack for Java
- MySQL Connector/J

## Step 1 – Create the database

Open MySQL Workbench, connect to your local MySQL server, and run:

`sql/student_management_db.sql`

This creates `student_management_db` and the `students` table, then inserts three
sample students. The mini-project uses its own database, separate from the practice
examples' `studentdb`.

## Step 2 – Configure the connection

`DBConnection.java` reads these environment variables:

- `DB_URL` – optional; default:
  `jdbc:mysql://localhost:3306/student_management_db`
- `DB_USER` – optional; default: `root`
- `DB_PASSWORD` – set this to your MySQL password.

The source contains `YOUR_MYSQL_PASSWORD` only as a placeholder. Replace it with
your local password or set the `DB_PASSWORD` environment variable. Do not commit
a real password to GitHub.

Example PowerShell commands for the current terminal:

```powershell
$env:DB_USER = "root"
$env:DB_PASSWORD = "your_actual_mysql_password"
```

## Step 3 – Add MySQL Connector/J in VS Code

1. Download and extract MySQL Connector/J.
2. Create a `lib` folder in `Student-Management-System`.
3. Copy the Connector/J JAR into `lib`.
4. In VS Code, open the mini-project folder.
5. Add the JAR to Java Projects → Referenced Libraries if VS Code does not detect it.

## Step 4 – Compile and run on Windows

Open the VS Code terminal in the `Student-Management-System` folder. Replace
`mysql-connector-j.jar` with the exact JAR filename you downloaded.

```powershell
javac -cp ".;lib/mysql-connector-j.jar" -d out src\main\java\com\studentmanagement\DBConnection.java src\main\java\com\studentmanagement\StudentManagementApp.java
java -cp "out;lib/mysql-connector-j.jar" com.studentmanagement.StudentManagementApp
```

On Linux/macOS, use `:` instead of `;` in the classpath.

## Sample menu

```text
======================================
       STUDENT MANAGEMENT SYSTEM
======================================
Database connection successful.

------------ MAIN MENU ------------
1. Add New Student
2. View All Students
3. Search Student by ID or Name
4. Update Student Details
5. Delete Student
6. Display Table Metadata
7. Exit
-----------------------------------
Enter your choice:
```

## Important implementation notes

- All user-provided values are passed through `PreparedStatement`.
- Every `Connection`, `PreparedStatement`, and `ResultSet` is closed using
  try-with-resources.
- The student ID is generated automatically by MySQL (`AUTO_INCREMENT`).
- Email uniqueness is enforced by the database.
- Age and marks are validated in Java and constrained in the database.
- Duplicate email errors are reported as SQL errors; use a different email address.
