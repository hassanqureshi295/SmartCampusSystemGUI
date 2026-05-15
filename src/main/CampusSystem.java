package main;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import repository.CampusRepository;

import model.academic.Course;
import model.academic.Student;
import model.academic.Teacher;
import model.academic.Classroom;
import model.base.Facility;
import model.common.CampusZone;
import model.user.Admin;
import model.base.*;

import service.Scheduler;
import service.ReportManager;
import service.TransportManager;
import service.NotificationManager;
import model.service.HealthCenter;
import model.service.SecurityService;
import model.service.TransportService;
import model.facility.Library;
import model.facility.Cafeteria;
import model.facility.Hostel;
import model.facility.Book;
import service.AccessManager;

public class CampusSystem {

    private final List<String> systemIncidentLog = new ArrayList<>();

    private CampusRepository<Student>    studentRepo;
    private CampusRepository<Course>     courseRepo;
    private CampusRepository<Classroom>  classroomRepo;
    private CampusRepository<Facility>   facilityRepo;
    private CampusRepository<CampusZone> zoneRepo;
    private CampusRepository<Teacher>    teacherRepo;

    private Scheduler           scheduler;
    private ReportManager       reportManager;
    private TransportManager    transportManager;
    private NotificationManager notificationManager;
    private HealthCenter        healthCenter;
    private SecurityService     securityService;
    private TransportService    transportService;
    private AccessManager       accessManager;

    private Admin admin;

    public CampusSystem() {
        studentRepo   = new CampusRepository<>();
        courseRepo    = new CampusRepository<>();
        classroomRepo = new CampusRepository<>();
        facilityRepo  = new CampusRepository<>();
        zoneRepo      = new CampusRepository<>();
        teacherRepo   = new CampusRepository<>();

        reportManager       = new ReportManager();
        transportManager    = new TransportManager();
        notificationManager = new NotificationManager();
        accessManager       = new AccessManager();

        healthCenter = new HealthCenter(
                "HC1", "Health Center", "Block D", "ACTIVE", 24, 10, "HC-MAIN", 3);
        securityService = new SecurityService(
                "SEC1", "Security Office", "Main Gate", "ACTIVE", 24, 15, "SEC-MAIN", 20);
        transportService = new TransportService(
                "TR1", "Campus Transport", "Parking Lot", "ACTIVE", 16, 8, "TR-MAIN", 5, "8AM-10AM, 4PM-6PM");

        admin = new Admin("A1", "Hassan", "admin@mail.com", "1234", "CS", "0300-0000000");
    }

    public void initializeSystem() {
        System.out.println("\n===== SYSTEM INITIALIZING =====");

        studentRepo.add(new Student("S1", "Ali",   "ali@gmail.com",   "1234", "CS", 1));
        studentRepo.add(new Student("S2", "Ahmed", "ahmed@gmail.com", "1234", "SE", 2));
        studentRepo.add(new Student("S3", "Sara",  "sara@gmail.com",  "1234", "IT", 3));

        Teacher t1 = new Teacher("T1", "Dr. Khan",   "khan@mail.com", "1234", "CS", 80000);
        Teacher t2 = new Teacher("T2", "Prof. Ali",  "tali@mail.com", "1234", "SE", 75000);
        teacherRepo.add(t1);
        teacherRepo.add(t2);

        Course c1 = new Course("CS101", "Programming");
        Course c2 = new Course("CS102", "OOP");
        Course c3 = new Course("SE201", "Software Engineering");
        courseRepo.add(c1);
        courseRepo.add(c2);
        courseRepo.add(c3);

        t1.assignCourse(c1); t1.assignCourse(c2); t2.assignCourse(c3);
        c1.addStudent(studentRepo.getAll().get(0));
        c1.addStudent(studentRepo.getAll().get(1));
        c2.addStudent(studentRepo.getAll().get(0));
        c3.addStudent(studentRepo.getAll().get(2));

        Classroom room1 = new Classroom("CR1","Lab-1",    "Block A","ACTIVE",60,2,50000,40,"Computer Lab");
        Classroom room2 = new Classroom("CR2","Room-204", "Block B","ACTIVE",40,1,20000,50,"Lecture Room");
        Classroom room3 = new Classroom("CR3","Room-301", "Block C","ACTIVE",30,1,15000,35,"Classroom");
        classroomRepo.add(room1); classroomRepo.add(room2); classroomRepo.add(room3);

        Library lib = new Library("LIB1","Main Library","Block E","ACTIVE",5000,50,true,120);
        lib.addBook(new Book("B1","Java Programming","Herbert Schildt"));
        lib.addBook(new Book("B2","OOP Concepts","Grady Booch"));
        lib.addBook(new Book("B3","Data Structures","Mark Allen Weiss"));
        facilityRepo.add(lib);

        Cafeteria caf = new Cafeteria("CAF1","Main Cafeteria","Block F","ACTIVE",3000,100,true,200,150.0);
        caf.addMenuItem("Biryani"); caf.addMenuItem("Sandwiches"); caf.addMenuItem("Chai");
        facilityRepo.add(caf);

        Hostel hos = new Hostel("HOS1","Boys Hostel","Block G","ACTIVE",8000,80,true,100);
        facilityRepo.add(hos);

        CampusZone az = new CampusZone("Z1","Academic Zone","Main academic buildings","ACTIVE");
        az.addFacility(lib); az.addService(healthCenter); az.addService(securityService); zoneRepo.add(az);

        CampusZone rz = new CampusZone("Z2","Residential Zone","Hostels and cafeteria","ACTIVE");
        rz.addFacility(hos); rz.addFacility(caf); rz.addService(transportService); zoneRepo.add(rz);

        seedTransportRoutes();
        seedLibraryBooks();

        notificationManager.sendNotification(admin, "Smart Campus System Started Successfully");
        System.out.println("System Ready.\n=================================\n");
    }

    public void seedTransportRoutes() {
        if (transportService.getRoutes().isEmpty()) {
            transportService.addRoute("Gate 1 → Block A → Block B");
            transportService.addRoute("Gate 1 → Block C → Hostel");
            
            transportService.addPeakRoute("Gate 1 → Block A (Express)");
            transportService.addPeakRoute("Gate 1 → Hostel (Express)");
            transportService.addPeakRoute("Gate 1 → Library (Express)");
            
            // start the timer
            transportService.startService();
        }
    }

    public void seedLibraryBooks() {
        Library lib = null;
        for (Facility f : facilityRepo.getAll()) {
            if (f instanceof Library) {
                lib = (Library) f;
                break;
            }
        }
        if (lib != null) {
            if (lib.getBooks().size() < 20) {
                lib.addBook(new Book("B4","Algorithm Design","Jon Kleinberg"));
                lib.addBook(new Book("B5","Clean Code","Robert C. Martin"));
                lib.addBook(new Book("B6","Design Patterns","Erich Gamma"));
                lib.addBook(new Book("B7","Introduction to Algorithms","Thomas H. Cormen"));
                lib.addBook(new Book("B8","Head First Java","Kathy Sierra"));
                lib.addBook(new Book("B9","Effective Java","Joshua Bloch"));
                lib.addBook(new Book("B10","The Pragmatic Programmer","Andrew Hunt"));
                lib.addBook(new Book("B11","Refactoring","Martin Fowler"));
                lib.addBook(new Book("B12","Code Complete","Steve McConnell"));
                lib.addBook(new Book("B13","Structure and Interpretation","Harold Abelson"));
                lib.addBook(new Book("B14","Cracking the Coding Interview","Gayle Laakmann"));
                lib.addBook(new Book("B15","Operating System Concepts","Abraham Silberschatz"));
                lib.addBook(new Book("B16","Computer Networks","Andrew S. Tanenbaum"));
                lib.addBook(new Book("B17","Artificial Intelligence","Stuart Russell"));
                lib.addBook(new Book("B18","Database System Concepts","Abraham Silberschatz"));
                lib.addBook(new Book("B19","Software Engineering","Ian Sommerville"));
                lib.addBook(new Book("B20","Computer Architecture","John L. Hennessy"));
                System.out.println("Seeded additional library books to reach 20.");
            }
        }
    }

    public void relinkData() {
        System.out.println("\n===== RELINKING SERIALIZED DATA =====");
        
        // 1. Relink Course Students to StudentRepo instances
        for (Course c : courseRepo.getAll()) {
            ArrayList<Student> oldStudents = new ArrayList<>(c.getStudents());
            c.clearStudents();
            for (Student oldS : oldStudents) {
                for (Student realS : studentRepo.getAll()) {
                    if (realS.getUserId().equals(oldS.getUserId())) {
                        c.addStudent(realS);
                        break;
                    }
                }
            }
            
            // Relink Course Instructor
            if (c.getInstructor() != null) {
                for (Teacher realT : teacherRepo.getAll()) {
                    if (realT.getUserId().equals(c.getInstructor().getUserId())) {
                        c.setInstructor(realT);
                        break;
                    }
                }
            }
        }

        // 2. Relink Student enrolled courses
        for (Student s : studentRepo.getAll()) {
            ArrayList<Course> oldCourses = new ArrayList<>(s.getEnrolledCourses());
            s.clearEnrolledCourses();
            for (Course oldC : oldCourses) {
                for (Course realC : courseRepo.getAll()) {
                    if (realC.getCourseID().equals(oldC.getCourseID())) {
                        s.enrollCourse(realC);
                        break;
                    }
                }
            }
        }

        // 3. Relink Teacher assigned courses
        for (Teacher t : teacherRepo.getAll()) {
            ArrayList<Course> oldCourses = new ArrayList<>(t.getAssignedCourses());
            t.clearAssignedCourses();
            for (Course oldC : oldCourses) {
                for (Course realC : courseRepo.getAll()) {
                    if (realC.getCourseID().equals(oldC.getCourseID())) {
                        t.assignCourse(realC);
                        break;
                    }
                }
            }
        }
        System.out.println("Data relinking complete.\n=====================================\n");
    }

    /** Called when loading from old save files that pre-date teacher persistence. */
public void seedDefaultTeachers() {
    Teacher t1 = new Teacher("T1", "Dr. Khan",  "khan@mail.com", "1234", "CS", 80000);
    Teacher t2 = new Teacher("T2", "Prof. Ali", "tali@mail.com", "1234", "SE", 75000);
    teacherRepo.add(t1);
    teacherRepo.add(t2);

    // re-link teachers to their courses if the courses were loaded from disk
    for (Course c : courseRepo.getAll()) {
        if (c.getCourseID().equals("CS101") || c.getCourseID().equals("CS102")) t1.assignCourse(c);
        if (c.getCourseID().equals("SE201")) t2.assignCourse(c);
    }
    System.out.println("Seeded default teachers from legacy save.");
}

public void runScheduler() {
    System.out.println("\n===== RUNNING SCHEDULER =====");
    scheduler = new Scheduler(
            courseRepo.getAll(),      // live list — NOT new ArrayList<>(...)
            classroomRepo.getAll(),   // live list — NOT new ArrayList<>(...)
            notificationManager,
            admin);
    scheduler.generateSchedule();
    System.out.println("================================");
}

    public void simulateClassroomFailure() {
        if (!classroomRepo.getAll().isEmpty() && scheduler != null)
            scheduler.handleClassroomFailure(classroomRepo.getAll().get(0));
    }

    public void printSchedule()   { if (scheduler != null) scheduler.printSchedule(); }

    public void triggerMedicalEmergency(String details) {
        healthCenter.handleEmergency(details);
        securityService.handleEmergency("Medical: " + details);
        securityService.logIncident("Medical emergency: " + details);
        logSystemIncident("Medical emergency: " + details);

        notificationManager.sendNotification(securityService, "Medical emergency: " + details);
        notificationManager.sendNotification(healthCenter,    "Emergency patient incoming.");
        notificationManager.sendNotification(admin,           "Emergency triggered on campus.");
    }

    public void logSystemIncident(String line) {
        systemIncidentLog.add(0, line);
        if (systemIncidentLog.size() > 200) systemIncidentLog.remove(systemIncidentLog.size() - 1);
    }

    public List<String> getSystemIncidentLog() {
        return Collections.unmodifiableList(systemIncidentLog);
    }

    public void showSystemStatistics() {
        System.out.println("Students: " + Student.getTotalStudents()
                + " | Courses: " + Course.getTotalCourses()
                + " | Facilities: " + Facility.getTotalFacitlites());
    }

    public void generateReports() {
        reportManager.clearReports();
        for (Student s : studentRepo.getAll()) reportManager.addItems(s);
        for (Course  c : courseRepo.getAll())  reportManager.addItems(c);
        reportManager.generateAllReports();
    }

    public void sendNotification(String msg) { notificationManager.sendNotification(admin, msg); }
    public void showNotificationLogs()       { notificationManager.printLogs(); }

    public CampusRepository<Student>    getStudentRepo()    { return studentRepo;    }
    public CampusRepository<Course>     getCourseRepo()     { return courseRepo;     }
    public CampusRepository<Classroom>  getClassroomRepo()  { return classroomRepo;  }
    public CampusRepository<Facility>   getFacilityRepo()   { return facilityRepo;   }
    public CampusRepository<CampusZone> getZoneRepo()       { return zoneRepo;       }
    public CampusRepository<Teacher>    getTeacherRepo()    { return teacherRepo;    }
    public AccessManager                getAccessManager()  { return accessManager;  }
    public Admin                        getAdmin()          { return admin;          }
    public NotificationManager          getNotificationManager() { return notificationManager; }
    public HealthCenter                 getHealthCenter()   { return healthCenter;   }
    public SecurityService              getSecurityService(){ return securityService; }
    public TransportService             getTransportService() { return transportService; }
    public Scheduler                    getScheduler()      { return scheduler;      }
}
