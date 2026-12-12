/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Service;

import Model.Payment;
import Repo.PaymentdRepo;

import java.io.IOException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 *
 * @author Bob Lau
 */
public class RevenueReportService {
    private PaymentdRepo repository;

    private DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public RevenueReportService(PaymentdRepo repository) {
        this.repository = repository;
    }

    // Check whether payment is counted as revenue
    private boolean isPaid(Payment payment) {
        return payment.getStatus().equalsIgnoreCase("Paid");
    }

    // Convert PaymentDate into LocalDate
    private LocalDate getPaymentDate(Payment payment) {
        if (payment.getPaymentDate() == null || payment.getPaymentDate().equalsIgnoreCase("null")) {
            return null;
        }
        return LocalDate.parse(payment.getPaymentDate(), formatter);
    }

    // Monthly Revenue
    public double getMonthlyRevenue(int year, int month) throws IOException {
        double total = 0;
        YearMonth target = YearMonth.of(year, month);

        for (Payment payment : repository.getAllPayments()) {
            if (!isPaid(payment))continue;

            LocalDate date = getPaymentDate(payment);
            if (date != null && YearMonth.from(date).equals(target)) {
                total += payment.getAmount();
            }
        }
        return total;
    }

    // Yearly Revenue
    public double getYearlyRevenue(int year) throws IOException {
        double total = 0;
        for (Payment payment : repository.getAllPayments()) {
            if (!isPaid(payment))continue;

            LocalDate date = getPaymentDate(payment);
            if (date != null && date.getYear() == year) {
                total += payment.getAmount();
            }
        }
        return total;
    }

    // Monthly Registration Count
    public int getMonthlyRegistrationCount(int year, int month) throws IOException {
        int count = 0;
        YearMonth target = YearMonth.of(year, month);
        for (Payment payment : repository.getAllPayments()) {
            if (!isPaid(payment)) continue;

            LocalDate date = getPaymentDate(payment);
            if (date != null && YearMonth.from(date).equals(target)) {
                count++;
            }
        }
        return count;
    }

    // Yearly Registration Count
    public int getYearlyRegistrationCount(int year) throws IOException {

        int count = 0;
        for (Payment payment : repository.getAllPayments()) {
            if (!isPaid(payment))continue;

            LocalDate date = getPaymentDate(payment);
            if (date != null && date.getYear() == year) {
                count++;
            }
        }
        return count;
    }
    
    // Get all payment records
    public ArrayList<Payment> getAllPayments() throws IOException {
        return repository.getAllPayments();
    }

    // Search payments by year and month
    // Use 0 to represent "All"
    public ArrayList<Payment> searchPayments(int year, int month)throws IOException {
        ArrayList<Payment> result = new ArrayList<>();
        for (Payment payment : repository.getAllPayments()) {
            String paymentDate = payment.getPaymentDate();
            if (paymentDate == null || paymentDate.equalsIgnoreCase("null")|| paymentDate.trim().isEmpty()) {
                continue;
            }

            String[] dateParts = paymentDate.split("/");
            if (dateParts.length != 3) continue;

            try {
                int paymentMonth = Integer.parseInt(dateParts[1]);
                int paymentYear = Integer.parseInt(dateParts[2]);

                boolean matchYear = (year == 0 || paymentYear == year);
                boolean matchMonth = (month == 0 || paymentMonth == month);

                if (matchYear && matchMonth) {
                    result.add(payment);
                }

            } catch (NumberFormatException e) {
                // Skip invalid dates
            }
        }
        return result;
    }

    // Generate revenue statistics
    public Map<String, Number> generateRevenueReport(ArrayList<Payment> payments) {
        double totalPaid = 0;
        double totalOutstanding = 0;
        double highestPaid = 0;
        double lowestPaid = 0;

        int numPaid = 0;
        int numOutstanding = 0;

        for (Payment payment : payments) {
            double amount = payment.getAmount();
            String status = payment.getStatus();
            if ("Paid".equalsIgnoreCase(status)) {
                totalPaid += amount;
                numPaid++;
                if (numPaid == 1 || amount > highestPaid) {
                    highestPaid = amount;
                }
                if (numPaid == 1 || amount < lowestPaid) {
                    lowestPaid = amount;
                }
            } else if ("Pending".equalsIgnoreCase(status)) {
                totalOutstanding += amount;
                numOutstanding++;
            }
        }

        Map<String, Number> report = new HashMap<>();
        report.put("totalPaid", totalPaid);
        report.put("totalOutstanding", totalOutstanding);
        report.put("highestPaid", highestPaid);
        report.put("lowestPaid", lowestPaid);
        report.put("numPaid", numPaid);
        report.put("numOutstanding", numOutstanding);
        return report;
    }
}
