package com.liquidnutrition.report.model;

/** DTO logic: thong ke luong khach theo khung gio. */
public class TrafficStat {
    private String timeFrame;     // vd: "09:00 - 10:00"
    private int customerCount;    // so luong khach trong khung gio
    private double avgRevenue;    // trung binh doanh thu / dau khach
    private double totalRevenue;  // tong doanh thu cua khung gio

    public TrafficStat(String timeFrame, int customerCount, double avgRevenue, double totalRevenue) {
        this.timeFrame = timeFrame;
        this.customerCount = customerCount;
        this.avgRevenue = avgRevenue;
        this.totalRevenue = totalRevenue;
    }

    public String getTimeFrame() { return timeFrame; }
    public int getCustomerCount() { return customerCount; }
    public double getAvgRevenue() { return avgRevenue; }
    public double getTotalRevenue() { return totalRevenue; }
}
