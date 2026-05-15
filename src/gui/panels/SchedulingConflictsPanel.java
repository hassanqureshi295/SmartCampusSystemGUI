package gui.panels;

import main.CampusSystem;
import model.academic.Course;
import service.Permission;

import javax.swing.*;
import java.awt.*;

/**
 * Shows scheduling conflicts and suggested alternate time slots.
 */
public class SchedulingConflictsPanel extends JPanel {

    private final CampusSystem system;
    private JTextArea area;

    public SchedulingConflictsPanel(CampusSystem system) {
        this.system = system;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(new JLabel("Scheduling Conflicts & Suggestions"), BorderLayout.NORTH);

        area = new JTextArea();
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));

        JButton run = new JButton("Analyze");
        run.addActionListener(e -> runAnalysis());
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(run);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(area), BorderLayout.CENTER);
        runAnalysis();
    }

    private void runAnalysis() {
        boolean admin = system.getAccessManager().hasPermission(Permission.ADMIN_TIMETABLE_ADVANCED);
        boolean teacher = system.getAccessManager().hasPermission(Permission.TEACHER_VIEW_CONFLICTS);
        if (!admin && !teacher) {
            area.setText("You do not have access to conflict analysis.");
            return;
        }

        if (system.getScheduler() == null) {
            area.setText("Scheduler not initialized.");
            return;
        }

        StringBuilder sb = new StringBuilder();
        java.util.List<String> conflicts = system.getScheduler().analyzeConflicts();
        if (conflicts.isEmpty()) sb.append("No teacher/classroom slot conflicts detected.\n\n");
        else {
            sb.append("--- Conflicts ---\n");
            for (String c : conflicts) sb.append(c).append("\n");
            sb.append("\n");
        }

        sb.append("--- Alternate slot suggestions (global pool) ---\n");
        for (Course c : system.getCourseRepo().getAll()) {
            sb.append(c.getCourseID()).append(": ");
            sb.append(String.join(", ", system.getScheduler().suggestAlternateSlots(c)));
            sb.append("\n");
        }

        if (!admin) {
            sb.append("\n(Teacher view: consult Timetable for authoritative room assignments.)\n");
        }

        area.setText(sb.toString());
    }
}
