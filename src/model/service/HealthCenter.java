package model.service;

import model.base.ServiceUnit;
import java.util.ArrayList;
import interfaces.Notifiable;

public class HealthCenter extends ServiceUnit implements Notifiable {

    private String centerID;
    private int numOfDoctors;
    private boolean emergencyActive;
    private ArrayList<String> patientLogs;

    public HealthCenter(String entityID, String name, String location, String status,
                        int serviceHours, int staffCount,
                        String centerID, int numOfDoctors) {

        super(entityID, name, location, status, serviceHours, staffCount);

        this.centerID = centerID;
        this.numOfDoctors = numOfDoctors;
        this.emergencyActive = false;
        this.patientLogs = new ArrayList<>();
    }


    public void handleEmergency(String caseDetails) {
        emergencyActive = true;
        patientLogs.add("EMERGENCY: " + caseDetails);
        updateStatus("EMERGENCY");
    }

    public void resolveEmergency() {
        emergencyActive = false;
        updateStatus("ACTIVE");
    }


    public void addPatientLog(String log) {
        patientLogs.add(log);
    }

    public ArrayList<String> getPatientLogs() {
        return patientLogs;
    }


    public void sendNotification(String message) {
        System.out.println("HEALTH CENTER ALERT: " + message);
    }

    public double calculateOperationalCost() {
        return getServiceHours() * getStaffCount() * numOfDoctors * 4;
    }

    public String toString() {
        return super.toString() +
                " | CenterID: " + centerID +
                " | Doctors: " + numOfDoctors +
                " | Emergency: " + emergencyActive +
                " | Logs: " + patientLogs.size();
    }
}