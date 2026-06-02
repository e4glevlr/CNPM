package com.liquidnutrition.payment.dao;

import com.liquidnutrition.common.dao.DAO;
import com.liquidnutrition.booking.model.Booking;
import com.liquidnutrition.payment.model.PackageStat;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

/** DAO thống kê gói tư vấn bán chạy. (Phạm vi báo cáo của Phan Anh.) */
public class PackageStatDAO extends DAO {
    public PackageStatDAO() {
        super();
    }

    /**
     * Thống kê gói tư vấn bán chạy trong khoảng ngày (chỉ tính booking đã thanh toán).
     * Sắp xếp giảm dần theo tổng doanh thu.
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
