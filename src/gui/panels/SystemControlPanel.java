package gui.panels;

import main.CampusSystem;
import repository.CampusRepository;
import service.Permission;
import utils.BackupManager;
import utils.FileManager;

import javax.swing.*;
import java.awt.*;
import java.io.File;

public class SystemControlPanel extends JPanel {

    private final CampusSystem system;
    private JTextArea logArea;
    private JCheckBox autoSave;

    public SystemControlPanel(CampusSystem system) {
        this.system = system;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(new JLabel("System Controls"), BorderLayout.NORTH);

        JPanel btns = new JPanel(new GridLayout(3, 2, 8, 8));

        JButton save = new JButton("Save System Now");
        save.addActionListener(e -> saveAll());

        JButton backup = new JButton("Backup .dat Files");
        backup.addActionListener(e -> {
            if (!system.getAccessManager().requirePermission(this, Permission.ADMIN_SYSTEM_CONTROLS)) return;
            BackupManager.backupAll("backups");
            append("Backup completed to folder 'backups'.");
        });

        JButton logs = new JButton("View Runtime Logs (in-memory)");
        logs.addActionListener(e -> showLogs());

        JButton restore = new JButton("Restore Backup (copy file)");
        restore.addActionListener(e -> restoreBackup());

        JButton notifyTest = new JButton("Ping Admin Notification");
        notifyTest.addActionListener(e -> {
            if (!system.getAccessManager().requirePermission(this, Permission.ADMIN_SYSTEM_CONTROLS)) return;
            system.getNotificationManager().sendNotification(system.getAdmin(), "System control ping OK.");
            append("Sent ping to admin notification channel.");
        });

        autoSave = new JCheckBox("Auto-save on exit (always enabled for this build)");
        autoSave.setSelected(true);
        autoSave.setEnabled(false);

        btns.add(save);
        btns.add(backup);
        btns.add(logs);
        btns.add(restore);
        btns.add(notifyTest);
        btns.add(autoSave);

        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));

        add(btns, BorderLayout.CENTER);
        add(new JScrollPane(logArea), BorderLayout.SOUTH);
    }

    private void saveAll() {
        if (!system.getAccessManager().requirePermission(this, Permission.ADMIN_SYSTEM_CONTROLS)) return;
        try {
            FileManager.saveData("students.dat",   system.getStudentRepo());
            FileManager.saveData("courses.dat",    system.getCourseRepo());
            FileManager.saveData("classrooms.dat", system.getClassroomRepo());
            FileManager.saveData("facilities.dat", system.getFacilityRepo());
            FileManager.saveData("teachers.dat",   system.getTeacherRepo());  // FIX: was missing
            append("All repositories saved to .dat files.");
        } catch (Exception ex) {
            append("Save error: " + ex.getMessage());
        }
    }

    private void showLogs() {
        if (!system.getAccessManager().requirePermission(this, Permission.ADMIN_SYSTEM_CONTROLS)) return;
        StringBuilder sb = new StringBuilder();
        sb.append("--- Notifications ---\n");
        for (String s : system.getNotificationManager().getNotificationLog()) sb.append(s).append("\n");
        sb.append("\n--- Incidents ---\n");
        for (String s : system.getSystemIncidentLog()) sb.append(s).append("\n");
        logArea.setText(sb.toString());
    }

    private void restoreBackup() {
        if (!system.getAccessManager().requirePermission(this, Permission.ADMIN_SYSTEM_CONTROLS)) return;
        JFileChooser ch = new JFileChooser(new File("backups"));
        int r = ch.showOpenDialog(this);
        if (r != JFileChooser.APPROVE_OPTION) return;
        File src = ch.getSelectedFile();
        if (src == null) return;
        String name = src.getName();
        try {
            if (name.startsWith("students")) {
                @SuppressWarnings("unchecked")
                CampusRepository<model.academic.Student> repo =
                        (CampusRepository<model.academic.Student>) FileManager.loadData(src.getAbsolutePath());
                if (repo != null) {
                    system.getStudentRepo().clear();
                    for (model.academic.Student s : repo.getAll()) system.getStudentRepo().add(s);
                }
            } else if (name.startsWith("courses")) {
                @SuppressWarnings("unchecked")
                CampusRepository<model.academic.Course> repo =
                        (CampusRepository<model.academic.Course>) FileManager.loadData(src.getAbsolutePath());
                if (repo != null) {
                    system.getCourseRepo().clear();
                    for (model.academic.Course c : repo.getAll()) system.getCourseRepo().add(c);
                }
            } else if (name.startsWith("teachers")) {
                @SuppressWarnings("unchecked")
                CampusRepository<model.academic.Teacher> repo =
                        (CampusRepository<model.academic.Teacher>) FileManager.loadData(src.getAbsolutePath());
                if (repo != null) {
                    system.getTeacherRepo().clear();
                    for (model.academic.Teacher t : repo.getAll()) system.getTeacherRepo().add(t);
                }
            } else {
                JOptionPane.showMessageDialog(this,
                        "Select a students_backup_*.dat, courses_backup_*.dat, or teachers_backup_*.dat file.",
                        "Restore", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            append("Restored from " + src.getAbsolutePath());
        } catch (Exception ex) {
            append("Restore failed: " + ex.getMessage());
        }
    }

    private void append(String s) {
        logArea.append(s + "\n");
    }
}