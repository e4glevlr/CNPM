package com.liquidnutrition.booking.model;
import com.liquidnutrition.customer.model.User;

import java.io.Serializable;
import java.sql.Timestamp;
import java.util.ArrayList;

/** Lop thuc the Ho so Thuc don da chi dinh (ket qua mot lan tu van). */
public class AssignedMenu implements Serializable {
    private int id;
    private Timestamp assignedDate;
    private double totalCalories;
    private Booking booking;
    private User user; // chuyen gia thiet lap
    private ArrayList<MenuItem> menuItems;

    public AssignedMenu() {
        this.menuItems = new ArrayList<>();
    }

    public void addMenuItem(MenuItem item) {
        this.menuItems.add(item);
    }

    /** Tinh tong calo cua toan thuc don. */
    public double calculateTotalCalories() {
        double total = 0;
        for (MenuItem item : menuItems) {
            total += item.getCurrentCalories();
        }
        this.totalCalories = total;
        return total;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public Timestamp getAssignedDate() { return assignedDate; }
    public void setAssignedDate(Timestamp assignedDate) { this.assignedDate = assignedDate; }
    public double getTotalCalories() { return totalCalories; }
    public void setTotalCalories(double totalCalories) { this.totalCalories = totalCalories; }
    public Booking getBooking() { return booking; }
    public void setBooking(Booking booking) { this.booking = booking; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public ArrayList<MenuItem> getMenuItems() { return menuItems; }
    public void setMenuItems(ArrayList<MenuItem> menuItems) { this.menuItems = menuItems; }
}
