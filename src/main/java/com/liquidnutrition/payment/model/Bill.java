package com.liquidnutrition.payment.model;
import com.liquidnutrition.customer.model.User;
import com.liquidnutrition.booking.model.Booking;

import java.io.Serializable;
import java.sql.Date;

/** Lop thuc the Hoa don thanh toan (quan he 1-1 voi Booking). */
public class Bill implements Serializable {
    private int id;
    private Date exportDate;
    private double totalAmount;
    private String paymentMethod;
    private Booking booking;
    private User user; // nhan vien lap hoa don

    public Bill() {
        super();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public Date getExportDate() { return exportDate; }
    public void setExportDate(Date exportDate) { this.exportDate = exportDate; }
    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public Booking getBooking() { return booking; }
    public void setBooking(Booking booking) { this.booking = booking; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
}
