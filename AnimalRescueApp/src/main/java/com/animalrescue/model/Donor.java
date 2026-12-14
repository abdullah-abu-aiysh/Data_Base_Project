package com.animalrescue.model;

/** One row of the "donor" table. Contact details are optional. */
public class Donor {

    private int donorId;         // donor_id     INTEGER PK
    private String name;         // name         VARCHAR(150) NOT NULL
    private String phoneNumber;  // phone_number VARCHAR(30)  NULL
    private String email;        // email        VARCHAR(254) NULL
    private String address;      // address      TEXT         NULL

    public Donor() {
    }

    public Donor(int donorId, String name, String phoneNumber, String email, String address) {
        this.donorId = donorId;
        this.name = name;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.address = address;
    }

    public int getDonorId() { return donorId; }
    public void setDonorId(int donorId) { this.donorId = donorId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
}
