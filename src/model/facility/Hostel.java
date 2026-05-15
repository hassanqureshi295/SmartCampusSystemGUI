package model.facility;

import model.base.Facility;
import model.academic.Student;

import java.util.ArrayList;

public class Hostel extends Facility {

    private int totalRooms;
    private int occupiedRooms;
    private ArrayList<Student> residents;

    public Hostel(String id, String name, String location, String status,
                  double maintenanceCost, int usageFrequency, boolean isAvailable,
                  int totalRooms) {

        super(id, name, location, status, maintenanceCost, usageFrequency, isAvailable);

        this.totalRooms = totalRooms;
        this.occupiedRooms = 0;
        this.residents = new ArrayList<>();
    }

    public void allocateRoom(Student student) {
        if (student != null && occupiedRooms < totalRooms && !residents.contains(student)) {
            residents.add(student);
            occupiedRooms++;
        }
    }

    public void vacateRoom(Student student) {
        if (residents.remove(student)) {
            occupiedRooms--;
        }
    }

    public int getAvailableRooms() {
        return totalRooms - occupiedRooms;
    }

    public double getOccupancyRate() {
        return (occupiedRooms * 100.0) / totalRooms;
    }

    public int getResidentCount() {
        return residents.size();
    }

    public boolean hasResident(Student student) {
        return student != null && residents.contains(student);
    }

    public String toString() {
        return super.toString() +
                " | Rooms: " + occupiedRooms + "/" + totalRooms +
                " | Occupancy: " + getOccupancyRate() + "%";
    }
}