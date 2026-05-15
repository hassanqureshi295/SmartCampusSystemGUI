package model.service;

import model.base.ServiceUnit;
import java.util.ArrayList;
import interfaces.Notifiable;

public class SecurityService extends ServiceUnit implements Notifiable {
    
    private String securityID;
    private int numOfGuards;
    private boolean emergencyActive;
    private ArrayList<String> incidentLogs;

    public SecurityService(String entityID, String name, String location, String status,
            int serviceHours, int staffCount,
            String securityID, int numberOfGuards) {

        super(entityID, name, location, status, serviceHours, staffCount);

        this.securityID = securityID;
        this.numOfGuards = numberOfGuards;
        this.emergencyActive = false;
        this.incidentLogs = new ArrayList<>();
    }

    public void handleEmergency(String incident){
        emergencyActive = true;
        incidentLogs.add(incident);
    }

    public void resolveEmergency(){
        emergencyActive = false;
    }

    public void logIncident(String incident){
        incidentLogs.add(incident);
    }

    public ArrayList<String> getIncidentLogs() {
        return incidentLogs;
    }

    public void sendNotification(String message) {
        System.out.println("SECURITY ALERT: " + message);
    }

    public String toString() {
        return super.toString() +
                " | SecurityID: " + securityID +
                " | Guards: " + numOfGuards +
                " | Emergency: " + emergencyActive;
    }

}