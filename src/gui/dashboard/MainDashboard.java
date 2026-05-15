package gui.dashboard;

import gui.panels.*;
import main.CampusSystem;
import model.base.User;
import utils.BackupManager;
import utils.FileManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * Main window: sidebar menus and cards depend on the logged-in user's role and permissions.
 */
public class MainDashboard extends JFrame {

    private final CampusSystem system;
    private final User currentUser;

    private JPanel   sidebarPanel;
    private JPanel   contentPanel;
    private CardLayout cardLayout;
    private JButton[] sidebarButtons;

    public MainDashboard(CampusSystem system, User currentUser) {
        this.system      = system;
        this.currentUser = currentUser;

        setTitle("Smart Campus Management System  —  " +
                currentUser.getName() + "  [" + currentUser.getRole() + "]");
        setSize(1320, 760);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) { saveAndExit(); }
        });

        buildUI();
        setVisible(true);
    }

    private void buildUI() {
        sidebarPanel = new JPanel();
        sidebarPanel.setLayout(new BoxLayout(sidebarPanel, BoxLayout.Y_AXIS));
        sidebarPanel.setBackground(new Color(15, 23, 42)); // Slate 900
        sidebarPanel.setBorder(BorderFactory.createEmptyBorder(10, 6, 10, 6));
        sidebarPanel.setPreferredSize(new Dimension(220, 700));

        cardLayout   = new CardLayout();
        contentPanel = new JPanel(cardLayout);

        AdminOverviewPanel     overviewPanel     = new AdminOverviewPanel(system);
        StudentPanel           studentPanel      = new StudentPanel(system, system.getAccessManager().hasPermission(service.Permission.ADMIN_STUDENT_CRUD));
        TeacherManagementPanel teacherPanel      = new TeacherManagementPanel(system);
        CoursePanel            coursePanel        = new CoursePanel(system, currentUser);
        ClassroomPanel         classroomPanel    = new ClassroomPanel(system, system.getAccessManager().hasPermission(service.Permission.ADMIN_CLASSROOM));
        FacilityPanel          facilityPanel     = new FacilityPanel(system, system.getAccessManager().hasPermission(service.Permission.ADMIN_FACILITY));
        TransportPanel         transportPanel    = new TransportPanel(system);
        SecurityEmergencyPanel securityPanel     = new SecurityEmergencyPanel(system);
        ReportPanel            reportPanel       = new ReportPanel(system, currentUser);
        CampusMapPanel         mapPanel          = new CampusMapPanel(system);
        TimetablePanel         timetablePanel   = new TimetablePanel(system, currentUser);
        SchedulingConflictsPanel conflictsPanel   = new SchedulingConflictsPanel(system);
        SystemControlPanel     systemPanel       = new SystemControlPanel(system);
        TeacherWorkspacePanel  teacherWorkPanel  = new TeacherWorkspacePanel(system, currentUser);
        StudentPortalPanel     studentPortal     = new StudentPortalPanel(system, currentUser);
        StudentOverviewPanel   studentOverviewPanel = null;
        if (currentUser instanceof model.academic.Student) {
            studentOverviewPanel = new StudentOverviewPanel(system, (model.academic.Student) currentUser);
            contentPanel.add(studentOverviewPanel, "STUDENT_OVERVIEW");
        }

        contentPanel.add(overviewPanel,     "OVERVIEW");
        contentPanel.add(studentPanel,      "STUDENTS");
        contentPanel.add(teacherPanel,      "TEACHERS");
        contentPanel.add(coursePanel,       "COURSES");
        contentPanel.add(classroomPanel,    "CLASSROOMS");
        contentPanel.add(facilityPanel,     "FACILITIES");
        contentPanel.add(transportPanel,    "TRANSPORT");
        contentPanel.add(securityPanel,     "SECURITY");
        contentPanel.add(reportPanel,       "REPORTS");
        contentPanel.add(new JScrollPane(mapPanel), "MAP");
        contentPanel.add(timetablePanel,    "TIMETABLE");
        contentPanel.add(conflictsPanel,    "CONFLICTS");
        contentPanel.add(systemPanel,       "SYSTEM");
        contentPanel.add(teacherWorkPanel,  "TEACHER_WORK");
        contentPanel.add(studentPortal,     "STUDENT_PORTAL");

        JLabel appLabel = new JLabel("  Smart Campus");
        appLabel.setForeground(new Color(148, 163, 184));
        appLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        appLabel.setBorder(BorderFactory.createEmptyBorder(4, 6, 12, 6));
        sidebarPanel.add(appLabel);

        JLabel roleLabel = new JLabel("  " + currentUser.getName() + " (" + currentUser.getRole() + ")");
        roleLabel.setForeground(new Color(100, 116, 139));
        roleLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        roleLabel.setBorder(BorderFactory.createEmptyBorder(0, 6, 14, 6));
        sidebarPanel.add(roleLabel);

        java.util.List<JButton> btnList = new java.util.ArrayList<>();

        if (currentUser.isAdmin()) {
            btnList.add(mkBtn("Overview",          "OVERVIEW",      () -> overviewPanel.refreshAll()));
            btnList.add(mkBtn("Students",          "STUDENTS",      () -> studentPanel.loadData()));
            btnList.add(mkBtn("Teachers",          "TEACHERS",      () -> teacherPanel.loadData()));
            btnList.add(mkBtn("Courses",           "COURSES",       () -> coursePanel.loadData()));
            btnList.add(mkBtn("Classrooms",        "CLASSROOMS",    () -> classroomPanel.loadData()));
            btnList.add(mkBtn("Facilities",        "FACILITIES",    () -> facilityPanel.loadData()));
            btnList.add(mkBtn("Transport",         "TRANSPORT",     null));
            btnList.add(mkBtn("Security / Safety", "SECURITY",      null));
            btnList.add(mkBtn("Reports",           "REPORTS",       null));
            btnList.add(mkBtn("Campus Map",        "MAP",           () -> mapPanel.repaint()));
            btnList.add(mkBtn("Timetable",         "TIMETABLE",     () -> timetablePanel.loadData()));
            btnList.add(mkBtn("Conflicts",         "CONFLICTS",     null));
            btnList.add(mkBtn("System",            "SYSTEM",        null));
        } else if (currentUser.isTeacher()) {
            btnList.add(mkBtn("My Courses",         "COURSES",       () -> coursePanel.loadData()));
            btnList.add(mkBtn("Teaching Workspace", "TEACHER_WORK",  null));
            btnList.add(mkBtn("Timetable",          "TIMETABLE",     () -> timetablePanel.loadData()));
            btnList.add(mkBtn("Conflicts",          "CONFLICTS",     null));
            btnList.add(mkBtn("Campus Map",         "MAP",           () -> mapPanel.repaint()));
            btnList.add(mkBtn("Reports",            "REPORTS",       null));
        } else {
            if (studentOverviewPanel != null) {
                final StudentOverviewPanel panel = studentOverviewPanel;
                btnList.add(mkBtn("Overview",           "STUDENT_OVERVIEW", () -> panel.refreshAll()));
            }
            btnList.add(mkBtn("Timetable",          "TIMETABLE",     () -> timetablePanel.loadData()));
            btnList.add(mkBtn("Student Portal",     "STUDENT_PORTAL", null));
            btnList.add(mkBtn("Campus Map",         "MAP",           () -> mapPanel.repaint()));
            btnList.add(mkBtn("My Summary",         "REPORTS",       null));
        }

        sidebarButtons = btnList.toArray(new JButton[0]);
        for (JButton btn : sidebarButtons) sidebarPanel.add(btn);
        sidebarPanel.add(Box.createVerticalStrut(30)); // 30px gap instead of pushing to absolute bottom

        if (sidebarButtons.length > 0) sidebarButtons[0].doClick();

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setFont(new Font("SansSerif", Font.BOLD, 13));
        logoutBtn.setForeground(new Color(239, 68, 68)); // Red text for logout
        logoutBtn.setBackground(new Color(30, 41, 59));
        logoutBtn.setBorderPainted(false);
        logoutBtn.setFocusPainted(false);
        logoutBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logoutBtn.setHorizontalAlignment(SwingConstants.LEFT);
        logoutBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        logoutBtn.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        
        logoutBtn.addActionListener(e -> {
            system.getAccessManager().logout();
            dispose();
            
            gui.login.LoginDialog login = new gui.login.LoginDialog(system);
            login.setVisible(true);
            User newUser = login.getLoggedInUser();
            if (newUser == null) {
                saveAndExit();
            } else {
                new MainDashboard(system, newUser);
            }
        });
        
        sidebarPanel.add(logoutBtn);

        add(sidebarPanel, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);
    }

    private JButton mkBtn(String label, String card, Runnable onShow) {
        JButton btn = new JButton(label);
        btn.setFont(new Font("SansSerif", Font.PLAIN, 13));
        btn.setForeground(new Color(203, 213, 225));
        btn.setBackground(new Color(30, 41, 59)); // Slate 900 for default sidebar btn
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));

        btn.addActionListener(e -> {
            cardLayout.show(contentPanel, card);
            if (onShow != null) onShow.run();
            highlight(btn);
        });
        return btn;
    }

    private void highlight(JButton active) {
        for (JButton btn : sidebarButtons) {
            if (btn == active) {
                btn.setBackground(utils.Theme.PRIMARY);
                btn.setForeground(Color.WHITE);
            } else {
                btn.setBackground(new Color(30, 41, 59));
                btn.setForeground(new Color(203, 213, 225));
            }
        }
    }

    private void saveAndExit() {
        try {
            FileManager.saveData("students.dat",   system.getStudentRepo());
            FileManager.saveData("courses.dat",    system.getCourseRepo());
            FileManager.saveData("classrooms.dat", system.getClassroomRepo());
            FileManager.saveData("facilities.dat", system.getFacilityRepo());
            FileManager.saveData("teachers.dat",   system.getTeacherRepo());
            BackupManager.backupAll("backups");
            System.out.println("All data saved.");
        } catch (Exception ex) {
            System.out.println("Save error: " + ex.getMessage());
        }
        System.exit(0);
    }
}
