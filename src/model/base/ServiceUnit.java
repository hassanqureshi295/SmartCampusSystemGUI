package model.base;

public abstract class ServiceUnit extends CampusEntity {

    protected int serviceHours;
    protected int staffCount;

    protected ServiceUnit(String entityID, String name, String location, String status,
                       int serviceHours, int staffCount) {

        super(entityID, name, location, status);
        this.serviceHours = serviceHours;
        this.staffCount = staffCount;
    }

    public double calculateOperationalCost() {
        return serviceHours * staffCount * 5;
    }

    public String getServiceStatus() {
        return status;
    }

    public int getServiceHours() {
        return serviceHours;
    }

    public int getStaffCount() {
        return staffCount;
    }

    public String toString() {
        return super.toString() +
                " | ServiceHours: " + serviceHours +
                " | StaffCount: " + staffCount;
    }
}