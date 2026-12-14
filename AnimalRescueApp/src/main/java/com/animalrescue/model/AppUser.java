package com.animalrescue.model;

/**
 * A person who can log in to the program.
 * Not part of the original ERD: needs an "app_user" table on the database side
 * (see AnimalRescueApp/db-notes/app_user.sql).
 */
public class AppUser {

    private int userId;
    private String username;
    private String fullName;
    private String role;   // e.g. "Admin", "Staff"

    public AppUser() {
    }

    public AppUser(int userId, String username, String fullName, String role) {
        this.userId = userId;
        this.username = username;
        this.fullName = fullName;
        this.role = role;
    }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}
