package gui.panels;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import main.CampusSystem;
import model.academic.Student;
import model.academic.Course;
import service.Permission;
import java.awt.*;
import java.util.List;

/**
 * CRUD panel for Students.
 * canEdit=true  → Admin can add/delete students and enroll them in courses.
 * canEdit=false → read-only view for Teachers/Students.
 */
public class StudentPanel extends JPanel {

    private final CampusSystem system;
    private final boolean canEdit;

    private JTextField idField, nameField, emailField, passwordField, programField, semesterField;
    private JButton addButton, deleteButton, refreshButton, enrollButton;
    private JTable studentTable;
    private DefaultTableModel tableModel;

    // enroll sub-panel
    private JComboBox<String> studentCombo, courseCombo;

    public StudentPanel(CampusSystem system, boolean canEdit) {
        this.system  = system;
        this.canEdit = canEdit;
        initComponents();
        buildLayout();
        loadData();
    }

    private void initComponents() {
        idField       = new JTextField(12);
        nameField     = new JTextField(12);
        emailField    = new JTextField(12);
        passwordField = new JTextField(12);
        programField  = new JTextField(12);
        semesterField = new JTextField(12);

        addButton     = new JButton("Add Student");
        deleteButton  = new JButton("Delete Selected");
        refreshButton = new JButton("Refresh");
        enrollButton  = new JButton("Enroll Student in Course");

        for (JTextField f : new JTextField[]{idField,nameField,emailField,passwordField,programField,semesterField})
            f.setEnabled(canEdit);
        addButton.setEnabled(canEdit);
        deleteButton.setEnabled(canEdit);
        enrollButton.setEnabled(canEdit);

        String[] cols = {"ID","Name","Email","Program","Semester","GPA","Enrolled Courses"};
        tableModel  = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        studentTable = new JTable(tableModel);
        studentTable.setRowHeight(24);
        studentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        studentCombo = new JComboBox<>();
        courseCombo  = new JComboBox<>();

        addButton.addActionListener(e -> addStudent());
        deleteButton.addActionListener(e -> deleteStudent());
        refreshButton.addActionListener(e -> loadData());
        enrollButton.addActionListener(e -> enrollStudentInCourse());
    }

    private void buildLayout() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel title = new JLabel("Student Management");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        add(title, BorderLayout.NORTH);

        JPanel top = new JPanel(new GridLayout(1, 2, 8, 0));

        // --- add form ---
        if (canEdit) {
            JPanel form = new JPanel(new GridBagLayout());
            form.setBorder(BorderFactory.createTitledBorder("Add New Student"));
            GridBagConstraints g = new GridBagConstraints();
            g.insets = new Insets(3,5,3,5); g.fill = GridBagConstraints.HORIZONTAL;
            g.anchor = GridBagConstraints.WEST;

            String[] labels  = {"Student ID:","Name:","Email:","Password:","Program:","Semester:"};
            JTextField[] fds = {idField,nameField,emailField,passwordField,programField,semesterField};
            for (int i = 0; i < labels.length; i++) {
                g.gridx=0; g.gridy=i; g.weightx=0; form.add(new JLabel(labels[i]),g);
                g.gridx=1; g.weightx=1;             form.add(fds[i],g);
            }
            JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT,4,0));
            btnRow.add(addButton); btnRow.add(deleteButton); btnRow.add(refreshButton);
            g.gridx=0; g.gridy=labels.length; g.gridwidth=2; form.add(btnRow,g);
            top.add(form);

            // --- enroll form ---
            JPanel enrollForm = new JPanel(new GridBagLayout());
            enrollForm.setBorder(BorderFactory.createTitledBorder("Enroll Student in Course"));
            GridBagConstraints g2 = new GridBagConstraints();
            g2.insets=new Insets(3,5,3,5); g2.fill=GridBagConstraints.HORIZONTAL;
            g2.anchor = GridBagConstraints.WEST;

            g2.gridx=0;g2.gridy=0;g2.weightx=0; enrollForm.add(new JLabel("Student:"),g2);
            g2.gridx=1;g2.weightx=1;             enrollForm.add(studentCombo,g2);
            g2.gridx=0;g2.gridy=1;g2.weightx=0; enrollForm.add(new JLabel("Course:"),g2);
            g2.gridx=1;g2.weightx=1;             enrollForm.add(courseCombo,g2);
            g2.gridx=0;g2.gridy=2;g2.gridwidth=2; enrollForm.add(enrollButton,g2);
            top.add(enrollForm);
        } else {
            JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            infoPanel.add(new JLabel("View-only mode. Contact Admin to make changes."));
            infoPanel.add(refreshButton);
            top.add(infoPanel);
            top.add(new JPanel()); // filler
        }

        JScrollPane scroll = new JScrollPane(studentTable);
        scroll.setBorder(BorderFactory.createTitledBorder("All Students"));

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, top, scroll);
        split.setDividerLocation(canEdit ? 180 : 60);
        split.setResizeWeight(0.3);
        add(split, BorderLayout.CENTER);
    }

    private void addStudent() {
        if (!system.getAccessManager().requirePermission(this, Permission.ADMIN_STUDENT_CRUD)) return;
        try {
            String id = idField.getText().trim(), name = nameField.getText().trim();
            String email = emailField.getText().trim(), pw = passwordField.getText().trim();
            String prog = programField.getText().trim();
            int sem = Integer.parseInt(semesterField.getText().trim());

            if (id.isEmpty() || name.isEmpty()) {
                warn("ID and Name are required."); return;
            }
            for (Student s : system.getStudentRepo().getAll())
                if (s.getUserId().equalsIgnoreCase(id)) { warn("Duplicate ID."); return; }

            system.getStudentRepo().add(new Student(id, name, email, pw, prog, sem));
            clearFields(); loadData();
            info("Student added.");
        } catch (NumberFormatException ex) { warn("Semester must be a number."); }
    }

    private void deleteStudent() {
        if (!system.getAccessManager().requirePermission(this, Permission.ADMIN_STUDENT_CRUD)) return;
        int row = studentTable.getSelectedRow();
        if (row < 0) { warn("Select a student first."); return; }
        String id = (String) tableModel.getValueAt(row, 0);
        for (Student s : system.getStudentRepo().getAll()) {
            if (s.getUserId().equals(id)) {
                if (confirm("Delete " + s.getName() + "?")) {
                    system.getStudentRepo().remove(s);
                    Student.decreaseStudentCount();
                    loadData(); info("Student deleted.");
                }
                return;
            }
        }
    }

    private void enrollStudentInCourse() {
        if (!system.getAccessManager().requirePermission(this, Permission.ADMIN_STUDENT_CRUD)) return;
        String sid = (String) studentCombo.getSelectedItem();
        String cid = (String) courseCombo.getSelectedItem();
        if (sid == null || cid == null) { warn("Select student and course."); return; }

        Student selStudent = null;
        Course  selCourse  = null;
        for (Student s : system.getStudentRepo().getAll()) if (s.getUserId().equals(sid.split(" ")[0])) selStudent = s;
        for (Course  c : system.getCourseRepo().getAll())  if (c.getCourseID().equals(cid.split(" ")[0]))  selCourse  = c;

        if (selStudent != null && selCourse != null) {
            selStudent.enrollCourse(selCourse);
            loadData(); info(selStudent.getName() + " enrolled in " + selCourse.getCourseName());
        }
    }

    public void loadData() {
        tableModel.setRowCount(0);
        for (Student s : system.getStudentRepo().getAll()) {
            // count enrolled courses
            int enrolled = s.getEnrolledCourses().size();
            tableModel.addRow(new Object[]{
                s.getUserId(), s.getName(), s.getEmail(),
                s.getProgram(), s.getSemester(), s.getGPA(), enrolled
            });
        }
        if (canEdit) refreshCombos();
    }

    private void refreshCombos() {
        studentCombo.removeAllItems();
        for (Student s : system.getStudentRepo().getAll())
            studentCombo.addItem(s.getUserId() + " - " + s.getName());
        courseCombo.removeAllItems();
        for (Course c : system.getCourseRepo().getAll())
            courseCombo.addItem(c.getCourseID() + " - " + c.getCourseName());
    }

    private void clearFields() {
        for (JTextField f : new JTextField[]{idField,nameField,emailField,passwordField,programField,semesterField})
            f.setText("");
    }
    private void warn(String msg) { JOptionPane.showMessageDialog(this,msg,"Warning",JOptionPane.WARNING_MESSAGE); }
    private void info(String msg) { JOptionPane.showMessageDialog(this,msg,"Info",JOptionPane.INFORMATION_MESSAGE); }
    private boolean confirm(String msg) {
        return JOptionPane.showConfirmDialog(this,msg,"Confirm",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION;
    }
}
