package com.animalrescue.model;

/** One row of the "foster_caregiver" table. */
public class FosterCaregiver {

    private int caregiverId;     // caregiver_id INTEGER PK
    private String fullName;     // full_name    VARCHAR(150) NOT NULL
    private String phoneNumber;  // phone_number VARCHAR(30)  NOT NULL
    private String address;      // address      TEXT         NOT NULL

    public FosterCaregiver() {
    }

    public FosterCaregiver(int caregiverId, String fullName, String phoneNumber, String address) {
        this.caregiverId = caregiverId;
        this.fullName = fullName;
        this.phoneNumber = phoneNumber;
        this.address = address;
    }

    public int getCaregiverId() { return caregiverId; }
    public void setCaregiverId(int caregiverId) { this.caregiverId = caregiverId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
}
