package model.academic;
import java.io.Serializable;
import java.util.ArrayList;

import interfaces.Reportable;

public class Department implements Reportable, Serializable{
    private String departmentID;
    private String departmentName;
    private String headOfDepartment;

    private ArrayList<Course> courses = new ArrayList<>();
    private ArrayList<Teacher> teachers = new ArrayList<>();

    public Department(String departmentID, String departmentName, String head) {
        this.departmentID = departmentID;
        this.departmentName = departmentName;
        this.headOfDepartment = head;
    }

    public void addCourse(Course c) {
        courses.add(c);
    }

    public void addTeacher(Teacher t) {
        teachers.add(t);
    }

    // public double calculateDepartmentStrength() {
    //     return courses.size() * 10 + teachers.size() * 5;
    // }

    public void generateReport() {
        System.out.println(departmentName +
                " | Courses: " + courses.size() +
                " | Teachers: " + teachers.size());
    }

    public String toString() {
        return departmentID + " | " + departmentName +
                " | Head: " + headOfDepartment;
    }
}
