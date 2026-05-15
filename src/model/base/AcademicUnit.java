package model.base;

public abstract class AcademicUnit extends CampusEntity {
    protected int numberOfStudents;
    protected int numberOfStaff;
    protected double equipmentCost;

    protected AcademicUnit(String entityId, String name, String location, String status, int numberOfStudents, int numberOfStaff, double equipmentCost) {
        super(entityId, name, location, status);
        this.numberOfStudents = numberOfStudents;
        this.numberOfStaff = numberOfStaff;
        this.equipmentCost = equipmentCost;
    }


    public double calculateOperationalCost() {
        return (numberOfStudents * 10) + equipmentCost;
    }

    public int getNumberOfStudents() {
        return numberOfStudents;
    }

    public int getNumberOfStaff() {
        return numberOfStaff;
    }

    public double getEquipmentCost() {
        return equipmentCost;
    }

    public String toString() {
        return super.toString() +
                " | Students: " + numberOfStudents +
                " | Staff: " + numberOfStaff +
                " | EquipmentCost: " + equipmentCost;
    }
}