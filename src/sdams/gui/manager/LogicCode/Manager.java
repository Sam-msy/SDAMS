package sdams.gui.manager.LogicCode;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class Manager {
    public static final String staff_file = "data/staff.txt";

    public static String generateAdminID() throws IOException{
        Set<String> existing_id = new HashSet<>();
        int highest_num = 0; //this is use to store the highest number from the staff ID

        Path path = Paths.get(staff_file);
        if (Files.exists(path)) {
            List<String> lines = Files.readAllLines(path);
            for (int i = 1; i < lines.size(); i++){
                String line = lines.get(i).trim();
                if (line.isEmpty()) {continue;}
                String staff_id = line.split("\\|")[0];
                existing_id.add(staff_id.toUpperCase());
                try {
                    highest_num = Math.max(highest_num, Integer.parseInt(staff_id.substring(1)));
                } catch (NumberFormatException e) {
                }
            }
        }

        int next_num = highest_num + 1;
        String newAdmin_id = String.format("A%03d", next_num);
        while (existing_id.contains(newAdmin_id)) {
            next_num++;
            newAdmin_id = String.format("A%03d", next_num);
        }
        return newAdmin_id;
    }
    
    public static String generatePassword(String adminName, String adminID){
        String[] splitTheName = adminName.trim().split("\\s+");
        String first_name = splitTheName[splitTheName.length -1];
        String idNumber = adminID.substring(1);
        String admin_passwd = first_name + "@" + idNumber;
        return admin_passwd;
    }
    
    public static String generateHireDate(){
        LocalDate admin_hireDate = LocalDate.now();
        DateTimeFormatter admin_hireDate_format = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String admin_hireDateFormated = admin_hireDate.format(admin_hireDate_format);
        return admin_hireDateFormated;
    }
    
    public static int validateContact(String contact) {
        contact = contact.trim();
        if (contact.isEmpty()) return 1;
        if (!contact.startsWith("01")) return 1;
        if (!contact.matches("\\d+")) return 1;
        if (contact.length() < 10 || contact.length() > 11) return 1;
        return 0;   // null means valid
    }
}
