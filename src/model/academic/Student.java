package model.academic;
import interfaces.Reportable;
import model.base.User;
import java.util.ArrayList;

public class Student extends User implements Reportable {
    private String program;
    private int semester;
    private double GPA;
    private static int totalStudents = 0;
    private ArrayList<Course> enrolledCourses = new ArrayList<>();

    public Student(String userId, String name, String email, String password,
            String program, int semester) {
        super(userId, name, email, password, "STUDENT");
        this.program = program;
        this.semester = semester;
        this.GPA = 0.0;
        totalStudents++;
    }

    // ===== BUG FIX: added missing getters =====
    public String getProgram() {
        return program;
    }

    public int getSemester() {
        return semester;
    }
    // ==========================================

    public void enrollCourse(Course course) {
        if (!enrolledCourses.contains(course)) {
            enrolledCourses.add(course);
            course.addStudent(this);
        }
    }

    public void dropCourse(Course course) {
        enrolledCourses.remove(course);
        course.removeStudent(this);
    }

    public ArrayList<Course> getEnrolledCourses() {
        return enrolledCourses;
    }

    public void clearEnrolledCourses() {
        enrolledCourses.clear();
    }

    public double getGPA() {
        return GPA;
    }

    public void setGPA(double GPA) {
        this.GPA = GPA;
    }

    public static int getTotalStudents() {
        return totalStudents;
    }

    public static void decreaseStudentCount() {
        if (totalStudents > 0) {
            totalStudents--;
        }
    }

    public String toString() {
        return super.toString() +
                " | Program: " + program +
                " | Semester: " + semester +
                " | GPA: " + GPA;
    }

    public void generateReport() {
        System.out.println("Student: " + name + " | ID: " + userId);
    }
}
