package model.academic;
import model.base.User;
import interfaces.Notifiable;

import java.util.*;

public class Teacher extends User implements Notifiable {
    private String department;
    private double salary;

    private ArrayList<Course> assignedCourses = new ArrayList<>();

    public double getSalary() {
        return salary;
    }

    public Teacher(String userId, String name, String email, String password,
        String department, double salary){
            super(userId, name, email, password, "TEACHER");
            this.department = department;
            this.salary = salary;
        }

        public void assignCourse(Course course){
            if(!assignedCourses.contains(course)){
                assignedCourses.add(course);
                course.setInstructor(this);
            }
        }

        public ArrayList<Course> getAssignedCourses() {
            return assignedCourses;
        }

        public void clearAssignedCourses() {
            assignedCourses.clear();
        }

        public String getDepartment() {
            return department;
        }
    
        public String toString() {
            return super.toString() +
                    " | Department: " + department +
                    " | Salary: " + salary;
        }

    @Override
    public void sendNotification(String message) {
        System.out.println("TEACHER NOTIFICATION [" + getName() + "]: " + message);
    }
}
