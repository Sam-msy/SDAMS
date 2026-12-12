
//package facilitiesofficer;
package sdams.gui.facilities.legacy;

import java.io.FileWriter;
import java.io.IOException;
import javax.swing.JOptionPane;
import java.io.BufferedReader;
import java.io.FileReader;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.util.ArrayList;


public class FOUtils {
    public static void appendtoFile(String fileName, String content) {
        try (FileWriter fw = new FileWriter(fileName, true)) {
            fw.write(System.lineSeparator());
            fw.write(content);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error appending: " + e.getMessage());
        }
    }
    
    public static void loadTable(JTable table, String fileName) {
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);

        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            String line;
            // read headers
            String headerLine = br.readLine();
            if (headerLine != null) {
                model.setColumnIdentifiers(headerLine.split("\\|"));
            }
            // read rows
            while ((line = br.readLine()) != null) {
                String[] data = line.split("\\|");
                model.addRow(data);
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error loading table: " + e.getMessage());
        }
    }
    
    public static void loadEISTable(JTable table, String fileName) {
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);

        // only display these columns
        model.setColumnIdentifiers(new String[]{
            "EquipmentID", "Name", "Quantity", "Condition"
        });

        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            String line;
            br.readLine();
            while ((line = br.readLine()) != null) {
                String[] data = line.split("\\|", -1);
                model.addRow(new Object[]{
                    data[0], // ID
                    data[1], // Name
                    data[3], // Qty
                    data[4]  // Condition
                });
            }

        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error: " + e.getMessage());
        }
    }
    
    public static String generateEquipmentID(String fileName) {
        int highestNumber = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split("\\|");
                if (data.length > 0 && data[0].startsWith("EQ")) {
                    try {
                        int number = Integer.parseInt(data[0].substring(2));
                        if (number > highestNumber) {
                            highestNumber = number;
                        }
                    } catch (NumberFormatException e) {
                        // Ignore invalid IDs
                    }
                }
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error generating ID: " + e.getMessage());
        }
        return String.format("EQ%03d", highestNumber + 1);
    }
    
    public static boolean deleteItem(String fileName, String equipmentID) throws IOException {
        ArrayList<String> lines = new ArrayList<>();
        boolean deleted = false;

        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split("\\|", -1);
                // keep header
                if (lines.isEmpty()) {
                    lines.add(line);
                    continue;
                }

                // finds the matching ID
                if (data.length > 0 && data[0].equals(equipmentID)) {
                    deleted = true;
                } else {
                    lines.add(line);
                }
            }
        }

        if (deleted) {
            try (FileWriter fw = new FileWriter(fileName, false)) {
                for (int i = 0; i < lines.size(); i++) {
                    fw.write(lines.get(i));

                    if (i < lines.size() - 1) {
                        fw.write(System.lineSeparator());
                    }
                }
            }
        }
        return deleted;
    }
    
    public static boolean editItem(String fileName, String equipmentID, String updatedRow) throws IOException {
        ArrayList<String> lines = new ArrayList<>();
        boolean updated = false;

        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split("\\|", -1);
                // keep header
                if (lines.isEmpty()) {
                    lines.add(line);
                    continue;
                }

                // finds the matching ID
                if (data.length > 0 && data[0].equals(equipmentID)) {
                    lines.add(updatedRow);
                    updated = true;
                } else {
                    lines.add(line);
                }
            }
        }

        if (updated) {
            try (FileWriter fw = new FileWriter(fileName, false)) {
                for (int i = 0; i < lines.size(); i++) {
                    fw.write(lines.get(i));

                    if (i < lines.size() - 1) {
                        fw.write(System.lineSeparator());
                    }
                }
            }
        }
        return updated;
    }
}
