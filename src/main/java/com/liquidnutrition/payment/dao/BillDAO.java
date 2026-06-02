package com.liquidnutrition.payment.dao;
import com.liquidnutrition.common.dao.DAO;

import com.liquidnutrition.payment.model.Bill;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;

/** DAO lap hoa don thanh toan. (Thuoc pham vi Thanh toan - thanh vien Phan Anh.) */
public class BillDAO extends DAO {
    public BillDAO() {
        super();
    }

    /** Luu hoa don. Moi booking chi 1 hoa don (rang buoc UNIQUE booking_id). */
    public boolean addBill(Bill bill) {
        String sql = "INSERT INTO tblBill(booking_id, user_id, exportDate, totalAmount, paymentMethod) "
                + "VALUES(?,?,CURDATE(),?,?)";
        try {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, bill.getBooking().getId());
            ps.setInt(2, bill.getUser().getId());
            ps.setDouble(3, bill.getTotalAmount());
            ps.setString(4, bill.getPaymentMethod() == null ? "Tien mat" : bill.getPaymentMethod());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
