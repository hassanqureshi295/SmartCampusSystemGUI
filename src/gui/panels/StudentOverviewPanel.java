package gui.panels;

import main.CampusSystem;
import model.academic.Course;
import model.academic.Student;
import model.base.Facility;
import model.facility.Hostel;

import javax.swing.*;
import java.awt.*;

public class StudentOverviewPanel extends JPanel {

    private final CampusSystem system;
    private final Student student;

    private JLabel gpaLbl, coursesLbl, hostelLbl, programLbl;

    public StudentOverviewPanel(CampusSystem system, Student student) {
        this.system = system;
        this.student = student;
        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel title = new JLabel("Student Dashboard Overview");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
        add(title, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(2, 2, 16, 16));
        programLbl = metric("Program Info");
        gpaLbl = metric("GPA");
        coursesLbl = metric("Enrolled Courses");
        hostelLbl = metric("Hostel Status");

        grid.add(wrapCard("Program & Semester", programLbl));
        grid.add(wrapCard("Current GPA", gpaLbl));
        grid.add(wrapCard("Enrolled Courses", coursesLbl));
        grid.add(wrapCard("Hostel Accommodations", hostelLbl));

        add(grid, BorderLayout.CENTER);

        JButton refresh = new JButton("Refresh Overview");
        refresh.addActionListener(e -> refreshAll());
        JPanel south = new JPanel(new FlowLayout(FlowLayout.LEFT));
        south.add(refresh);
        add(south, BorderLayout.SOUTH);

        refreshAll();
    }

    private JLabel metric(String title) {
        JLabel v = new JLabel("—");
        v.setFont(v.getFont().deriveFont(Font.BOLD, 18f));
        v.setForeground(new Color(0, 80, 140));
        return v;
    }

    private JPanel wrapCard(String heading, JLabel value) {
        JPanel p = new JPanel(new BorderLayout(4, 4));
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 210, 230)),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)));
        p.setBackground(new Color(248, 250, 252));
        JLabel h = new JLabel(heading);
        h.setForeground(Color.DARK_GRAY);
        p.add(h, BorderLayout.NORTH);
        p.add(value, BorderLayout.CENTER);
        return p;
    }

    public void refreshAll() {
        programLbl.setText(student.getProgram() + " (Semester " + student.getSemester() + ")");
        gpaLbl.setText(String.format("%.2f", student.getGPA()));

        StringBuilder courses = new StringBuilder("<html>");
        if (student.getEnrolledCourses().isEmpty()) {
            courses.append("No courses enrolled.");
        } else {
            for (Course c : student.getEnrolledCourses()) {
                courses.append("• ").append(c.getCourseName()).append("<br>");
            }
        }
        courses.append("</html>");
        coursesLbl.setText(courses.toString());

        Hostel h = firstHostel();
        if (h != null) {
            if (h.hasResident(student)) {
                hostelLbl.setText("Allocated in " + h.getName());
            } else {
                hostelLbl.setText("Not allocated a room.");
            }
        } else {
            hostelLbl.setText("No hostel registered on campus.");
        }
    }

    private Hostel firstHostel() {
        for (Facility f : system.getFacilityRepo().getAll())
            if (f instanceof Hostel) return (Hostel) f;
        return null;
    }
}
