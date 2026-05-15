package service;

import model.base.User;

import javax.swing.*;
import java.awt.*;
import java.util.EnumSet;
import java.util.Set;

/**
 * Central access control: authenticates users and enforces {@link Permission} checks.
 */
public class AccessManager {

    private User currentUser;
    private Set<Permission> granted = EnumSet.noneOf(Permission.class);

    public boolean login(User user, String password) {
        if (user != null && user.authenticate(password)) {
            currentUser = user;
            rebuildGrantedPermissions();
            System.out.println("LOGIN SUCCESSFUL: " + user.getName() + " | ROLE: " + user.getRole());
            return true;
        }
        System.out.println("INVALID LOGIN");
        return false;
    }

    public void logout() {
        if (currentUser != null) {
            System.out.println(currentUser.getName() + " logged out.");
            currentUser = null;
            granted.clear();
        }
    }

    private void rebuildGrantedPermissions() {
        granted = EnumSet.noneOf(Permission.class);
        if (currentUser == null) return;

        if (currentUser.isAdmin()) {
            granted.add(Permission.ADMIN_OVERVIEW);
            granted.add(Permission.ADMIN_STUDENT_CRUD);
            granted.add(Permission.ADMIN_TEACHER_MANAGE);
            granted.add(Permission.ADMIN_COURSE_FULL);
            granted.add(Permission.ADMIN_CLASSROOM);
            granted.add(Permission.ADMIN_FACILITY);
            granted.add(Permission.ADMIN_TRANSPORT);
            granted.add(Permission.ADMIN_SECURITY_EMERGENCY);
            granted.add(Permission.ADMIN_ANALYTICS_REPORT);
            granted.add(Permission.ADMIN_SYSTEM_CONTROLS);
            granted.add(Permission.ADMIN_TIMETABLE_ADVANCED);
            granted.add(Permission.VIEW_CAMPUS_MAP);
            return;
        }

        if (currentUser.isTeacher()) {
            granted.add(Permission.TEACHER_VIEW_ASSIGNED_COURSES);
            granted.add(Permission.TEACHER_WORKSPACE);
            granted.add(Permission.TEACHER_NOTIFY_STUDENTS);
            granted.add(Permission.TEACHER_VIEW_CONFLICTS);
            granted.add(Permission.STUDENT_TIMETABLE);
            granted.add(Permission.VIEW_CAMPUS_MAP);
            return;
        }

        if (currentUser.isStudent()) {
            granted.add(Permission.STUDENT_TIMETABLE);
            granted.add(Permission.STUDENT_PORTAL);
            granted.add(Permission.STUDENT_REPORTS_BASIC);
            granted.add(Permission.STUDENT_REPORT_ISSUE);
            granted.add(Permission.VIEW_CAMPUS_MAP);
        }
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean hasPermission(Permission p) {
        return currentUser != null && granted.contains(p);
    }

    /**
     * @return true if the current user may perform the action; otherwise shows an access-denied dialog.
     */
    public boolean requirePermission(Component parent, Permission p) {
        if (hasPermission(p)) return true;

        Window w = parent != null ? SwingUtilities.getWindowAncestor(parent) : null;
        String role = currentUser == null ? "Guest" : currentUser.getRole();
        JOptionPane.showMessageDialog(
                parent != null ? parent : w,
                "You do not have permission to perform this action.\n\n"
                        + "Required: " + p.name().replace('_', ' ') + "\n"
                        + "Your role: " + role,
                "Access Denied",
                JOptionPane.ERROR_MESSAGE
        );
        return false;
    }

    // --- legacy helpers (kept for compatibility; map to permissions) ---

    public boolean canManageSystem() {
        return hasPermission(Permission.ADMIN_SYSTEM_CONTROLS)
                || hasPermission(Permission.ADMIN_STUDENT_CRUD);
    }

    public boolean canManageCourses() {
        return hasPermission(Permission.ADMIN_COURSE_FULL)
                || hasPermission(Permission.TEACHER_VIEW_ASSIGNED_COURSES);
    }

    public boolean canViewReports() {
        return hasPermission(Permission.ADMIN_ANALYTICS_REPORT)
                || hasPermission(Permission.STUDENT_REPORTS_BASIC);
    }
}
