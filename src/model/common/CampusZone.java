package model.common;

import model.base.Facility;
import model.base.ServiceUnit;

import java.io.Serializable;
import java.util.ArrayList;


public class CampusZone implements Serializable {

    private String zoneID;
    private String zoneName;
    private String status;

    private ArrayList<Facility> facilities;
    private ArrayList<ServiceUnit> services;

    private String description;

    public CampusZone(String zoneID, String zoneName, String description, String status) {
        this.zoneID = zoneID;
        this.zoneName = zoneName;
        this.description = description;
        this.status = status;

        facilities = new ArrayList<>();
        services = new ArrayList<>();
    }

    public void addFacility(Facility f) {
        if (f != null && !facilities.contains(f)) {
            facilities.add(f);
        }
    }

    public void addService(ServiceUnit s) {
        if (s != null && !services.contains(s)) {
            services.add(s);
        }
    }

    public String getDescription(){ return this.description; }
    public void setDescription(String text){
        if (text != null){
            this.description = text;
        }
    }

    @Override
    public String toString() {
        return zoneID + " | " + zoneName +
                " | Facilities: " + facilities.size() +
                " | Services: " + services.size();
    }
}