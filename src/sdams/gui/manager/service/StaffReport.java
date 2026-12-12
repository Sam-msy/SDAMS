/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Service;

import Model.Staff;
import Repo.StaffRepo;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 *
 * @author Bob Lau
 */
public class StaffReport {
    private StaffRepo repository;
    
    public List<Staff> getAllStaff() throws IOException {
        return repository.getAllStaff();
    }

    public StaffReport(StaffRepo repository) {
        this.repository = repository;
    }

    // View All Staff
    public ArrayList<Staff> viewAllStaff()throws IOException {
        return repository.getAllStaff();
    }

    // Search Staff by Name
    public List<Staff> searchStaff(String searchBy, String keyword)throws IOException {

        List<Staff> allStaff = repository.getAllStaff();
        List<Staff> results = new ArrayList<>();
        keyword = keyword.trim().toLowerCase();
        for (Staff staff : allStaff) {
            boolean match = false;
            switch (searchBy) {
                case "All":
                    match =
                        staff.getStaffID().toLowerCase().contains(keyword)
                        || staff.getName().toLowerCase().contains(keyword)
                        || staff.getRole().toLowerCase().contains(keyword)
                        || staff.getContactNumber().toLowerCase().contains(keyword)
                        || staff.getGender().toLowerCase().contains(keyword)
                        || staff.getShift().toLowerCase().contains(keyword)
                        || staff.getSpecialization().toLowerCase().contains(keyword);
                    break;
                case "ID":
                    match = staff.getStaffID().toLowerCase().contains(keyword);
                    break;
                case "Name":
                    match = staff.getName().toLowerCase().contains(keyword);
                    break;
                case "Role":
                    match = staff.getRole().toLowerCase().contains(keyword);
                    break;
                case "Gender":
                    match = staff.getGender().toLowerCase().contains(keyword);
                    break;
                case "Shift":
                    match = staff.getShift().toLowerCase().contains(keyword);
                    break;
                case "Specialization":
                    match = staff.getSpecialization().toLowerCase().contains(keyword);
                    break;
                default:
                    return results;
            }

            if (match)results.add(staff);
        }
        return results;
    }

    // Filter Staff by Role
    public ArrayList<Staff> filterByRole(String role)throws IOException {
        ArrayList<Staff> result = new ArrayList<>();
        for (Staff staff : repository.getAllStaff()) {
            if (role.equalsIgnoreCase("All") || staff.getRole().equalsIgnoreCase(role)) {
                result.add(staff);
            }
        }
        return result;
    }

    // Count Staff by Role
    public int countByRole(String role)throws IOException {
        int count = 0;
        for (Staff staff : repository.getAllStaff()) {
            if (staff.getRole().equalsIgnoreCase(role)) {
                count++;
            }
        }
        return count;
    }

    // Count Total Staff
    public Map<String, Integer> countStaffByRole() throws IOException {

        List<Staff> staffList = repository.getAllStaff();
        Map<String, Integer> counts = new HashMap<>();
        counts.put("Admin", 0);
        counts.put("Instructor", 0);
        counts.put("Facilities Officer", 0);
        counts.put("Attendance Officer", 0);

        for (Staff staff : staffList) {
            String role = staff.getRole();
            if (counts.containsKey(role)) {
                counts.put(role, counts.get(role) + 1);
            }
        }
        return counts;
    }
    
    public int getTotalStaff() throws IOException {
        return repository.getAllStaff().size();
    }
}