package gui.panels;

import main.CampusSystem;
import service.Permission;

import javax.swing.*;
import java.awt.*;

/**
 * Admin: security & emergency centre — view logs, trigger alerts, notify services.
 */
public class SecurityEmergencyPanel extends JPanel {

    private final CampusSystem system;
    private JTextArea logArea;

    public SecurityEmergencyPanel(CampusSystem system) {
        this.system = system;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel title = new JLabel("Security & Emergency Management");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        add(title, BorderLayout.NORTH);

        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));

        JTextField custom = new JTextField(40);
        JButton medical = new JButton("Trigger Medical Emergency (Demo)");
        medical.setBackground(new Color(220, 53, 69));
        medical.setForeground(Color.WHITE);
        medical.addActionListener(e -> {
            if (!system.getAccessManager().requirePermission(this, Permission.ADMIN_SECURITY_EMERGENCY)) return;
            system.triggerMedicalEmergency("Medical demo from admin panel.");
            refreshLogs();
            JOptionPane.showMessageDialog(this, "SecurityService and HealthCenter notified.", "Emergency",
                    JOptionPane.WARNING_MESSAGE);
        });

        JButton securityAlert = new JButton("Notify SecurityService");
        securityAlert.addActionListener(e -> {
            if (!system.getAccessManager().requirePermission(this, Permission.ADMIN_SECURITY_EMERGENCY)) return;
            String msg = custom.getText().trim().isEmpty() ? "General security alert" : custom.getText().trim();
            system.getSecurityService().logIncident(msg);
            system.logSystemIncident("Security alert: " + msg);
            system.getNotificationManager().sendNotification(system.getSecurityService(), msg);
            refreshLogs();
        });

        JButton healthAlert = new JButton("Notify HealthCenter");
        healthAlert.addActionListener(e -> {
            if (!system.getAccessManager().requirePermission(this, Permission.ADMIN_SECURITY_EMERGENCY)) return;
            String msg = custom.getText().trim().isEmpty() ? "Health center advisory" : custom.getText().trim();
            system.getHealthCenter().addPatientLog("ADVISORY: " + msg);
            system.getNotificationManager().sendNotification(system.getHealthCenter(), msg);
            refreshLogs();
        });

        JButton refresh = new JButton("Refresh Logs");
        refresh.addActionListener(e -> refreshLogs());

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btns.add(custom);
        btns.add(securityAlert);
        btns.add(healthAlert);
        btns.add(medical);
        btns.add(refresh);

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.add(btns, BorderLayout.NORTH);
        wrap.add(new JScrollPane(logArea), BorderLayout.CENTER);
        add(wrap, BorderLayout.CENTER);

        refreshLogs();
    }

    private void refreshLogs() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== System incident log ===\n");
        for (String s : system.getSystemIncidentLog())
            sb.append(s).append("\n");
        sb.append("\n=== SecurityService incidents ===\n");
        for (String s : system.getSecurityService().getIncidentLogs())
            sb.append(s).append("\n");
        sb.append("\n=== HealthCenter patient logs ===\n");
        for (String s : system.getHealthCenter().getPatientLogs())
            sb.append(s).append("\n");
        logArea.setText(sb.toString());
    }
}
