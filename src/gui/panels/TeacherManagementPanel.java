package gui.panels;

import main.CampusSystem;
import model.academic.Course;
import model.academic.Teacher;
import service.Permission;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * Admin-only: manage teachers and assign courses.
 */
public class TeacherManagementPanel extends JPanel {

    private final CampusSystem system;

    private JTextField idField, nameField, emailField, pwField, deptField, salaryField;
    private JComboBox<String> teacherCombo, courseCombo;
    private JTable table;
    private DefaultTableModel model;

    public TeacherManagementPanel(CampusSystem system) {
        this.system = system;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel title = new JLabel("Teacher Management");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        add(title, BorderLayout.NORTH);

        JPanel top = new JPanel(new GridLayout(1, 2, 8, 0));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Add Teacher"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(3, 5, 3, 5);
        g.fill = GridBagConstraints.HORIZONTAL;
        idField = new JTextField(10);
        nameField = new JTextField(10);
        emailField = new JTextField(10);
        pwField = new JTextField(10);
        deptField = new JTextField(10);
        salaryField = new JTextField(10);
        int y = 0;
        addRow(form, g, y++, "User ID:", idField);
        addRow(form, g, y++, "Name:", nameField);
        addRow(form, g, y++, "Email:", emailField);
        addRow(form, g, y++, "Password:", pwField);
        addRow(form, g, y++, "Department:", deptField);
        addRow(form, g, y++, "Salary:", salaryField);
        JButton addBtn = new JButton("Add Teacher");
        addBtn.addActionListener(e -> addTeacher());
        g.gridx = 0; g.gridy = y; g.gridwidth = 2;
        form.add(addBtn, g);
        top.add(form);

        JPanel assign = new JPanel(new GridBagLayout());
        assign.setBorder(BorderFactory.createTitledBorder("Assign Course to Teacher"));
        GridBagConstraints g2 = new GridBagConstraints();
        g2.insets = new Insets(3, 5, 3, 5);
        g2.fill = GridBagConstraints.HORIZONTAL;
        teacherCombo = new JComboBox<>();
        courseCombo = new JComboBox<>();
        g2.gridx = 0; g2.gridy = 0; assign.add(new JLabel("Teacher:"), g2);
        g2.gridx = 1; assign.add(teacherCombo, g2);
        g2.gridx = 0; g2.gridy = 1; assign.add(new JLabel("Course:"), g2);
        g2.gridx = 1; assign.add(courseCombo, g2);
        JButton assignBtn = new JButton("Assign");
        assignBtn.addActionListener(e -> assignCourse());
        g2.gridx = 0; g2.gridy = 2; g2.gridwidth = 2;
        assign.add(assignBtn, g2);
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> loadData());
        g2.gridy = 3;
        assign.add(refreshBtn, g2);
        top.add(assign);

        String[] cols = {"ID", "Name", "Department", "Salary", "Assigned Courses"};
        model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setRowHeight(22);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, top, new JScrollPane(table));
        split.setDividerLocation(220);
        add(split, BorderLayout.CENTER);

        loadData();
    }

    private void addRow(JPanel p, GridBagConstraints g, int row, String lbl, JComponent c) {
        g.gridwidth = 1;
        g.gridx = 0; g.gridy = row; g.weightx = 0;
        p.add(new JLabel(lbl), g);
        g.gridx = 1; g.weightx = 1;
        p.add(c, g);
    }

    private void addTeacher() {
        if (!system.getAccessManager().requirePermission(this, Permission.ADMIN_TEACHER_MANAGE)) return;
        try {
            String id = idField.getText().trim();
            if (id.isEmpty()) { warn("ID required."); return; }
            for (Teacher t : system.getTeacherRepo().getAll())
                if (t.getUserId().equalsIgnoreCase(id)) { warn("Duplicate teacher ID."); return; }

            double salary = Double.parseDouble(salaryField.getText().trim());
            Teacher t = new Teacher(id, nameField.getText().trim(), emailField.getText().trim(),
                    pwField.getText().trim(), deptField.getText().trim(), salary);
            system.getTeacherRepo().add(t);
            clear();
            loadData();
            info("Teacher added.");
        } catch (NumberFormatException ex) {
            warn("Salary must be a number.");
        }
    }

    private void assignCourse() {
        if (!system.getAccessManager().requirePermission(this, Permission.ADMIN_TEACHER_MANAGE)) return;
        String ts = (String) teacherCombo.getSelectedItem();
        String cs = (String) courseCombo.getSelectedItem();
        if (ts == null || cs == null) { warn("Select teacher and course."); return; }
        String tid = ts.split(" ")[0];
        String cid = cs.split(" ")[0];
        Teacher teacher = null;
        Course course = null;
        for (Teacher t : system.getTeacherRepo().getAll()) if (t.getUserId().equals(tid)) teacher = t;
        for (Course c : system.getCourseRepo().getAll()) if (c.getCourseID().equals(cid)) course = c;
        if (teacher == null || course == null) { warn("Invalid selection."); return; }
        teacher.assignCourse(course);
        loadData();
        info("Course assigned to " + teacher.getName());
    }

    public void loadData() {
        model.setRowCount(0);
        for (Teacher t : system.getTeacherRepo().getAll()) {
            model.addRow(new Object[]{
                    t.getUserId(), t.getName(), t.getDepartment(), t.getSalary(),
                    t.getAssignedCourses().size()
            });
        }
        teacherCombo.removeAllItems();
        for (Teacher t : system.getTeacherRepo().getAll())
            teacherCombo.addItem(t.getUserId() + " — " + t.getName());
        courseCombo.removeAllItems();
        for (Course c : system.getCourseRepo().getAll())
            courseCombo.addItem(c.getCourseID() + " — " + c.getCourseName());
    }

    private void clear() {
        idField.setText("");
        nameField.setText("");
        emailField.setText("");
        pwField.setText("");
        deptField.setText("");
        salaryField.setText("");
    }

    private void warn(String m) {
        JOptionPane.showMessageDialog(this, m, "Warning", JOptionPane.WARNING_MESSAGE);
    }

    private void info(String m) {
        JOptionPane.showMessageDialog(this, m, "Info", JOptionPane.INFORMATION_MESSAGE);
    }
}
