package gui.panels;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import main.CampusSystem;
import model.academic.Course;
import model.academic.Classroom;
import model.academic.Teacher;
import model.base.User;
import service.Permission;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Course management: full CRUD for admins; assigned-course view for teachers; read-only otherwise.
 */
public class CoursePanel extends JPanel {

    private final CampusSystem system;
    private final User user;

    private final boolean adminFull;
    private final boolean teacherView;

    private JTextField idField, nameField;
    private JButton addButton, deleteButton, refreshButton, assignRoomButton;
    private JTable courseTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> courseComboForRoom, roomCombo;

    public CoursePanel(CampusSystem system, User user) {
        this.system = system;
        this.user = user;
        this.adminFull = system.getAccessManager().hasPermission(Permission.ADMIN_COURSE_FULL);
        this.teacherView = system.getAccessManager().hasPermission(Permission.TEACHER_VIEW_ASSIGNED_COURSES)
                && user instanceof Teacher;

        initComponents();
        buildLayout();
        loadData();
    }

    private List<Course> coursesForView() {
        if (adminFull) return new ArrayList<>(system.getCourseRepo().getAll());
        if (teacherView) return new ArrayList<>(((Teacher) user).getAssignedCourses());
        return new ArrayList<>(system.getCourseRepo().getAll());
    }

    private void initComponents() {
        idField   = new JTextField(12);
        nameField = new JTextField(12);

        addButton        = new JButton("Add Course");
        deleteButton     = new JButton("Delete Selected");
        refreshButton    = new JButton("Refresh");
        assignRoomButton = new JButton("Assign Room to Course");

        boolean formOn = adminFull;
        idField.setEnabled(formOn);
        nameField.setEnabled(formOn);
        addButton.setEnabled(formOn);
        deleteButton.setEnabled(formOn);
        assignRoomButton.setEnabled(formOn);

        String[] cols = {"Course ID","Course Name","Students","Instructor","Assigned Room","Time Slot"};
        tableModel  = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        courseTable = new JTable(tableModel);
        courseTable.setRowHeight(24);
        courseTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        courseComboForRoom = new JComboBox<>();
        roomCombo          = new JComboBox<>();

        addButton.addActionListener(e -> addCourse());
        deleteButton.addActionListener(e -> deleteCourse());
        refreshButton.addActionListener(e -> loadData());
        assignRoomButton.addActionListener(e -> assignRoom());
    }

    private void buildLayout() {
        setLayout(new BorderLayout(8,8));
        setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        JLabel title = new JLabel(teacherView && !adminFull ? "My Assigned Courses" : "Course Management");
        title.setFont(title.getFont().deriveFont(Font.BOLD,16f));
        add(title, BorderLayout.NORTH);

        JPanel topRow = new JPanel(new GridLayout(1,2,8,0));

        if (adminFull) {
            JPanel form = new JPanel(new GridBagLayout());
            form.setBorder(BorderFactory.createTitledBorder("Add New Course"));
            GridBagConstraints g = new GridBagConstraints();
            g.insets=new Insets(3,5,3,5); g.fill=GridBagConstraints.HORIZONTAL;
            g.anchor = GridBagConstraints.WEST;

            g.gridx=0;g.gridy=0;g.weightx=0; form.add(new JLabel("Course ID:"),g);
            g.gridx=1;g.weightx=1;             form.add(idField,g);
            g.gridx=0;g.gridy=1;g.weightx=0; form.add(new JLabel("Course Name:"),g);
            g.gridx=1;g.weightx=1;             form.add(nameField,g);

            JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT,4,0));
            btnRow.add(addButton); btnRow.add(deleteButton); btnRow.add(refreshButton);
            g.gridx=0;g.gridy=2;g.gridwidth=2; form.add(btnRow,g);
            topRow.add(form);

            JPanel assignForm = new JPanel(new GridBagLayout());
            assignForm.setBorder(BorderFactory.createTitledBorder("Assign Classroom to Course"));
            GridBagConstraints g2 = new GridBagConstraints();
            g2.insets=new Insets(3,5,3,5); g2.fill=GridBagConstraints.HORIZONTAL;
            g2.anchor = GridBagConstraints.WEST;

            g2.gridx=0;g2.gridy=0;g2.weightx=0; assignForm.add(new JLabel("Course:"),g2);
            g2.gridx=1;g2.weightx=1;              assignForm.add(courseComboForRoom,g2);
            g2.gridx=0;g2.gridy=1;g2.weightx=0; assignForm.add(new JLabel("Classroom:"),g2);
            g2.gridx=1;g2.weightx=1;              assignForm.add(roomCombo,g2);
            g2.gridx=0;g2.gridy=2;g2.gridwidth=2; assignForm.add(assignRoomButton,g2);
            topRow.add(assignForm);
        } else {
            JPanel info = new JPanel(new FlowLayout(FlowLayout.LEFT));
            info.add(new JLabel(adminFull ? "" : teacherView
                    ? "You can manage assignments and marks in Teaching Workspace."
                    : "View-only."));
            info.add(refreshButton);
            topRow.add(info);
            topRow.add(new JPanel());
        }

        JScrollPane scroll = new JScrollPane(courseTable);
        scroll.setBorder(BorderFactory.createTitledBorder("Courses"));

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, topRow, scroll);
        split.setDividerLocation(adminFull ? 160 : 50);
        split.setResizeWeight(0.3);
        add(split, BorderLayout.CENTER);
    }

    private void addCourse() {
        if (!system.getAccessManager().requirePermission(this, Permission.ADMIN_COURSE_FULL)) return;
        String id = idField.getText().trim(), name = nameField.getText().trim();
        if (id.isEmpty() || name.isEmpty()) { warn("ID and Name required."); return; }
        for (Course c : system.getCourseRepo().getAll())
            if (c.getCourseID().equalsIgnoreCase(id)) { warn("Duplicate Course ID."); return; }
    
        Course newCourse = new Course(id, name);
        system.getCourseRepo().add(newCourse);
    
        // FIX: use the Scheduler to assign a room + time slot immediately
        if (system.getScheduler() != null) {
            system.getScheduler().scheduleNewCourse(newCourse);
            if (newCourse.getAssignedClassroom() != null) {
                info("Course added and assigned to: " + newCourse.getAssignedClassroom().getName()
                        + " @ " + newCourse.getTimeSlot());
            } else {
                info("Course added, but no classrooms are available right now.");
            }
        } else {
            info("Course added. Run the scheduler to assign a classroom.");
        }
    
        idField.setText(""); nameField.setText("");
        loadData();
    }

    private void deleteCourse() {
        if (!system.getAccessManager().requirePermission(this, Permission.ADMIN_COURSE_FULL)) return;
        int row = courseTable.getSelectedRow();
        if (row < 0) { warn("Select a course."); return; }
        String id = (String) tableModel.getValueAt(row, 0);
        for (Course c : system.getCourseRepo().getAll()) {
            if (c.getCourseID().equals(id)) {
                if (confirm("Delete " + c.getCourseName() + "?")) {
                    if (c.getAssignedClassroom() != null) c.getAssignedClassroom().freeClassroom();
                    system.getCourseRepo().remove(c);
                    Course.decreaseCourseCount();
                    loadData(); info("Course deleted.");
                }
                return;
            }
        }
    }

    private void assignRoom() {
        if (!system.getAccessManager().requirePermission(this, Permission.ADMIN_COURSE_FULL)) return;
        String cStr = (String) courseComboForRoom.getSelectedItem();
        String rStr = (String) roomCombo.getSelectedItem();
        if (cStr == null || rStr == null) { warn("Select course and room."); return; }

        String cid = cStr.split(" ")[0];
        String rid = rStr.split(" ")[0];

        Course    selCourse = null;
        Classroom selRoom   = null;
        for (Course    c : system.getCourseRepo().getAll())    if (c.getCourseID().equals(cid)) selCourse = c;
        for (Classroom r : system.getClassroomRepo().getAll()) if (r.getEntityId().equals(rid)) selRoom = r;

        String slot = selCourse.getTimeSlot() != null ? selCourse.getTimeSlot() : "TBD";
        if (selCourse.getAssignedClassroom() != null) selCourse.getAssignedClassroom().freeClassroom(slot);
        if (!selRoom.isAvailable(slot)) { warn("Room is already booked for this slot."); return; }

        selRoom.bookClassroom(slot, selCourse);
        selCourse.assignClassroom(selRoom);
        selCourse.setSchedule(slot + " @ " + selRoom.getName());
        loadData(); info("Room assigned successfully.");
    }

    public void loadData() {
        tableModel.setRowCount(0);
        for (Course c : coursesForView()) {
            String room = c.getAssignedClassroom() != null ? c.getAssignedClassroom().getName() : "Not Assigned";
            String instructor = "N/A";
            for (Teacher t : system.getTeacherRepo().getAll())
                for (Course tc : t.getAssignedCourses())
                    if (tc == c) { instructor = t.getName(); break; }

            tableModel.addRow(new Object[]{
                    c.getCourseID(), c.getCourseName(), c.getStudentCount(), instructor, room,
                    c.getTimeSlot() != null ? c.getTimeSlot() : "TBD"
            });
        }
        if (adminFull) refreshCombos();
    }

    private void refreshCombos() {
        courseComboForRoom.removeAllItems();
        for (Course c : system.getCourseRepo().getAll())
            courseComboForRoom.addItem(c.getCourseID() + " - " + c.getCourseName());
        roomCombo.removeAllItems();
        for (Classroom r : system.getClassroomRepo().getAll())
            roomCombo.addItem(r.getEntityId() + " - " + r.getName() + " [" + r.getRoomType() + "] cap=" + r.getCapacity() + (r.isAvailable() ? "" : " BUSY"));
    }

    private void warn(String msg) { JOptionPane.showMessageDialog(this,msg,"Warning",JOptionPane.WARNING_MESSAGE); }
    private void info(String msg) { JOptionPane.showMessageDialog(this,msg,"Info",JOptionPane.INFORMATION_MESSAGE); }
    private boolean confirm(String msg) {
        return JOptionPane.showConfirmDialog(this,msg,"Confirm",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION;
    }
}
