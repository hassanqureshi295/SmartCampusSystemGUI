package gui.panels;

import main.CampusSystem;
import model.base.Facility;
import model.facility.Hostel;
import model.service.TransportService;

import javax.swing.*;
import java.awt.*;

/**
 * Admin dashboard overview — aggregate campus metrics.
 */
public class AdminOverviewPanel extends JPanel {

    private final CampusSystem system;

    private JLabel studentsLbl, teachersLbl, coursesLbl, facilitiesLbl;
    private JLabel transportLbl, hostelLbl, alertsLbl;

    public AdminOverviewPanel(CampusSystem system) {
        this.system = system;
        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel title = new JLabel("Dashboard Overview");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
        add(title, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(4, 2, 16, 16));
        studentsLbl   = metric("Total Students");
        teachersLbl   = metric("Total Teachers");
        coursesLbl    = metric("Total Courses");
        facilitiesLbl = metric("Active Facilities");
        transportLbl  = metric("Transport Usage");
        hostelLbl     = metric("Hostel Occupancy");
        alertsLbl     = metric("Emergency / Alerts");

        grid.add(wrapCard("Students", studentsLbl));
        grid.add(wrapCard("Teachers", teachersLbl));
        grid.add(wrapCard("Courses", coursesLbl));
        grid.add(wrapCard("Facilities", facilitiesLbl));
        grid.add(wrapCard("Transport", transportLbl));
        grid.add(wrapCard("Hostel", hostelLbl));
        grid.add(wrapCard("System Alerts", alertsLbl));
        grid.add(wrapCard(" ", new JLabel(" ")));

        add(grid, BorderLayout.CENTER);

        JButton refresh = new JButton("Refresh Overview");
        refresh.addActionListener(e -> refreshAll());
        JPanel south = new JPanel(new FlowLayout(FlowLayout.LEFT));
        south.add(refresh);
        add(south, BorderLayout.SOUTH);

        refreshAll();
    }

    private JLabel metric(String title) {
        JLabel v = new JLabel("—");
        v.setFont(v.getFont().deriveFont(Font.BOLD, 22f));
        v.setForeground(utils.Theme.PRIMARY);
        return v;
    }

    private JPanel wrapCard(String heading, JLabel value) {
        JPanel p = new JPanel(new BorderLayout(4, 4));
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(utils.Theme.BORDER),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)));
        p.setBackground(utils.Theme.PANEL_BG);
        JLabel h = new JLabel(heading);
        h.setForeground(utils.Theme.TEXT_MUTED);
        p.add(h, BorderLayout.NORTH);
        p.add(value, BorderLayout.CENTER);
        return p;
    }

    public void refreshAll() {
        studentsLbl.setText(String.valueOf(system.getStudentRepo().size()));
        teachersLbl.setText(String.valueOf(system.getTeacherRepo().size()));
        coursesLbl.setText(String.valueOf(system.getCourseRepo().size()));

        int fac = 0;
        for (Facility f : system.getFacilityRepo().getAll()) {
            if (f.checkAvailability()) fac++;
        }
        facilitiesLbl.setText(system.getFacilityRepo().size() + " total (" + fac + " available)");

        TransportService tr = system.getTransportService();
        transportLbl.setText(tr.getRoutes().size() + " routes | Peak: " + tr.getPeakHours());

        Hostel h = firstHostel();
        if (h != null) {
            hostelLbl.setText(String.format("%.1f%% occupied (%d/%d rooms)",
                    h.getOccupancyRate(), h.getResidentCount(),
                    h.getResidentCount() + h.getAvailableRooms()));
        } else {
            hostelLbl.setText("No hostel registered");
        }

        int hc = system.getHealthCenter().getPatientLogs().size();
        int sec = system.getSecurityService().getIncidentLogs().size();
        alertsLbl.setText("Health logs: " + hc + " | Security incidents: " + sec);
    }

    private Hostel firstHostel() {
        for (Facility f : system.getFacilityRepo().getAll())
            if (f instanceof Hostel) return (Hostel) f;
        return null;
    }
}
