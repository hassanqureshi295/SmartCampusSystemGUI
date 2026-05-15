package model.base;
import java.io.Serializable;

public abstract class User implements Serializable{

    protected String userId;
    protected String name;
    protected String email;
    protected String password;
    protected String role;

    protected User(String userId, String name, String email, String password, String role) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
    }

    public String getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getRole() {
        return role;
    }

    public boolean isAdmin() {
        return role.equalsIgnoreCase("ADMIN");
    }
    
    public boolean isTeacher() {
        return role.equalsIgnoreCase("TEACHER");
    }
    
    public boolean isStudent() {
        return role.equalsIgnoreCase("STUDENT");
    }

    public boolean authenticate(String password) {
        return this.password.equals(password);
    }

    public String getUserInfo() {
        return userId + " | " + name + " | " + role;
    }

    public String toString() {
        return userId + " | " + name + " | " + role;
    }
}