/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Model;

/**
 *
 * @author Bob Lau
 */
public class Payment {
    private String paymentID;
    private String studentID;
    private String classID;
    private String bookingID;
    private double amount;
    private String billingDate;
    private String paymentDate;
    private String status;
    private String paymentMethod;

    public void setPaymentID(String paymentID) {
        this.paymentID = paymentID;
    }

    public void setStudentID(String studentID) {
        this.studentID = studentID;
    }

    public void setClassID(String classID) {
        this.classID = classID;
    }

    public void setBookingID(String bookingID) {
        this.bookingID = bookingID;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public void setBillingDate(String billingDate) {
        this.billingDate = billingDate;
    }

    public void setPaymentDate(String paymentDate) {
        this.paymentDate = paymentDate;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getPaymentID() {
        return paymentID;
    }

    public String getStudentID() {
        return studentID;
    }

    public String getClassID() {
        return classID;
    }

    public String getBookingID() {
        return bookingID;
    }

    public double getAmount() {
        return amount;
    }

    public String getBillingDate() {
        return billingDate;
    }

    public String getPaymentDate() {
        return paymentDate;
    }

    public String getStatus() {
        return status;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public Payment(String paymentID, String studentID, String classID, String bookingID, double amount, String billingDate, String paymentDate, String status, String paymentMethod) {
        this.paymentID = paymentID;
        this.studentID = studentID;
        this.classID = classID;
        this.bookingID = bookingID;
        this.amount = amount;
        this.billingDate = billingDate;
        this.paymentDate = paymentDate;
        this.status = status;
        this.paymentMethod = paymentMethod;
    }
}
