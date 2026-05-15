package main;

import gui.dashboard.MainDashboard;
import gui.login.LoginDialog;
import model.base.User;
import utils.DataLoader;
import utils.FileManager;
import repository.CampusRepository;
import model.academic.Student;
import model.academic.Course;
import model.academic.Classroom;
import model.academic.Teacher;
import model.base.Facility;

import javax.swing.*;

public class Main {

    public static void main(String[] args) {
        CampusSystem system = new CampusSystem();

        CampusRepository<Student>   savedStudents   = DataLoader.loadRepository("students.dat");
        CampusRepository<Course>    savedCourses    = DataLoader.loadRepository("courses.dat");
        CampusRepository<Classroom> savedClassrooms = DataLoader.loadRepository("classrooms.dat");
        CampusRepository<Facility>  savedFacilities = DataLoader.loadRepository("facilities.dat");
        CampusRepository<Teacher>   savedTeachers   = DataLoader.loadRepository("teachers.dat");

        boolean hasSavedData = !savedStudents.isEmpty()
                || !savedCourses.isEmpty()
                || !savedClassrooms.isEmpty()
                || !savedFacilities.isEmpty()
                || !savedTeachers.isEmpty();

        if (hasSavedData) {
            for (Student   s : savedStudents.getAll())   system.getStudentRepo().add(s);
            for (Course    c : savedCourses.getAll())    system.getCourseRepo().add(c);
            for (Classroom r : savedClassrooms.getAll()) system.getClassroomRepo().add(r);
            for (Facility  f : savedFacilities.getAll()) system.getFacilityRepo().add(f);
            for (Teacher   t : savedTeachers.getAll())   system.getTeacherRepo().add(t);

            // FIX: old .dat files were saved before teachers were persisted,
            // so teachers.dat may not exist yet. Seed defaults if repo is still empty.
            if (system.getTeacherRepo().isEmpty()) {
                system.seedDefaultTeachers();
            }

            System.out.println("Loaded saved data from disk.");
            system.relinkData();
            system.seedLibraryBooks();
            system.seedTransportRoutes();
        } else {
            system.initializeSystem();
            system.runScheduler();
        }

        SwingUtilities.invokeLater(() -> {
            utils.Theme.applyGlobalTheme();

            LoginDialog login = new LoginDialog(system);
            login.setVisible(true);

            User user = login.getLoggedInUser();
            if (user == null) {
                System.out.println("No login — exiting.");
                System.exit(0);
            }

            new MainDashboard(system, user);
        });
    }
}