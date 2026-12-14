package com.animalrescue.model;

/**
 * One row of the "employee" table (employees and volunteers).
 */
public class Employee {

    private int employeeId;      // employee_id  INTEGER PK
    private String fullName;     // full_name    VARCHAR(150) NOT NULL
    private String phoneNumber;  // phone_number VARCHAR(30)  NOT NULL
    private String address;      // address      TEXT         NOT NULL
    private String role;         // role         VARCHAR(80)  NOT NULL
    private String email;        // email        VARCHAR(254) NOT NULL

    public Employee() {
    }

    public Employee(int employeeId, String fullName, String phoneNumber,
                    String address, String role, String email) {
        this.employeeId = employeeId;
        this.fullName = fullName;
        this.phoneNumber = phoneNumber;
        this.address = address;
        this.role = role;
        this.email = email;
    }

    public int getEmployeeId() { return employeeId; }
    public void setEmployeeId(int employeeId) { this.employeeId = employeeId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    @Override
    public String toString() {
        return employeeId + " - " + fullName;
    }
}
