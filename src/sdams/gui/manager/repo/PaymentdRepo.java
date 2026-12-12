/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Repo;

import Model.Payment;
import java.io.*;
import java.util.ArrayList;


/**
 *
 * @author Bob Lau
 */
public class PaymentdRepo {
     private File file;

    public PaymentdRepo(String filePath) {
        file = new File(filePath);
    }

    // Read Payment Data
    public ArrayList<Payment> getAllPayments()throws IOException {
        ArrayList<Payment> paymentList = new ArrayList<>();

        try (BufferedReader bufferread = new BufferedReader(new FileReader(file))) {
            String line;
            bufferread.readLine(); // Skip Header

            while ((line = bufferread.readLine()) != null) {
                String[] data = line.split("\\|", -1);

                if (data.length != 9)continue;

                Payment payment = new Payment(data[0],data[1],data[2],data[3],Double.parseDouble(data[4]),data[5],data[6],data[7],data[8]);
                paymentList.add(payment);
            }
        }
        return paymentList;
    }
}
