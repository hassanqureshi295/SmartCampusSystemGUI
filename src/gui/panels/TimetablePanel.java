package gui.panels;

import javax.swing.*;
import javax.swing.table.*;
import main.CampusSystem;
import model.academic.Course;
import model.academic.Classroom;
import model.academic.Student;
import model.academic.Teacher;
import model.base.User;
import service.Permission;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Timetable: filtered by role; admin-only global reschedule and room-failure simulation.
 */
public class TimetablePanel extends JPanel {

    private final CampusSystem system;
    private final User user;

    private JTable table;
    private DefaultTableModel tableModel;
    private JButton refreshButton, generateButton, failureButton;

    public TimetablePanel(CampusSystem system, User user) {
        this.system = system;
        this.user = user;
        initComponents();
        buildLayout();
        loadData();
    }

    private List<Course> visibleCourses() {
        if (user.isAdmin()) return new ArrayList<>(system.getCourseRepo().getAll());
        if (user instanceof Teacher t) return new ArrayList<>(t.getAssignedCourses());
        if (user instanceof Student s) return new ArrayList<>(s.getEnrolledCourses());
        return new ArrayList<>();
    }

    private void initComponents() {
        String[] cols = {"Course ID","Course Name","Assigned Room","Type","Capacity","Room Status","Time Slot"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(26);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        table.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean focus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t,val,sel,focus,row,col);
                if (!sel) {
                    String v = val == null ? "" : val.toString();
                    switch (v.toUpperCase()) {
                        case "ACTIVE":
                            c.setBackground(new Color(198,239,206)); c.setForeground(new Color(0,97,0)); break;
                        case "NOT ASSIGNED":
                            c.setBackground(new Color(255,235,156)); c.setForeground(new Color(156,87,0)); break;
                        default:
                            c.setBackground(new Color(255,199,206)); c.setForeground(new Color(156,0,6)); break;
                    }
                }
                return c;
            }
        });

        refreshButton  = new JButton("Refresh");
        generateButton = new JButton("Generate / Re-schedule All");
        failureButton  = new JButton("Simulate Room Failure (selected row)");

        boolean adminSched = system.getAccessManager().hasPermission(Permission.ADMIN_TIMETABLE_ADVANCED);
        generateButton.setEnabled(adminSched);
        failureButton.setEnabled(adminSched);

        refreshButton.addActionListener(e -> loadData());

        generateButton.addActionListener(e -> {
            if (!system.getAccessManager().requirePermission(this, Permission.ADMIN_TIMETABLE_ADVANCED)) return;
            for (Classroom r : system.getClassroomRepo().getAll()) r.freeClassroom();
            for (Course    c : system.getCourseRepo().getAll())    c.assignClassroom(null);
            system.runScheduler();
            loadData();
            JOptionPane.showMessageDialog(this, "Schedule generated successfully.", "Done", JOptionPane.INFORMATION_MESSAGE);
        });

        failureButton.addActionListener(e -> {
            if (!system.getAccessManager().requirePermission(this, Permission.ADMIN_TIMETABLE_ADVANCED)) return;
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this,"Select a course row first.","Warning",JOptionPane.WARNING_MESSAGE);
                return;
            }
            String cid = (String) tableModel.getValueAt(row, 0);
            for (Course c : system.getCourseRepo().getAll()) {
                if (c.getCourseID().equals(cid) && c.getAssignedClassroom() != null) {
                    Classroom failed = c.getAssignedClassroom();
                    if (system.getScheduler() != null) {
                        system.getScheduler().handleClassroomFailure(failed);
                        loadData();
                        JOptionPane.showMessageDialog(this,
                                "Classroom failure processed. Affected classes were rescheduled when possible.",
                                "Failure Handled", JOptionPane.INFORMATION_MESSAGE);
                    }
                    return;
                }
            }
            JOptionPane.showMessageDialog(this,"Selected course has no assigned room.","Warning",JOptionPane.WARNING_MESSAGE);
        });
    }

    private void buildLayout() {
        setLayout(new BorderLayout(8,8));
        setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        JLabel title = new JLabel("Timetable & Schedule");
        title.setFont(title.getFont().deriveFont(Font.BOLD,16f));
        add(title, BorderLayout.NORTH);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT,6,4));
        if (system.getAccessManager().hasPermission(Permission.ADMIN_TIMETABLE_ADVANCED)) {
            btnPanel.add(generateButton);
            btnPanel.add(failureButton);
        }
        btnPanel.add(refreshButton);
        add(btnPanel, BorderLayout.SOUTH);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createTitledBorder("Schedule"));
        add(scroll, BorderLayout.CENTER);
    }

    public void loadData() {
        tableModel.setRowCount(0);
        for (Course c : visibleCourses()) {
            Classroom room = c.getAssignedClassroom();
            tableModel.addRow(new Object[]{
                    c.getCourseID(), c.getCourseName(),
                    room != null ? room.getName()     : "Not Assigned",
                    room != null ? room.getRoomType() : "-",
                    room != null ? room.getCapacity() : "-",
                    room != null ? room.getStatus()   : "Not Assigned",
                    c.getTimeSlot() != null ? c.getTimeSlot() : "TBD"
            });
        }
    }
}
