package com.liquidnutrition.report.model;

/** DTO logic: bao cao doanh thu theo thang. */
public class RevenueStat {
    private int month;
    private int year;
    private int totalBookings;
    private double totalRevenue;

    public RevenueStat(int month, int year, int totalBookings, double totalRevenue) {
        this.month = month;
        this.year = year;
        this.totalBookings = totalBookings;
        this.totalRevenue = totalRevenue;
    }

    public int getMonth() { return month; }
    public int getYear() { return year; }
    public int getTotalBookings() { return totalBookings; }
    public double getTotalRevenue() { return totalRevenue; }
}
