package model.user;

import model.base.User;
import interfaces.Notifiable;

public class Admin extends User implements Notifiable {

    private String department;
    private String phoneNumber;

    public Admin(String userId, String name, String email, String password,
                 String department, String phoneNumber) {

        super(userId, name, email, password, "ADMIN");

        this.department = department;
        this.phoneNumber = phoneNumber;
    }

    // ================= GETTERS / SETTERS =================

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    // ================= INFO =================

    public String getAdminInfo() {
        return getUserInfo() + " | " + department + " | " + phoneNumber;
    }

    @Override
    public String toString() {
        return super.toString() + " | " + department + " | " + phoneNumber;
    }

    // ================= NOTIFICATION SYSTEM =================
    @Override
    public void sendNotification(String message) {
        System.out.println("ADMIN NOTIFICATION: " + message);
    }
}