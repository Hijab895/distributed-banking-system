package com.distributedbank.account.model;

import com.distributedbank.common.BaseEntity;

public class Customer extends BaseEntity {

    private String fullName;
    private String email;
    private String phoneNumber;
    private String passwordHash; // Required for Security/Login

    public Customer(String fullName, String email, String passwordHash) {
        super(); // Calls the constructor of BaseEntity (which generates the ID and timestamps)
        this.fullName = fullName;
        this.email = email;
        this.passwordHash = passwordHash;
    }

    // Getters for the fields
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getPhoneNumber() { return phoneNumber; }
    public String getPasswordHash() { return passwordHash; }

    // Setters for the fields (as per your requirement)
    public void setPhoneNumber(String phone) { this.phoneNumber = phone; }
}
