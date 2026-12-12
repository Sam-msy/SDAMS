/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Service;

import Model.Staff;
import Repo.StaffRepo;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Bob Lau
 */
public class StaffService {
    private StaffRepo repository;

    public StaffService(StaffRepo repository) {
        this.repository = repository;
    }

    // View All Administrators
    public ArrayList<Staff> viewAdministrators()throws IOException {
        ArrayList<Staff> result = new ArrayList<>();
        for (Staff staff : repository.getAllStaff()) {
            if (staff.getRole().equalsIgnoreCase("Admin"))result.add(staff);
        }
        return result;
    }

    // Search Administrator
    public Staff searchAdministrator(String staffID)throws IOException {
        Staff staff = repository.findByID(staffID);
        if (staff != null && staff.getRole().equalsIgnoreCase("Admin"))return staff;
        return null;
    }

    // Add Administrator
    public boolean addAdministrator(String staffID,String name,String password,String contactNumber,String gender,String dateHired) throws IOException {

        Staff newAdmin = new Staff(staffID,name,password,"Admin",contactNumber,gender,"null",dateHired,"null","null");

        return repository.addStaff(newAdmin);
    }

    // Update Administrator
    public void updateAdministrator(String adminID,String newName,String newContact,String newGender) throws IOException {
        ArrayList<Staff> staffList = repository.getAllStaff();

        boolean found = false;
        for (Staff staff : staffList) {
            if (staff.getStaffID().equals(adminID)&& "Admin".equalsIgnoreCase(staff.getRole())) {
                staff.setName(newName);
                staff.setContactNumber(newContact);
                staff.setGender(newGender);
                found = true;
                break;
            }
        }

        if (!found) {
            throw new IllegalArgumentException("Administrator not found.");
        }
        repository.saveAllStaff(staffList);
    }

    // Delete Administrator
    public void deleteAdministrator(String adminID) throws IOException {
        ArrayList<Staff> staffList = repository.getAllStaff();
        boolean removed = staffList.removeIf(staff ->staff.getStaffID().equals(adminID)&& "Admin".equalsIgnoreCase(staff.getRole()));
        if (!removed) {
            throw new IllegalArgumentException("Administrator not found.");
        }
        repository.saveAllStaff(staffList);
    }
    
    public List<Staff> getAllAdministrators() throws IOException {

        List<Staff> allStaff = repository.getAllStaff();

        List<Staff> administrators = new ArrayList<>();

        for (Staff staff : allStaff) {
            if ("Admin".equalsIgnoreCase(staff.getRole())) {
                administrators.add(staff);
            }
        }

        return administrators;
    }
}
