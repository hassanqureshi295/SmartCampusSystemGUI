package model.academic;
import interfaces.*;
import java.io.Serializable;
import java.util.ArrayList;

public class Course implements Reportable, Schedulable, Serializable {

    private String courseID;
    private String courseName;
    private String schedule;
    /** Time slot label used for simple clash detection (e.g. Mon 08-10). */
    private String timeSlot = "TBD";
    private static int totalCourses = 0;

    private Teacher instructor;
    private Classroom assignedClassroom;

    private ArrayList<Student> students    = new ArrayList<>();
    private ArrayList<Assignment> assignments = new ArrayList<>();

    public Course(String courseID, String courseName) {
        this.courseID   = courseID;
        this.courseName = courseName;
        this.schedule   = "Not Assigned";
        totalCourses++;
    }

    public String getCourseID()   { return courseID;   }
    public String getCourseName() { return courseName; }
    public String getSchedule()   { return schedule;   }

    public String getTimeSlot() { return timeSlot; }

    public void setTimeSlot(String timeSlot) {
        this.timeSlot = timeSlot == null ? "TBD" : timeSlot;
    }

    public Teacher getInstructor() {
        return instructor;
    }

    public ArrayList<Assignment> getAssignments() {
        return new ArrayList<>(assignments);
    }

    // BUG FIX: added missing getter used by CoursePanel and ReportPanel
    public int getStudentCount()  { return students.size(); }

    public void setInstructor(Teacher teacher) { this.instructor = teacher; }

    public void addStudent(Student s) {
        if (!students.contains(s)) students.add(s);
    }

    public void removeStudent(Student s) {
        students.remove(s);
    }

    public ArrayList<Student> getStudents() {
        return new ArrayList<>(students);
    }

    public void clearStudents() {
        students.clear();
    }

    public void addAssignment(Assignment a) { assignments.add(a); }

    public void setSchedule(String schedule) { this.schedule = schedule; }

    public Classroom getAssignedClassroom() { return assignedClassroom; }

    public static int getTotalCourses() { return totalCourses; }

    public static void decreaseCourseCount() {
        if (totalCourses > 0) totalCourses--;
    }

    public void assignClassroom(Classroom classroom) { this.assignedClassroom = classroom; }

    public void generateSchedule() {
        System.out.println(courseID + " | " + courseName + " | " + schedule);
    }

    public String toString() {
        return courseID + " | " + courseName +
                " | Students: " + students.size() +
                " | Total Courses: " + totalCourses;
    }

    public void generateReport() {
        System.out.println("Course: " + courseName + " | ID: " + courseID);
    }
}
