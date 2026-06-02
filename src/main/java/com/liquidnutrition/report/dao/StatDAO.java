package com.liquidnutrition.report.dao;
import com.liquidnutrition.common.dao.DAO;

import com.liquidnutrition.booking.model.Booking;
import com.liquidnutrition.report.model.RevenueStat;
import com.liquidnutrition.report.model.TrafficStat;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 * DAO bao cao thong ke. Doanh thu duoc tinh truc tiep tu hoa don (tblBill).
 * (Pham vi bao cao cua Truong Gia Bao: doanh thu thang + luong khach theo khung gio.)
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
}
