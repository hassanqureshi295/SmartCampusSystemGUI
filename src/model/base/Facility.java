package model.base;

public abstract class Facility extends CampusEntity {

    protected double  maintenanceCost;
    protected int     usageFrequency;
    protected boolean isAvailable;
    private static int totalFacilities = 0;

    protected Facility(String entityID, String name, String location, String status,
                       double maintenanceCost, int usageFrequency, boolean isAvailable) {
        super(entityID, name, location, status);
        this.maintenanceCost = maintenanceCost;
        this.usageFrequency  = usageFrequency;
        this.isAvailable     = isAvailable;
        totalFacilities++;
    }

    @Override
    public double calculateOperationalCost() {
        return maintenanceCost + (usageFrequency * 20);
    }

    public boolean checkAvailability() {
        return isAvailable && status.equalsIgnoreCase("active");
    }

    public void setAvailability(boolean available) {
        this.isAvailable = available;
    }

    public double getMaintenanceCost() { return maintenanceCost; }
    public int    getUsageFrequency()  { return usageFrequency;  }

    public static int  getTotalFacitlites() { return totalFacilities; }
    public static void increaseUsage()      { totalFacilities++;      }

    @Override
    public String toString() {
        return super.toString()
                + " | Maintenance: "  + maintenanceCost
                + " | UsageFreq: "    + usageFrequency
                + " | Available: "    + isAvailable;
    }
}
