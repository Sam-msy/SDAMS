/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Model;

/**
 *
 * @author Bob Lau
 */
public class Staff {
    private String staffID;
    private String name;
    private String password;
    private String role;
    private String contactNumber;
    private String gender;
    private String shift;
    private String dateHired;
    private String specialization;
    private String yearOfExperience;

    public Staff(String staffID, String name, String password, String role, String contactNumber, String gender, String shift, String dateHired, String specialization, String yearOfExperience) {
        this.staffID = staffID;
        this.name = name;
        this.password = password;
        this.role = role;
        this.contactNumber = contactNumber;
        this.gender = gender;
        this.shift = shift;
        this.dateHired = dateHired;
        this.specialization = specialization;
        this.yearOfExperience = yearOfExperience;
    }

    public void setStaffID(String staffID) {
        this.staffID = staffID;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public void setShift(String shift) {
        this.shift = shift;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    public void setYearOfExperience(String yearOfExperience) {
        this.yearOfExperience = yearOfExperience;
    }

    public String getStaffID() {
        return staffID;
    }

    public String getName() {
        return name;
    }

    public String getPassword() {
        return password;
    }

    public String getRole() {
        return role;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public String getGender() {
        return gender;
    }

    public String getShift() {
        return shift;
    }

    public String getDateHired() {
        return dateHired;
    }

    public String getSpecialization() {
        return specialization;
    }

    public String getYearOfExperience() {
        return yearOfExperience;
    }
}
