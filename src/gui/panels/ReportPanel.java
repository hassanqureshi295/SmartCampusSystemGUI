package gui.panels;

import javax.swing.*;
import main.CampusSystem;
import model.academic.Student;
import model.academic.Course;
import model.academic.Teacher;
import model.base.Facility;
import model.base.User;
import service.Permission;

import java.awt.*;

/**
 * Reports and statistics — content and actions are enforced via {@link Permission}.
 */
public class ReportPanel extends JPanel {

    private final CampusSystem system;
    private final User currentUser;

    private JLabel stat1Label, stat2Label, stat3Label;
    private JTextArea reportArea, notifArea;
    private JButton generateButton, refreshButton, emergencyButton;

    public ReportPanel(CampusSystem system, User currentUser) {
        this.system      = system;
        this.currentUser = currentUser;
        initComponents();
        buildLayout();
        refreshStats();
    }

    private void initComponents() {
        stat1Label = bigLabel();
        stat2Label = bigLabel();
        stat3Label = bigLabel();

        reportArea = new JTextArea();
        reportArea.setEditable(false);
        reportArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        reportArea.setMargin(new Insets(6,8,6,8));

        notifArea = new JTextArea();
        notifArea.setEditable(false);
        notifArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
        notifArea.setMargin(new Insets(6,8,6,8));

        generateButton = new JButton();
        refreshButton  = new JButton("Refresh Stats");
        emergencyButton = new JButton("Trigger Medical Emergency (Demo)");
        emergencyButton.setBackground(new Color(220,53,69));
        emergencyButton.setForeground(Color.WHITE);

        boolean adminAnalytics = system.getAccessManager().hasPermission(Permission.ADMIN_ANALYTICS_REPORT);
        boolean adminEmerg     = system.getAccessManager().hasPermission(Permission.ADMIN_SECURITY_EMERGENCY);

        if (adminAnalytics) generateButton.setText("Generate Full Report");
        else if (currentUser.isTeacher()) generateButton.setText("Generate Workload Report");
        else generateButton.setText("Generate My Summary");

        emergencyButton.setEnabled(adminEmerg);

        generateButton.addActionListener(e -> { generateReport(); loadNotifLog(); });
        refreshButton.addActionListener(e -> { refreshStats(); loadNotifLog(); });
        emergencyButton.addActionListener(e -> {
            if (!system.getAccessManager().requirePermission(this, Permission.ADMIN_SECURITY_EMERGENCY)) return;
            system.triggerMedicalEmergency("Student collapsed in Block A");
            loadNotifLog();
            JOptionPane.showMessageDialog(this,"Emergency triggered. Notifications sent.","Emergency",JOptionPane.WARNING_MESSAGE);
        });
    }

    private JLabel bigLabel() {
        JLabel l = new JLabel("0");
        l.setFont(l.getFont().deriveFont(Font.BOLD,22f));
        l.setForeground(new Color(0,80,160));
        return l;
    }

    private void buildLayout() {
        setLayout(new BorderLayout(8,8));
        setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        JLabel title = new JLabel(currentUser.isStudent() ? "My Summary" : "Reports & Statistics");
        title.setFont(title.getFont().deriveFont(Font.BOLD,16f));
        add(title, BorderLayout.NORTH);

        String h1 = "Total Students", h2 = "Total Courses", h3 = "Total Facilities";
        if (currentUser.isTeacher()) {
            h1 = "My Courses"; h2 = "Students Taught"; h3 = "Dept.";
        } else if (currentUser.isStudent()) {
            h1 = "My Courses"; h2 = "GPA"; h3 = "Semester";
        }

        JPanel statsPanel = new JPanel(new GridLayout(1,3,10,0));
        statsPanel.add(makeCard(h1, stat1Label,   new Color(230,245,255)));
        statsPanel.add(makeCard(h2, stat2Label,    new Color(230,255,238)));
        statsPanel.add(makeCard(h3, stat3Label, new Color(255,245,220)));

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT,6,4));
        btnPanel.add(generateButton); btnPanel.add(refreshButton);
        if (system.getAccessManager().hasPermission(Permission.ADMIN_SECURITY_EMERGENCY))
            btnPanel.add(emergencyButton);

        JPanel topSection = new JPanel(new BorderLayout(0,8));
        topSection.add(statsPanel, BorderLayout.NORTH);
        topSection.add(btnPanel,   BorderLayout.SOUTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab(currentUser.isStudent() ? "My Report" : "Report Output", new JScrollPane(reportArea));
        tabs.addTab("Notification Log",   new JScrollPane(notifArea));

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, topSection, tabs);
        split.setDividerLocation(130); split.setResizeWeight(0.2);
        add(split, BorderLayout.CENTER);
    }

    private JPanel makeCard(String text, JLabel val, Color bg) {
        JPanel card = new JPanel(new BorderLayout(4,4));
        card.setBackground(bg);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200,210,230),1),
                BorderFactory.createEmptyBorder(10,14,10,14)));
        JLabel lbl = new JLabel(text);
        lbl.setFont(lbl.getFont().deriveFont(Font.PLAIN,13f));
        lbl.setForeground(Color.DARK_GRAY);
        card.add(lbl, BorderLayout.NORTH);
        card.add(val, BorderLayout.CENTER);
        return card;
    }

    private void refreshStats() {
        if (system.getAccessManager().hasPermission(Permission.ADMIN_ANALYTICS_REPORT)) {
            stat1Label.setText(String.valueOf(system.getStudentRepo().size()));
            stat2Label.setText(String.valueOf(system.getCourseRepo().size()));
            stat3Label.setText(String.valueOf(system.getFacilityRepo().size()));
            return;
        }
        if (currentUser instanceof Teacher t) {
            stat1Label.setText(String.valueOf(t.getAssignedCourses().size()));
            int pupils = 0;
            for (Course c : t.getAssignedCourses()) pupils += c.getStudentCount();
            stat2Label.setText(String.valueOf(pupils));
            stat3Label.setText(t.getDepartment());
            return;
        }
        if (currentUser instanceof Student s) {
            stat1Label.setText(String.valueOf(s.getEnrolledCourses().size()));
            stat2Label.setText(String.valueOf(s.getGPA()));
            stat3Label.setText(String.valueOf(s.getSemester()));
        }
    }

    private void generateReport() {
        if (system.getAccessManager().hasPermission(Permission.ADMIN_ANALYTICS_REPORT)) {
            if (!system.getAccessManager().requirePermission(this, Permission.ADMIN_ANALYTICS_REPORT)) return;
            reportArea.setText(buildAdminReport());
        } else if (currentUser instanceof Teacher t) {
            if (!system.getAccessManager().requirePermission(this, Permission.TEACHER_VIEW_ASSIGNED_COURSES)) return;
            reportArea.setText(buildTeacherReport(t));
        } else if (currentUser instanceof Student s) {
            if (!system.getAccessManager().requirePermission(this, Permission.STUDENT_REPORTS_BASIC)) return;
            reportArea.setText(buildStudentReport(s));
        } else {
            reportArea.setText("No report available for this account.");
        }
        refreshStats();
    }

    private String buildAdminReport() {
        StringBuilder sb = new StringBuilder();
        sb.append("=====================================\n");
        sb.append("  SMART CAMPUS — FULL ANALYTICS\n");
        sb.append("  User: ").append(currentUser.getName())
          .append(" [").append(currentUser.getRole()).append("]\n");
        sb.append("=====================================\n\n");

        sb.append("--- STUDENTS (").append(system.getStudentRepo().size()).append(") ---\n");
        for (Student s : system.getStudentRepo().getAll())
            sb.append("  ").append(s.getUserId()).append(" | ").append(s.getName())
              .append(" | ").append(s.getProgram()).append(" | Sem:").append(s.getSemester())
              .append(" | GPA:").append(s.getGPA()).append("\n");

        sb.append("\n--- COURSES ---\n");
        for (Course c : system.getCourseRepo().getAll()) {
            String room = c.getAssignedClassroom() != null ? c.getAssignedClassroom().getName() : "Not Assigned";
            sb.append("  ").append(c.getCourseID()).append(" | ").append(c.getCourseName())
              .append(" | Students:").append(c.getStudentCount())
              .append(" | Room:").append(room).append("\n");
        }

        sb.append("\n--- FACILITIES ---\n");
        for (Facility f : system.getFacilityRepo().getAll())
            sb.append("  ").append(f.getEntityId()).append(" | ").append(f.getName())
              .append(" | ").append(f.getClass().getSimpleName())
              .append(" | OpCost:$").append(String.format("%.2f", f.calculateOperationalCost()))
              .append("\n");

        sb.append("\n--- OPERATIONAL (static counters) ---\n");
        sb.append("  totalStudents: ").append(Student.getTotalStudents()).append("\n");
        sb.append("  totalCourses: ").append(Course.getTotalCourses()).append("\n");
        sb.append("  totalFacilities: ").append(Facility.getTotalFacitlites()).append("\n");
        return sb.toString();
    }

    private String buildTeacherReport(Teacher t) {
        StringBuilder sb = new StringBuilder();
        sb.append("Teacher workload — ").append(t.getName()).append("\n\n");
        for (Course c : t.getAssignedCourses()) {
            sb.append(c.getCourseID()).append(" | ").append(c.getCourseName())
                    .append(" | students: ").append(c.getStudentCount())
                    .append(" | slot: ").append(c.getTimeSlot()).append("\n");
        }
        return sb.toString();
    }

    private String buildStudentReport(Student s) {
        StringBuilder sb = new StringBuilder();
        sb.append("Student summary — ").append(s.getName()).append("\n\n");
        for (Course c : s.getEnrolledCourses()) {
            sb.append(c.getCourseID()).append(" | ").append(c.getCourseName())
                    .append(" | schedule: ").append(c.getSchedule()).append("\n");
        }
        sb.append("\nGPA: ").append(s.getGPA()).append(" | Program: ").append(s.getProgram()).append("\n");
        return sb.toString();
    }

    private void loadNotifLog() {
        StringBuilder sb = new StringBuilder();
        for (String msg : system.getNotificationManager().getNotificationLog())
            sb.append("• ").append(msg).append("\n");
        notifArea.setText(sb.toString());
    }
}
