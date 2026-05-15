package model.facility;

import model.base.Facility;
import java.util.ArrayList;

public class Cafeteria extends Facility {

    private ArrayList<String> menuItems;
    private int seatingCapacity;
    private double averageCostPerMeal;

    public Cafeteria(String id, String name, String location, String status,
                     double maintenanceCost, int usageFrequency, boolean isAvailable,
                     int seatingCapacity, double averageCostPerMeal) {

        super(id, name, location, status, maintenanceCost, usageFrequency, isAvailable);

        this.menuItems = new ArrayList<>();
        this.seatingCapacity = seatingCapacity;
        this.averageCostPerMeal = averageCostPerMeal;
    }


    public void addMenuItem(String item) {
        if (item != null && !menuItems.contains(item)) {
            menuItems.add(item);
        }
    }

    public void removeMenuItem(String item) {
        menuItems.remove(item);
    }

    public ArrayList<String> getMenuItems() {
        return menuItems;
    }

    public int getMenuSize() {
        return menuItems.size();
    }


    public String getSeatingStatus(int currentPeople) {
        int remaining = seatingCapacity - currentPeople;

        if (remaining > 0) {
            return "Seats available: " + remaining;
        } else {
            return "Cafeteria is full";
        }
    }


    public double estimateDailyRevenue(int customers) {
        return customers * averageCostPerMeal;
    }

    public String toString() {
        return super.toString() +
                " | Menu Items: " + menuItems.size() +
                " | Seats: " + seatingCapacity +
                " | Avg Cost: " + averageCostPerMeal;
    }
}