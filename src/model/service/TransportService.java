package model.service;

import model.base.ServiceUnit;
import java.util.ArrayList;
import interfaces.Schedulable;

public class TransportService extends ServiceUnit implements Schedulable {

    private String transportID;
    private int numberOfBuses;
    private String peakHours;
    private boolean serviceActive;
    private ArrayList<String> routes;
    private ArrayList<String> normalRoutes;
    private ArrayList<String> peakRoutes;

    private int simHour = 6;
    private int simMinute = 0;
    private boolean isPeakActive = false;
    private boolean manualOverride = false;
    private transient javax.swing.Timer timeSimTimer;

    public TransportService(String entityID, String name, String location, String status,
                            int serviceHours, int staffCount,
                            String transportID, int numberOfBuses, String peakHours) {

        super(entityID, name, location, status, serviceHours, staffCount);

        this.transportID = transportID;
        this.numberOfBuses = numberOfBuses;
        this.peakHours = peakHours;
        this.serviceActive = true;
        this.routes = new ArrayList<>();
        this.normalRoutes = new ArrayList<>();
        this.peakRoutes = new ArrayList<>();
        
        setupSimulation();
    }
    
    private void setupSimulation() {
        // 1 day = 12 mins -> 1 hour = 30 seconds -> 1 min = 500ms
        timeSimTimer = new javax.swing.Timer(500, e -> {
            if (!serviceActive) return;
            simMinute++;
            if (simMinute >= 60) {
                simMinute = 0;
                simHour++;
                if (simHour >= 24) simHour = 0;
            }
            checkPeakHours();
        });
    }

    public String getSimTime() {
        return String.format("%02d:%02d", simHour, simMinute);
    }

    public void addRoute(String route) {
        if (route != null && !normalRoutes.contains(route)) {
            normalRoutes.add(route);
            if (!isPeakActive) routes.add(route);
        }
    }

    public void addPeakRoute(String route) {
        if (route != null && !peakRoutes.contains(route)) {
            peakRoutes.add(route);
            if (isPeakActive) routes.add(route);
        }
    }

    public void removeRoute(String route) {
        routes.remove(route);
        normalRoutes.remove(route);
        peakRoutes.remove(route);
    }

    public ArrayList<String> getRoutes() {
        return routes;
    }

    public void setManualOverride(boolean override) {
        this.manualOverride = override;
        checkPeakHours();
    }

    public boolean isManualOverride() { return manualOverride; }

    /** Applies peak-hour routing adjustments (simulated). */
    public String applyPeakHourRouting() {
        manualOverride = true;
        isPeakActive = true;
        routes.clear();
        routes.addAll(peakRoutes);
        String msg = "Manual Override: Peak-hour routing active — using peak routes.";
        System.out.println(msg);
        return msg;
    }
    
    private void checkPeakHours() {
        if (manualOverride) return;
        
        boolean shouldBePeak = (simHour >= 7 && simHour < 9) || (simHour >= 14 && simHour < 16);
        if (shouldBePeak && !isPeakActive) {
            isPeakActive = true;
            routes.clear();
            routes.addAll(peakRoutes);
            System.out.println("[Time " + getSimTime() + "] Entering Peak Hours. Switching to peak routes.");
        } else if (!shouldBePeak && isPeakActive) {
            isPeakActive = false;
            routes.clear();
            routes.addAll(normalRoutes);
            System.out.println("[Time " + getSimTime() + "] Ending Peak Hours. Switching to normal routes.");
        }
    }

    public String getPeakHours() {
        return peakHours;
    }

    public void startService() {
        serviceActive = true;
        updateStatus("ACTIVE");
        if (timeSimTimer != null && !timeSimTimer.isRunning()) timeSimTimer.start();
    }

    public void stopService() {
        serviceActive = false;
        updateStatus("INACTIVE");
        if (timeSimTimer != null) timeSimTimer.stop();
    }

    public void generateSchedule() {
        System.out.println("Transport Schedule | Peak Hours: " + peakHours +
                " | Buses: " + numberOfBuses +
                " | Routes: " + routes.size());
    }

    public String toString() {
        return super.toString() +
                " | TransportID: " + transportID +
                " | Buses: " + numberOfBuses +
                " | Routes: " + routes.size() +
                " | Active: " + serviceActive;
    }
}