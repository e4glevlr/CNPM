package com.liquidnutrition.booking.model;
import com.liquidnutrition.customer.model.Client;
import com.liquidnutrition.customer.model.User;

import java.io.Serializable;
import java.sql.Date;
import java.sql.Time;
import java.util.ArrayList;

/** Lop thuc the Lan dat lich tu van. */
public class Booking implements Serializable {
    public static final String STATUS_PENDING = "Chờ tư vấn";
    public static final String STATUS_PAID = "Đã thanh toán";
    public static final String STATUS_CANCELLED = "Đã hủy";

    private int id;
    private Date bookDate;
    private Time bookTime;
    private String healthGoal;
    private String status;
    private double totalAmount;
    private Client client;
    private User user; // chuyen gia/nhan vien phu trach
    private ArrayList<BookedPackage> bookedPackages;

    public Booking() {
        this.bookedPackages = new ArrayList<>();
        this.status = STATUS_PENDING;
    }

    public void addBookedPackage(BookedPackage bp) {
        this.bookedPackages.add(bp);
    }

    /** Tinh tong tien tam tinh tu danh sach goi da dat. */
    public double calculateTotal() {
        double total = 0;
        for (BookedPackage bp : bookedPackages) {
            total += bp.getSubTotal();
        }
        this.totalAmount = total;
        return total;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public Date getBookDate() { return bookDate; }
    public void setBookDate(Date bookDate) { this.bookDate = bookDate; }
    public Time getBookTime() { return bookTime; }
    public void setBookTime(Time bookTime) { this.bookTime = bookTime; }
    public String getHealthGoal() { return healthGoal; }
    public void setHealthGoal(String healthGoal) { this.healthGoal = healthGoal; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }
    public Client getClient() { return client; }
    public void setClient(Client client) { this.client = client; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public ArrayList<BookedPackage> getBookedPackages() { return bookedPackages; }
    public void setBookedPackages(ArrayList<BookedPackage> bookedPackages) { this.bookedPackages = bookedPackages; }
}
