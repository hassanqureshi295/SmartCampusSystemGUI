package model.academic;

import model.base.AcademicUnit;

public class Lab extends AcademicUnit {
        private int capacity;
        private int numberOfComputers;
        private boolean isAvailable;

        public Lab(String entityId, String name, String location, String status,
                        int numberOfStudents, int numberOfStaff, double equipmentCost,
                        int capacity, int numberOfComputers) {

                super(entityId, name, location, status,
                                numberOfStudents, numberOfStaff, equipmentCost);

                this.capacity = capacity;
                this.numberOfComputers = numberOfComputers;
                this.isAvailable = true;
        }

        public boolean isAvailable() {
                return isAvailable;
        }

        public boolean bookLab() {
                if (isAvailable) {
                        isAvailable = false;
                        return true;
                }
                return false;
        }

        public void freeLab() {
                isAvailable = true;
        }

        public double calculateOperationalCost() {
                return equipmentCost + (numberOfComputers * 10);
        }

        public String toString() {
                return super.toString() +
                                " | Lab Capacity: " + capacity +
                                " | Computers: " + numberOfComputers;
        }
}