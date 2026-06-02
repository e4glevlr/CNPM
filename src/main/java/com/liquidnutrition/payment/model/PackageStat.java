package com.liquidnutrition.payment.model;

/** DTO logic: thong ke goi tu van ban chay (khong luu thanh bang vat ly). */
public class PackageStat {
    private String packageCode;
    private String packageName;
    private int totalSales;       // tong so luot dang ky
    private double totalRevenue;  // tong doanh thu

    public PackageStat(String packageCode, String packageName, int totalSales, double totalRevenue) {
        this.packageCode = packageCode;
        this.packageName = packageName;
        this.totalSales = totalSales;
        this.totalRevenue = totalRevenue;
    }

    public String getPackageCode() { return packageCode; }
    public String getPackageName() { return packageName; }
    public int getTotalSales() { return totalSales; }
    public double getTotalRevenue() { return totalRevenue; }
}
