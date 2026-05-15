package gui.panels;

import main.CampusSystem;
import model.service.TransportService;
import service.Permission;

import javax.swing.*;
import java.awt.*;

/**
 * Admin transport routes and peak-hour routing (simulated).
 */
public class TransportPanel extends JPanel {

    private final CampusSystem system;
    private DefaultListModel<String> routeModel;
    private JTextField routeField;
    private JTextArea reportArea;

    public TransportPanel(CampusSystem system) {
        this.system = system;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(new JLabel("Transport Management"), BorderLayout.NORTH);

        routeModel = new DefaultListModel<>();
        JList<String> list = new JList<>(routeModel);
        JScrollPane scroll = new JScrollPane(list);
        scroll.setBorder(BorderFactory.createTitledBorder("Routes"));

        routeField = new JTextField(24);
        JButton addBtn = new JButton("Add Route");
        addBtn.addActionListener(e -> addRoute());
        JButton removeBtn = new JButton("Remove Selected");
        removeBtn.addActionListener(e -> {
            if (!system.getAccessManager().requirePermission(this, Permission.ADMIN_TRANSPORT)) return;
            int i = list.getSelectedIndex();
            if (i >= 0) {
                system.getTransportService().removeRoute(routeModel.get(i));
                refresh();
            }
        });
        JButton peakBtn = new JButton("Toggle Manual Peak-Hour");
        peakBtn.addActionListener(e -> {
            if (!system.getAccessManager().requirePermission(this, Permission.ADMIN_TRANSPORT)) return;
            TransportService tr = system.getTransportService();
            if (tr.isManualOverride()) {
                tr.setManualOverride(false);
                appendReport("Manual override disabled. Resuming automatic scheduling.");
            } else {
                String msg = tr.applyPeakHourRouting();
                appendReport(msg);
                system.getNotificationManager().systemAlert(msg);
            }
        });
        JButton reportBtn = new JButton("View Transport Report");
        reportBtn.addActionListener(e -> {
            if (!system.getAccessManager().requirePermission(this, Permission.ADMIN_TRANSPORT)) return;
            TransportService tr = system.getTransportService();
            StringBuilder sb = new StringBuilder();
            sb.append("Service: ").append(tr.getName()).append("\n");
            sb.append("Simulated Time: ").append(tr.getSimTime()).append("\n");
            sb.append("Manual Override: ").append(tr.isManualOverride()).append("\n");
            sb.append("Peak hours: ").append(tr.getPeakHours()).append("\n");
            sb.append("Routes (").append(tr.getRoutes().size()).append("):\n");
            for (String r : tr.getRoutes()) sb.append("  • ").append(r).append("\n");
            appendReport(sb.toString());
        });

        JPanel northForm = new JPanel(new FlowLayout(FlowLayout.LEFT));
        northForm.add(routeField);
        northForm.add(addBtn);
        northForm.add(removeBtn);
        northForm.add(peakBtn);
        northForm.add(reportBtn);

        JPanel center = new JPanel(new BorderLayout());
        center.add(northForm, BorderLayout.NORTH);
        center.add(scroll, BorderLayout.CENTER);

        reportArea = new JTextArea(8, 40);
        reportArea.setEditable(false);
        reportArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        center.add(new JScrollPane(reportArea), BorderLayout.SOUTH);

        add(center, BorderLayout.CENTER);
        
        // Refresh timer for UI
        new Timer(1000, e -> refresh()).start();
        refresh();
    }

    private void addRoute() {
        if (!system.getAccessManager().requirePermission(this, Permission.ADMIN_TRANSPORT)) return;
        String r = routeField.getText().trim();
        if (r.isEmpty()) return;
        system.getTransportService().addRoute(r);
        routeField.setText("");
        refresh();
        system.getNotificationManager().systemAlert("Transport route added: " + r);
    }

    private void refresh() {
        routeModel.clear();
        for (String r : system.getTransportService().getRoutes()) routeModel.addElement(r);
        
        // Update Title
        TransportService tr = system.getTransportService();
        setBorder(BorderFactory.createTitledBorder("Transport Management | Time: " + tr.getSimTime() + (tr.isManualOverride() ? " [MANUAL OVERRIDE]" : "")));
    }

    private void appendReport(String s) {
        reportArea.setText(s);
    }
}
