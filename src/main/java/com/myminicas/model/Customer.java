package com.myminicas.model;

import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;

public class Customer {
    private int customerId;
    private String firstName;
    private String lastName;
    private String dob;
    private String email;
    private String phone;
    private String address;

    // Getters and setters
    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getDob() { return dob; }
    public void setDob(String dob) { this.dob = dob; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    // New method to calculate age
    public int getAge() {
        if (this.dob == null || this.dob.isEmpty()) {
            return 0;
        }
        LocalDate birthDate = LocalDate.parse(this.dob, DateTimeFormatter.ISO_LOCAL_DATE);
        return Period.between(birthDate, LocalDate.now()).getYears();
    }
}




