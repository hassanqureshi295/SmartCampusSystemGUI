package gui.panels;

import main.CampusSystem;
import model.academic.Course;
import model.academic.Student;
import model.base.Facility;
import model.base.User;
import model.facility.Book;
import model.facility.Cafeteria;
import model.facility.Hostel;
import model.facility.Library;
import service.Permission;

import javax.swing.*;
import java.awt.*;

/**
 * Student portal: enrollment, library, hostel, cafeteria, transport, fees (dummy), issues.
 */
public class StudentPortalPanel extends JPanel {

    private final CampusSystem system;
    private final User user;

    private JComboBox<String> enrollCourseCombo;
    private JComboBox<String> dropCourseCombo;
    private JTextArea assignmentsArea, gradesArea, libraryArea, menuArea, transportArea;
    private JTextField bookSearch, issueBookId, returnBookId;
    private JTextField emergencyText;
    private JLabel feeLabel, hostelLabel;

    public StudentPortalPanel(CampusSystem system, User user) {
        this.system = system;
        this.user = user;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(new JLabel("Student Portal — " + user.getName()), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Courses", buildCourses());
        tabs.addTab("Assignments & Grades", buildAssignments());
        tabs.addTab("Library", buildLibrary());
        tabs.addTab("Hostel & Fees", buildHostelFees());
        tabs.addTab("Campus Life", buildCampusLife());
        tabs.addTab("Report Issue", buildEmergency());

        add(tabs, BorderLayout.CENTER);
        refreshCourseCombos();
        refreshContent();
    }

    private Student me() {
        return user instanceof Student ? (Student) user : null;
    }

    private JPanel buildCourses() {
        JPanel p = new JPanel(new GridLayout(2, 1, 8, 8));
        JPanel enroll = new JPanel(new FlowLayout(FlowLayout.LEFT));
        enroll.setBorder(BorderFactory.createTitledBorder("Enroll in Course"));
        enrollCourseCombo = new JComboBox<>();
        JButton en = new JButton("Enroll");
        en.addActionListener(e -> enroll());
        enroll.add(enrollCourseCombo);
        enroll.add(en);

        JPanel drop = new JPanel(new FlowLayout(FlowLayout.LEFT));
        drop.setBorder(BorderFactory.createTitledBorder("Drop Course"));
        dropCourseCombo = new JComboBox<>();
        JButton dr = new JButton("Drop");
        dr.addActionListener(e -> drop());
        drop.add(dropCourseCombo);
        drop.add(dr);

        p.add(enroll);
        p.add(drop);
        return p;
    }

    private JPanel buildAssignments() {
        JPanel p = new JPanel(new GridLayout(1, 2, 8, 0));
        assignmentsArea = new JTextArea();
        assignmentsArea.setEditable(false);
        assignmentsArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        gradesArea = new JTextArea();
        gradesArea.setEditable(false);
        gradesArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        p.add(new JScrollPane(assignmentsArea));
        p.add(new JScrollPane(gradesArea));
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.add(p, BorderLayout.CENTER);
        JButton ref = new JButton("Refresh");
        ref.addActionListener(e -> refreshContent());
        wrap.add(ref, BorderLayout.SOUTH);
        return wrap;
    }

    private JPanel buildLibrary() {
        JPanel p = new JPanel(new BorderLayout(6, 6));
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bookSearch = new JTextField(12);
        JButton search = new JButton("Search Title");
        search.addActionListener(e -> searchBook());
        issueBookId = new JTextField(6);
        JButton issue = new JButton("Borrow (Book ID)");
        issue.addActionListener(e -> borrow());
        returnBookId = new JTextField(6);
        JButton ret = new JButton("Return (Book ID)");
        ret.addActionListener(e -> returnBook());
        top.add(new JLabel("Search:")); top.add(bookSearch); top.add(search);
        top.add(new JLabel("Borrow ID:")); top.add(issueBookId); top.add(issue);
        top.add(new JLabel("Return ID:")); top.add(returnBookId); top.add(ret);

        libraryArea = new JTextArea();
        libraryArea.setEditable(false);
        libraryArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        p.add(top, BorderLayout.NORTH);
        p.add(new JScrollPane(libraryArea), BorderLayout.CENTER);
        return p;
    }

    private JPanel buildHostelFees() {
        JPanel p = new JPanel(new BorderLayout());
        JPanel north = new JPanel(new GridLayout(3, 1, 6, 6));
        hostelLabel = new JLabel(" ");
        feeLabel = new JLabel(" ");
        JButton apply = new JButton("Apply for Hostel Room (first available)");
        apply.addActionListener(e -> applyHostel());
        north.add(hostelLabel);
        north.add(apply);
        north.add(feeLabel);
        p.add(north, BorderLayout.NORTH);
        JButton ref = new JButton("Refresh");
        ref.addActionListener(e -> refreshContent());
        p.add(ref, BorderLayout.SOUTH);
        return p;
    }

    private JPanel buildCampusLife() {
        JPanel p = new JPanel(new GridLayout(2, 1, 8, 8));
        menuArea = new JTextArea();
        menuArea.setEditable(false);
        transportArea = new JTextArea();
        transportArea.setEditable(false);
        JTextArea ann = new JTextArea();
        ann.setEditable(false);
        ann.setBorder(BorderFactory.createTitledBorder("Announcements (from notification log)"));
        for (String s : system.getNotificationManager().getNotificationLog())
            ann.append(s + "\n");
        p.add(new JScrollPane(menuArea));
        JPanel south = new JPanel(new GridLayout(2, 1, 4, 4));
        south.add(new JScrollPane(transportArea));
        south.add(new JScrollPane(ann));
        p.add(south);
        return p;
    }

    private JPanel buildEmergency() {
        JPanel p = new JPanel(new BorderLayout());
        emergencyText = new JTextField(40);
        JButton send = new JButton("Report Emergency / Issue");
        send.addActionListener(e -> reportIssue());
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row.add(emergencyText);
        row.add(send);
        p.add(row, BorderLayout.NORTH);
        p.add(new JLabel("<html><small>Creates a system incident entry and notifies administrators via log.</small></html>"),
                BorderLayout.CENTER);
        return p;
    }

    private void enroll() {
        if (!system.getAccessManager().requirePermission(this, Permission.STUDENT_PORTAL)) return;
        Student s = me();
        if (s == null) return;
        String sel = (String) enrollCourseCombo.getSelectedItem();
        if (sel == null) return;
        String cid = sel.split(" ")[0];
        for (Course c : system.getCourseRepo().getAll()) {
            if (c.getCourseID().equals(cid)) {
                s.enrollCourse(c);
                refreshCourseCombos();
                refreshContent();
                JOptionPane.showMessageDialog(this, "Enrolled in " + c.getCourseName());
                return;
            }
        }
    }

    private void drop() {
        if (!system.getAccessManager().requirePermission(this, Permission.STUDENT_PORTAL)) return;
        Student s = me();
        if (s == null) return;
        String sel = (String) dropCourseCombo.getSelectedItem();
        if (sel == null) return;
        String cid = sel.split(" ")[0];
        for (Course c : new java.util.ArrayList<>(s.getEnrolledCourses())) {
            if (c.getCourseID().equals(cid)) {
                s.dropCourse(c);
                refreshCourseCombos();
                refreshContent();
                JOptionPane.showMessageDialog(this, "Dropped " + c.getCourseName());
                return;
            }
        }
    }

    private void searchBook() {
        if (!system.getAccessManager().requirePermission(this, Permission.STUDENT_PORTAL)) return;
        Library lib = firstLibrary();
        if (lib == null) { warn("No library."); return; }
        Book b = lib.searchBookByTitle(bookSearch.getText().trim());
        JOptionPane.showMessageDialog(this, b != null ? b.toString() : "Not found.", "Search", JOptionPane.INFORMATION_MESSAGE);
    }

    private void borrow() {
        if (!system.getAccessManager().requirePermission(this, Permission.STUDENT_PORTAL)) return;
        Library lib = firstLibrary();
        Student s = me();
        if (lib == null || s == null) return;
        String bid = issueBookId.getText().trim();
        Book b = findBook(lib, bid);
        if (b == null) { warn("Book not found."); return; }
        lib.issueBook(b, s, java.time.LocalDate.now().toString());
        refreshLibrary();
        info("Borrow recorded.");
    }

    private void returnBook() {
        if (!system.getAccessManager().requirePermission(this, Permission.STUDENT_PORTAL)) return;
        Library lib = firstLibrary();
        if (lib == null) return;
        String bid = returnBookId.getText().trim();
        Book b = findBook(lib, bid);
        if (b == null) { warn("Book not found."); return; }
        lib.returnBook(b, java.time.LocalDate.now().toString());
        refreshLibrary();
        info("Book returned.");
    }

    private Book findBook(Library lib, String id) {
        for (Book b : lib.getBooks()) if (b.getBookID().equalsIgnoreCase(id)) return b;
        return null;
    }

    private void applyHostel() {
        if (!system.getAccessManager().requirePermission(this, Permission.STUDENT_PORTAL)) return;
        Student s = me();
        if (s == null) return;
        Hostel h = firstHostel();
        if (h == null) { warn("No hostel."); return; }
        h.allocateRoom(s);
        refreshHostel();
        JOptionPane.showMessageDialog(this, "Allocation requested / granted if capacity allows.");
    }

    private void reportIssue() {
        if (!system.getAccessManager().requirePermission(this, Permission.STUDENT_REPORT_ISSUE)) return;
        String t = emergencyText.getText().trim();
        if (t.isEmpty()) { warn("Describe the issue."); return; }
        String line = "Student report [" + user.getUserId() + "]: " + t;
        system.logSystemIncident(line);
        system.getNotificationManager().systemAlert(line);
        system.getNotificationManager().sendNotification(system.getAdmin(), line);
        JOptionPane.showMessageDialog(this, "Report logged.", "Sent", JOptionPane.INFORMATION_MESSAGE);
    }

    private void refreshCourseCombos() {
        Student s = me();
        enrollCourseCombo.removeAllItems();
        dropCourseCombo.removeAllItems();
        if (s == null) return;
        java.util.HashSet<String> enrolled = new java.util.HashSet<>();
        for (Course c : s.getEnrolledCourses()) {
            dropCourseCombo.addItem(c.getCourseID() + " — " + c.getCourseName());
            enrolled.add(c.getCourseID());
        }
        for (Course c : system.getCourseRepo().getAll()) {
            if (!enrolled.contains(c.getCourseID()))
                enrollCourseCombo.addItem(c.getCourseID() + " — " + c.getCourseName());
        }
    }

    private void refreshContent() {
        Student s = me();
        if (s == null) return;
        StringBuilder asg = new StringBuilder();
        StringBuilder gr = new StringBuilder();
        for (Course c : s.getEnrolledCourses()) {
            asg.append("== ").append(c.getCourseName()).append(" ==\n");
            gr.append("== ").append(c.getCourseName()).append(" ==\n");
            for (model.academic.Assignment a : c.getAssignments()) {
                asg.append(a.getAssignmentID()).append(" | ").append(a.getTitle())
                        .append(" | due ").append(a.getDeadline()).append("\n");
                gr.append(a.getTitle()).append(": ").append(a.getObtainedMarks())
                        .append("/").append(a.getTotalMarks()).append("\n");
            }
        }
        assignmentsArea.setText(asg.toString());
        gradesArea.setText(gr.toString());

        refreshLibrary();
        refreshHostel();

        Cafeteria caf = firstCafeteria();
        if (caf != null) {
            StringBuilder m = new StringBuilder("Menu / status\n");
            for (String item : caf.getMenuItems()) m.append("• ").append(item).append("\n");
            m.append(caf.getSeatingStatus(50));
            menuArea.setText(m.toString());
        }
        StringBuilder tr = new StringBuilder("Transport schedules / routes\n");
        tr.append("Peak: ").append(system.getTransportService().getPeakHours()).append("\n");
        for (String r : system.getTransportService().getRoutes()) tr.append("• ").append(r).append("\n");
        transportArea.setText(tr.toString());
    }

    private void refreshLibrary() {
        Library lib = firstLibrary();
        if (lib == null) { libraryArea.setText("No library."); return; }
        StringBuilder sb = new StringBuilder();
        for (Book b : lib.getBooks()) sb.append(b.toString()).append("\n");
        libraryArea.setText(sb.toString());
    }

    private void refreshHostel() {
        Student s = me();
        Hostel h = firstHostel();
        if (h != null && s != null) {
            hostelLabel.setText("Hostel: " + h.getName() + " | Free rooms: " + h.getAvailableRooms()
                    + " | Your room: " + (h.hasResident(s) ? "Allocated" : "Not allocated"));
        }
        feeLabel.setText("Fee status (dummy): Cleared for semester — ref #" + (s != null ? s.getUserId() : "?"));
    }

    private Library firstLibrary() {
        for (Facility f : system.getFacilityRepo().getAll())
            if (f instanceof Library) return (Library) f;
        return null;
    }

    private Hostel firstHostel() {
        for (Facility f : system.getFacilityRepo().getAll())
            if (f instanceof Hostel) return (Hostel) f;
        return null;
    }

    private Cafeteria firstCafeteria() {
        for (Facility f : system.getFacilityRepo().getAll())
            if (f instanceof Cafeteria) return (Cafeteria) f;
        return null;
    }

    private void warn(String m) {
        JOptionPane.showMessageDialog(this, m, "Warning", JOptionPane.WARNING_MESSAGE);
    }

    private void info(String m) {
        JOptionPane.showMessageDialog(this, m, "Info", JOptionPane.INFORMATION_MESSAGE);
    }
}
