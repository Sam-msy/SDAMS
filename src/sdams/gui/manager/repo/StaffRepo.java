/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Repo;

import Model.Staff;
import java.io.*;
import java.util.ArrayList;

/**
 *
 * @author Bob Lau
 */
public class StaffRepo {
    private File file;

    public StaffRepo(String filePath) {
        file = new File(filePath);
    }

    // Read Staff Data
    public ArrayList<Staff> getAllStaff()throws IOException {
        ArrayList<Staff> staffList = new ArrayList<>();

        try (BufferedReader buffread =new BufferedReader(new FileReader(file))) {
            String line;
            buffread.readLine(); // Skip Header

            while ((line = buffread.readLine()) != null) {

                String[] data = line.split("\\|", -1);
                if (data.length != 10)continue;

                Staff staff = new Staff(data[0], data[1],data[2],data[3],data[4],data[5],data[6],data[7],data[8],data[9]);
                staffList.add(staff);
            }
        }
        return staffList;
    }

    // Save All Staff Data
    public void saveAllStaff(ArrayList<Staff> staffList)throws IOException {

        try (BufferedWriter bufferwrite =new BufferedWriter(new FileWriter(file))) {

            bufferwrite.write("StaffID|Name|Password|Role|ContactNumber|Gender|Shift|DateHired|Specialization|YearofExperience");
            bufferwrite.newLine();

            for (Staff staff : staffList) {
                bufferwrite.write(
                    staff.getStaffID() + "|" +
                    staff.getName() + "|" +
                    staff.getPassword() + "|" +
                    staff.getRole() + "|" +
                    staff.getContactNumber() + "|" +
                    staff.getGender() + "|" +
                    staff.getShift() + "|" +
                    staff.getDateHired() + "|" +
                    staff.getSpecialization() + "|" +
                    staff.getYearOfExperience()
                );

                bufferwrite.newLine();
            }
        }
    }

    // Find Staff by ID
    public Staff findByID(String staffID)throws IOException {

        for (Staff staff : getAllStaff()) {
            if (staff.getStaffID().equalsIgnoreCase(staffID)) {
                return staff;
            }
        }
        return null;
    }

    // Add Staff
    public boolean addStaff(Staff staff)throws IOException {
        ArrayList<Staff> list = getAllStaff();
        if (findByID(staff.getStaffID()) != null)return false;

        list.add(staff);
        saveAllStaff(list);
        return true;
    }

    // Update Staff
    public boolean updateStaff(Staff updatedStaff)throws IOException {
        ArrayList<Staff> list = getAllStaff();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getStaffID().equalsIgnoreCase(updatedStaff.getStaffID())) {
                list.set(i, updatedStaff);
                saveAllStaff(list);
                return true;
            }
        }
        return false;
    }

    // Delete Staff
    public boolean deleteStaff(String staffID)throws IOException {
        ArrayList<Staff> list = getAllStaff();

        boolean removed = list.removeIf(staff -> staff.getStaffID().equalsIgnoreCase(staffID));
        if (removed)saveAllStaff(list);

        return removed;
    }
}
