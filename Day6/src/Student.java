public class Student {
    private int id, age;
    private String name, email, course;
    private double marks;

    public Student(String n, String e, int a, String c, double m) {
        name = n;
        email = e;
        age = a;
        course = c;
        marks = m;
    }

    public int getId() {
        return id;
    }

    public void setId(int v) {
        id = v;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public int getAge() {
        return age;
    }

    public String getCourse() {
        return course;
    }

    public double getMarks() {
        return marks;
    }
}
