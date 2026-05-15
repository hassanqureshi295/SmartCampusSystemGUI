package service;

import model.academic.Course;
import model.academic.Classroom;
import model.academic.Student;
import model.academic.Teacher;
import model.user.Admin;
import interfaces.Notifiable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Scheduler {

    private static final String[] DEFAULT_SLOTS = {
            "Mon 08-10", "Mon 10-12", "Mon 14-16",
            "Tue 08-10", "Tue 10-12", "Tue 14-16",
            "Wed 08-10", "Wed 10-12", "Wed 14-16",
            "Thur 08-10", "Thur 10-12", "Thur 14-16",
            "Fri 08-10", "Fri 10-12", "Fri 14-16",
            "Sat 08-10", "Sat 10-12", "Sat 14-16"
    };

    // FIX: these are now the LIVE lists from the repo, not snapshots
    private final ArrayList<Course>    courses;
    private final ArrayList<Classroom> classrooms;
    private final NotificationManager  notificationManager;
    private final Admin                admin;

    public Scheduler(ArrayList<Course> courses,
                     ArrayList<Classroom> classrooms,
                     NotificationManager notificationManager,
                     Admin admin) {
        this.courses             = courses;
        this.classrooms          = classrooms;
        this.notificationManager = notificationManager;
        this.admin               = admin;
    }

    public void generateSchedule() {
        System.out.println("\n===== GENERATING SCHEDULE =====");
        resetSchedule();

        int slotIndex = 0;
        for (Course course : courses) {
            if (course == null) continue;
            String slot = DEFAULT_SLOTS[slotIndex % DEFAULT_SLOTS.length];
            slotIndex++;
            assignToCourse(course, slot);
        }

        for (String conflict : analyzeConflicts()) {
            notificationManager.systemAlert("Schedule conflict: " + conflict);
        }

        System.out.println("=================================\n");
    }

    /**
     * FIX: Schedules a single newly added course without resetting everything else.
     * Called by CoursePanel immediately after adding a course to the repo.
     */
    public void scheduleNewCourse(Course course) {
        if (course == null) return;

        // pick next unused slot
        ArrayList<String> usedSlots = new ArrayList<>();
        for (Course c : courses) {
            if (c != course && c.getTimeSlot() != null && !c.getTimeSlot().equals("TBD"))
                usedSlots.add(c.getTimeSlot());
        }
        String slot = "TBD";
        for (String s : DEFAULT_SLOTS) {
            if (!usedSlots.contains(s)) { slot = s; break; }
        }

        assignToCourse(course, slot);
    }

    /** Shared logic: find a free room, book it, set the schedule on the course. */
    private void assignToCourse(Course course, String slot) {
        course.setTimeSlot(slot);
        Classroom room = findAvailable(slot);
        if (room != null && room.bookClassroom(slot, course)) {
            course.assignClassroom(room);
            course.setSchedule(slot + " @ " + room.getName());
            System.out.println("Assigned: " + course.getCourseName() + " -> " + room.getName() + " | " + slot);
            notificationManager.sendNotification(admin,
                    "Course " + course.getCourseName() + " scheduled " + slot + " in " + room.getName());
        } else {
            course.setSchedule("Not Assigned");
            course.setTimeSlot("TBD");
            System.out.println("No available classroom for: " + course.getCourseName());
            notificationManager.sendNotification(admin,
                    "Scheduling failed for: " + course.getCourseName());
        }
    }

    public void handleClassroomFailure(Classroom failedRoom) {
        if (failedRoom == null) return;

        System.out.println("\n===== CLASSROOM FAILURE: " + failedRoom.getName() + " =====");
        failedRoom.markUnavailable();
        failedRoom.updateStatus("INACTIVE");

        notificationManager.sendNotification(admin,
                "Classroom " + failedRoom.getName() + " became unavailable.");

        java.util.List<Course> affectedCourses = failedRoom.getAllCourses();
        if (affectedCourses.isEmpty()) {
            System.out.println("No course was assigned — nothing to reschedule.");
            System.out.println("=================================================\n");
            return;
        }

        for (Course affected : affectedCourses) {
            notifyStakeholdersClassroomIssue(failedRoom, affected, "Room became unavailable — rescheduling.");

            affected.assignClassroom(null);
            affected.setSchedule("Not Assigned");

            String slot = affected.getTimeSlot() != null && !affected.getTimeSlot().equals("TBD")
                    ? affected.getTimeSlot()
                    : DEFAULT_SLOTS[0];
            affected.setTimeSlot(slot);

            Classroom newRoom = findAvailable(slot);
            if (newRoom != null && newRoom.bookClassroom(slot, affected)) {
                affected.assignClassroom(newRoom);
                affected.setSchedule(slot + " @ " + newRoom.getName() + " (rescheduled)");
                System.out.println("Rescheduled: " + affected.getCourseName() + " -> " + newRoom.getName());
                notificationManager.sendNotification(admin,
                        "Course " + affected.getCourseName() + " rescheduled to " + newRoom.getName());
                notifyStakeholdersClassroomIssue(newRoom, affected,
                        "Your class was moved to " + newRoom.getName() + " (" + slot + ").");
            } else {
                System.out.println("No replacement room available for: " + affected.getCourseName());
                notificationManager.sendNotification(admin,
                        "Rescheduling failed for: " + affected.getCourseName());
                notifyStakeholdersClassroomIssue(null, affected,
                        "No alternate room available yet — please await admin notice.");
            }
        }
        failedRoom.freeClassroom();

        System.out.println("=================================================\n");
    }

    private void notifyStakeholdersClassroomIssue(Classroom room, Course course, String message) {
        Teacher t = course.getInstructor();
        if (t instanceof Notifiable) {
            notificationManager.sendNotification((Notifiable) t,
                    course.getCourseName() + ": " + message);
        }
        int n = course.getStudentCount();
        notificationManager.systemAlert("Students enrolled in " + course.getCourseName()
                + " (" + n + "): " + message);
        for (Student s : new ArrayList<>(course.getStudents())) {
            notificationManager.systemAlert("Student " + s.getName() + " (" + s.getUserId() + "): " + message);
        }
    }

    public ArrayList<String> analyzeConflicts() {
        ArrayList<String> issues = new ArrayList<>();

        Map<String, Course> roomSlot = new HashMap<>();
        for (Course c : courses) {
            if (c == null) continue;
            Classroom r = c.getAssignedClassroom();
            String slot = c.getTimeSlot();
            if (r == null || slot == null || slot.equals("TBD")) continue;
            String key = r.getEntityId() + "|" + slot;
            if (roomSlot.containsKey(key)) {
                issues.add("Classroom clash: " + r.getName() + " has " + roomSlot.get(key).getCourseID()
                        + " and " + c.getCourseID() + " both at " + slot);
            } else {
                roomSlot.put(key, c);
            }
        }

        Map<String, Course> teacherSlot = new HashMap<>();
        for (Course c : courses) {
            Teacher t = c.getInstructor();
            String slot = c.getTimeSlot();
            if (t == null || slot == null || slot.equals("TBD")) continue;
            String key = t.getUserId() + "|" + slot;
            if (teacherSlot.containsKey(key)) {
                issues.add("Teacher clash: " + t.getName() + " has " + teacherSlot.get(key).getCourseID()
                        + " and " + c.getCourseID() + " both at " + slot);
            } else {
                teacherSlot.put(key, c);
            }
        }

        return issues;
    }

    public List<String> suggestAlternateSlots(Course course) {
        ArrayList<String> used = new ArrayList<>();
        for (Course c : courses) {
            if (c != null && c.getTimeSlot() != null && !c.getTimeSlot().equals("TBD")) used.add(c.getTimeSlot());
        }
        ArrayList<String> alt = new ArrayList<>();
        for (String s : DEFAULT_SLOTS) {
            if (!used.contains(s)) alt.add(s);
        }
        if (course != null && course.getTimeSlot() != null && !course.getTimeSlot().equals("TBD")) {
            alt.add(0, "Keep " + course.getTimeSlot() + " but change room via admin scheduling.");
        }
        return alt;
    }

    private Classroom findAvailable(String slot) {
        ArrayList<Classroom> available = new ArrayList<>();
        for (Classroom r : classrooms) {
            if (r != null && r.isAvailable(slot)) available.add(r);
        }
        if (!available.isEmpty()) {
            java.util.Collections.shuffle(available);
            return available.get(0);
        }
        return null;
    }

    public void resetSchedule() {
        for (Course c : courses) {
            Classroom r = c.getAssignedClassroom();
            if (r != null) r.freeClassroom();
            c.assignClassroom(null);
            c.setSchedule("Not Assigned");
            c.setTimeSlot("TBD");
        }
        System.out.println("Schedule reset.");
    }

    public void printSchedule() {
        System.out.println("\n===== CURRENT SCHEDULE =====");
        for (Course c : courses) {
            Classroom r = c.getAssignedClassroom();
            System.out.println(c.getCourseID() + " | " + c.getCourseName()
                    + " | " + c.getTimeSlot()
                    + " -> " + (r != null ? r.getName() : "Not Assigned"));
        }
        System.out.println("============================\n");
    }
}