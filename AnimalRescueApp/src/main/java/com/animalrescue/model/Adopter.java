package com.animalrescue.model;

/**
 * One row of the "adopter" table.
 */
public class Adopter {

    private int adopterId;       // adopter_id   INTEGER PK
    private String fullName;     // full_name    VARCHAR(150) NOT NULL
    private String phoneNumber;  // phone_number VARCHAR(30)  NOT NULL
    private String email;        // email        VARCHAR(254) NOT NULL
    private String address;      // address      TEXT         NOT NULL

    public Adopter() {
    }

    public Adopter(int adopterId, String fullName, String phoneNumber,
                   String email, String address) {
        this.adopterId = adopterId;
        this.fullName = fullName;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.address = address;
    }

    public int getAdopterId() { return adopterId; }
    public void setAdopterId(int adopterId) { this.adopterId = adopterId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    @Override
    public String toString() {
        return adopterId + " - " + fullName;
    }
}
