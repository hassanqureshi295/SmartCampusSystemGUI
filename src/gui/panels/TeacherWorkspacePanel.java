package gui.panels;

import main.CampusSystem;
import model.academic.Assignment;
import model.academic.Course;
import model.academic.Student;
import model.academic.Teacher;
import model.base.User;
import service.Permission;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

/**
 * Teacher workspace: assignments, marks, attendance, notifications, conflict hints.
 */
public class TeacherWorkspacePanel extends JPanel {

    private final CampusSystem system;
    private final User user;

    private JComboBox<String> courseCombo;
    private JTextField asgId, asgTitle, asgDeadline;
    private JTextField marksStudentId;
    private JTextField marksValue;
    private JTextArea enrolledArea, conflictArea;
    private JTable attendanceTable;
    private DefaultTableModel attendanceModel;
    private JTextField notifyText;

    public TeacherWorkspacePanel(CampusSystem system, User user) {
        this.system = system;
        this.user = user;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(new JLabel("Teaching Workspace — " + user.getName()), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Assignments & Marks", buildAssignments());
        tabs.addTab("Students & Attendance", buildAttendance());
        tabs.addTab("Notifications", buildNotify());
        tabs.addTab("Schedule Conflicts", buildConflicts());

        add(tabs, BorderLayout.CENTER);
        refreshCourses();
    }

    private Teacher me() {
        if (user instanceof Teacher) return (Teacher) user;
        return null;
    }

    private JPanel buildAssignments() {
        JPanel p = new JPanel(new BorderLayout(6, 6));
        courseCombo = new JComboBox<>();
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Course:"));
        top.add(courseCombo);
        JButton refresh = new JButton("Refresh");
        refresh.addActionListener(e -> refreshCourses());
        top.add(refresh);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Upload Assignment"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(3, 5, 3, 5);
        g.fill = GridBagConstraints.HORIZONTAL;
        asgId = new JTextField(8);
        asgTitle = new JTextField(16);
        asgDeadline = new JTextField(10);
        int y = 0;
        g.anchor = GridBagConstraints.WEST;
        g.gridx = 0; g.gridy = y; form.add(new JLabel("Assignment ID:"), g);
        g.gridx = 1; form.add(asgId, g);
        g.gridx = 0; g.gridy = ++y; form.add(new JLabel("Title:"), g);
        g.gridx = 1; form.add(asgTitle, g);
        g.gridx = 0; g.gridy = ++y; form.add(new JLabel("Deadline:"), g);
        g.gridx = 1; form.add(asgDeadline, g);
        JButton upload = new JButton("Add Assignment to Course");
        upload.addActionListener(e -> uploadAssignment());
        g.gridx = 0; g.gridy = ++y; g.gridwidth = 2;
        form.add(upload, g);

        JPanel marks = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        marks.setBorder(BorderFactory.createTitledBorder("Upload Marks (by student ID)"));
        marksStudentId = new JTextField(8);
        marksValue = new JTextField(5);
        JButton gradeBtn = new JButton("Set Marks on Latest Assignment");
        gradeBtn.addActionListener(e -> uploadMarks());
        marks.add(new JLabel("Student ID:"));
        marks.add(marksStudentId);
        marks.add(new JLabel("Marks:"));
        marks.add(marksValue);
        marks.add(gradeBtn);

        JPanel stack = new JPanel();
        stack.setLayout(new BoxLayout(stack, BoxLayout.Y_AXIS));
        
        top.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.setAlignmentX(Component.LEFT_ALIGNMENT);
        marks.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        stack.add(top);
        stack.add(Box.createVerticalStrut(10));
        stack.add(form);
        stack.add(Box.createVerticalStrut(10));
        stack.add(marks);

        p.add(stack, BorderLayout.NORTH);
        return p;
    }

    private JPanel buildAttendance() {
        JPanel p = new JPanel(new BorderLayout());
        String[] cols = {"Student ID", "Name", "Present"};
        attendanceModel = new DefaultTableModel(cols, 0) {
            public Class<?> getColumnClass(int c) { return c == 2 ? Boolean.class : String.class; }
            public boolean isCellEditable(int r, int c) { return c == 2; }
        };
        attendanceTable = new JTable(attendanceModel);
        enrolledArea = new JTextArea(8, 40);
        enrolledArea.setEditable(false);
        enrolledArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));

        JButton load = new JButton("Load Enrolled Students (selected course)");
        load.addActionListener(e -> loadEnrolled());

        JPanel north = new JPanel(new BorderLayout());
        north.add(load, BorderLayout.NORTH);
        north.add(new JScrollPane(attendanceTable), BorderLayout.CENTER);

        p.add(north, BorderLayout.CENTER);
        p.add(new JScrollPane(enrolledArea), BorderLayout.SOUTH);
        return p;
    }

    private JPanel buildNotify() {
        JPanel p = new JPanel(new BorderLayout());
        notifyText = new JTextField(40);
        JButton send = new JButton("Send Notification to Students (selected course)");
        send.addActionListener(e -> notifyStudents());
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row.add(notifyText);
        row.add(send);
        p.add(row, BorderLayout.NORTH);
        p.add(new JLabel("<html><small>Messages are recorded in the notification log.</small></html>"),
                BorderLayout.CENTER);
        return p;
    }

    private JPanel buildConflicts() {
        JPanel p = new JPanel(new BorderLayout());
        conflictArea = new JTextArea();
        conflictArea.setEditable(false);
        conflictArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JButton run = new JButton("Refresh Conflict Analysis");
        run.addActionListener(e -> refreshConflicts());
        p.add(run, BorderLayout.NORTH);
        p.add(new JScrollPane(conflictArea), BorderLayout.CENTER);
        return p;
    }

    private void refreshCourses() {
        courseCombo.removeAllItems();
        Teacher t = me();
        if (t == null) return;
        for (Course c : t.getAssignedCourses())
            courseCombo.addItem(c.getCourseID() + " — " + c.getCourseName());
    }

    private Course selectedCourse() {
        String s = (String) courseCombo.getSelectedItem();
        if (s == null) return null;
        String id = s.split(" ")[0];
        for (Course c : system.getCourseRepo().getAll())
            if (c.getCourseID().equals(id)) return c;
        return null;
    }

    private void uploadAssignment() {
        if (!system.getAccessManager().requirePermission(this, Permission.TEACHER_WORKSPACE)) return;
        Course c = selectedCourse();
        if (c == null) { warn("Select a course."); return; }
        Teacher t = me();
        if (t == null || !t.getAssignedCourses().contains(c)) {
            accessDenied("Not your assigned course.");
            return;
        }
        String id = asgId.getText().trim();
        if (id.isEmpty()) { warn("Assignment ID required."); return; }
        c.addAssignment(new Assignment(id, asgTitle.getText().trim(), "", asgDeadline.getText().trim(), 100));
        info("Assignment added.");
    }

    private void uploadMarks() {
        if (!system.getAccessManager().requirePermission(this, Permission.TEACHER_WORKSPACE)) return;
        Course c = selectedCourse();
        if (c == null) { warn("Select a course."); return; }
        Teacher t = me();
        if (t == null || !t.getAssignedCourses().contains(c)) {
            accessDenied("Not your assigned course.");
            return;
        }
        ArrayList<Assignment> list = c.getAssignments();
        if (list.isEmpty()) { warn("No assignments on this course."); return; }
        Assignment a = list.get(list.size() - 1);
        String sid = marksStudentId.getText().trim();
        try {
            int m = Integer.parseInt(marksValue.getText().trim());
            Student st = findStudent(sid);
            if (st == null || !c.getStudents().contains(st)) { warn("Student not in this course."); return; }
            a.gradeAssignment(m);
            system.getNotificationManager().systemAlert("Graded " + st.getName() + " on " + c.getCourseName()
                    + ": " + a.getTitle() + " = " + m + "/" + a.getTotalMarks());
            info("Marks recorded (demo: single shared assignment object).");
        } catch (Exception ex) {
            warn(ex.getMessage() != null ? ex.getMessage() : "Invalid marks.");
        }
    }

    private void loadEnrolled() {
        if (!system.getAccessManager().requirePermission(this, Permission.TEACHER_WORKSPACE)) return;
        Course c = selectedCourse();
        attendanceModel.setRowCount(0);
        enrolledArea.setText("");
        if (c == null) { warn("Select a course."); return; }
        Teacher t = me();
        if (t == null || !t.getAssignedCourses().contains(c)) {
            accessDenied("Not your assigned course.");
            return;
        }
        StringBuilder sb = new StringBuilder();
        if (c.getStudents().isEmpty()) {
            sb.append("No students are currently enrolled in this course.\n");
        } else {
            for (Student s : c.getStudents()) {
                attendanceModel.addRow(new Object[]{ s.getUserId(), s.getName(), Boolean.TRUE });
                sb.append(s).append("\n");
            }
        }
        enrolledArea.setText(sb.toString());
    }

    private void notifyStudents() {
        if (!system.getAccessManager().requirePermission(this, Permission.TEACHER_NOTIFY_STUDENTS)) return;
        Course c = selectedCourse();
        if (c == null) { warn("Select a course."); return; }
        Teacher t = me();
        if (t == null || !t.getAssignedCourses().contains(c)) {
            accessDenied("Not your assigned course.");
            return;
        }
        String msg = notifyText.getText().trim();
        if (msg.isEmpty()) { warn("Enter a message."); return; }
        for (Student s : c.getStudents()) {
            system.getNotificationManager().systemAlert("To " + s.getName() + " (" + s.getUserId() + "): " + msg);
        }
        system.getNotificationManager().sendNotification(t, "Your message was dispatched to class " + c.getCourseID());
        info("Notifications queued for " + c.getStudents().size() + " students.");
    }

    private void refreshConflicts() {
        if (!system.getAccessManager().requirePermission(this, Permission.TEACHER_VIEW_CONFLICTS)) return;
        if (system.getScheduler() == null) {
            conflictArea.setText("Scheduler not initialized.");
            return;
        }
        StringBuilder sb = new StringBuilder();
        for (String line : system.getScheduler().analyzeConflicts())
            sb.append(line).append("\n");
        if (sb.length() == 0) sb.append("No structural conflicts detected.\n");
        Teacher t = me();
        if (t != null) {
            sb.append("\nYour assigned courses:\n");
            for (Course c : t.getAssignedCourses())
                sb.append("  ").append(c.getCourseID()).append(" | ").append(c.getTimeSlot())
                        .append(" | ").append(c.getSchedule()).append("\n");
        }
        conflictArea.setText(sb.toString());
    }

    private Student findStudent(String id) {
        for (Student s : system.getStudentRepo().getAll())
            if (s.getUserId().equalsIgnoreCase(id)) return s;
        return null;
    }

    private void accessDenied(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Access Denied", JOptionPane.ERROR_MESSAGE);
    }

    private void warn(String m) {
        JOptionPane.showMessageDialog(this, m, "Warning", JOptionPane.WARNING_MESSAGE);
    }

    private void info(String m) {
        JOptionPane.showMessageDialog(this, m, "Info", JOptionPane.INFORMATION_MESSAGE);
    }
}
