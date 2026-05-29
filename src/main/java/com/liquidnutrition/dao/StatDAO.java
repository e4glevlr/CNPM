package com.liquidnutrition.dao;

import com.liquidnutrition.model.Booking;
import com.liquidnutrition.model.report.PackageStat;
import com.liquidnutrition.model.report.RevenueStat;
import com.liquidnutrition.model.report.TrafficStat;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 * DAO bao cao thong ke. Doanh thu duoc tinh truc tiep tu hoa don (tblBill).
 * (Tong hop nghiep vu bao cao cua Gia Bao va Phan Anh.)
 */
public class StatDAO extends DAO {
    public StatDAO() {
        super();
    }

    /** Bao cao doanh thu theo thang trong khoang ngay (sap xep theo thang). */
    public ArrayList<RevenueStat> getMonthlyRevenue(Date start, Date end) {
        ArrayList<RevenueStat> list = new ArrayList<>();
        String sql = "SELECT YEAR(exportDate) AS y, MONTH(exportDate) AS m, "
                + "COUNT(id) AS cnt, SUM(totalAmount) AS revenue "
                + "FROM tblBill WHERE exportDate BETWEEN ? AND ? "
                + "GROUP BY YEAR(exportDate), MONTH(exportDate) "
                + "ORDER BY y, m";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setDate(1, start);
            ps.setDate(2, end);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new RevenueStat(rs.getInt("m"), rs.getInt("y"),
                        rs.getInt("cnt"), rs.getDouble("revenue")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Thong ke luong khach theo khung gio (gom theo gio dat lich) trong khoang ngay.
     * Sap xep giam dan theo tong doanh thu.
     */
    public ArrayList<TrafficStat> getCustomerTrafficByTime(Date start, Date end) {
        ArrayList<TrafficStat> list = new ArrayList<>();
        String sql = "SELECT HOUR(bookTime) AS h, COUNT(id) AS cnt, "
                + "SUM(totalAmount) AS revenue, AVG(totalAmount) AS avgRev "
                + "FROM tblBooking WHERE bookDate BETWEEN ? AND ? AND status <> ? "
                + "GROUP BY HOUR(bookTime) "
                + "ORDER BY revenue DESC";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setDate(1, start);
            ps.setDate(2, end);
            ps.setString(3, Booking.STATUS_CANCELLED);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                int h = rs.getInt("h");
                String frame = String.format("%02d:00 - %02d:00", h, h + 1);
                list.add(new TrafficStat(frame, rs.getInt("cnt"),
                        rs.getDouble("avgRev"), rs.getDouble("revenue")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Thong ke goi tu van ban chay trong khoang ngay (chi tinh booking da thanh toan).
     * Sap xep giam dan theo tong doanh thu.
     */
    public ArrayList<PackageStat> getBestSellingPackages(Date start, Date end) {
        ArrayList<PackageStat> list = new ArrayList<>();
        String sql = "SELECT p.packageCode, p.name, "
                + "SUM(bp.quantity) AS sales, SUM(bp.price * bp.quantity) AS revenue "
                + "FROM tblBookedPackage bp "
                + "JOIN tblPackage p ON bp.package_id = p.id "
                + "JOIN tblBooking b ON bp.booking_id = b.id "
                + "WHERE b.status = ? AND b.bookDate BETWEEN ? AND ? "
                + "GROUP BY p.id, p.packageCode, p.name "
                + "ORDER BY revenue DESC";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, Booking.STATUS_PAID);
            ps.setDate(2, start);
            ps.setDate(3, end);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new PackageStat(rs.getString("packageCode"), rs.getString("name"),
                        rs.getInt("sales"), rs.getDouble("revenue")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}
