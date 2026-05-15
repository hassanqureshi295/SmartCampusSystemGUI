package model.academic;

import model.base.AcademicUnit;

public class Classroom extends AcademicUnit {

    private int     capacity;
    private boolean isAvailable;
    private String  roomType;
    private java.util.Map<String, Course> slotAssignments = new java.util.HashMap<>();

    public Classroom(String entityId, String name, String location, String status,
                     int numberOfStudents, int numberOfStaff, double equipmentCost,
                     int capacity, String roomType) {

        super(entityId, name, location, status, numberOfStudents, numberOfStaff, equipmentCost);
        this.capacity      = capacity;
        this.roomType      = roomType;
        this.isAvailable   = true;
    }

    @Override
    public double calculateOperationalCost() {
        return (capacity * 5) + equipmentCost;
    }

    // ---- getters ----
    public int    getCapacity()      { return capacity;      }
    public String getRoomType()      { return roomType;      }
    public boolean isAvailable()     { return isAvailable;   }
    public Course getCurrentCourse() { return slotAssignments.isEmpty() ? null : slotAssignments.values().iterator().next(); }
    public Course getCourse(String slot) { return slotAssignments.get(slot); }
    public java.util.List<Course> getAllCourses() { return new java.util.ArrayList<>(slotAssignments.values()); }

    public boolean isAvailable(String slot) {
        return isAvailable && !slotAssignments.containsKey(slot);
    }

    // ---- booking ----
    public boolean bookClassroom(String slot, Course course) {
        if (isAvailable && !slotAssignments.containsKey(slot) && course != null) {
            slotAssignments.put(slot, course);
            this.status        = "ACTIVE";
            return true;
        }
        return false;
    }
    
    // backward compatibility
    public boolean bookClassroom(Course course) {
        return bookClassroom(course.getTimeSlot() == null ? "TBD" : course.getTimeSlot(), course);
    }

    public void freeClassroom(String slot) {
        slotAssignments.remove(slot);
    }

    public void freeClassroom() {
        slotAssignments.clear();
        this.status        = "ACTIVE";
    }

    public void markUnavailable() { this.isAvailable = false; }
    public void markAvailable()   { this.isAvailable = true;  }

    @Override
    public String toString() {
        return super.toString()
                + " | Capacity: " + capacity
                + " | Type: "     + roomType
                + " | Available: " + isAvailable;
    }
}
