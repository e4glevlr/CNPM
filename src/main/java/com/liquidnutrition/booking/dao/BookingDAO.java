package com.liquidnutrition.booking.dao;
import com.liquidnutrition.common.dao.DAO;

import com.liquidnutrition.booking.model.Booking;
import com.liquidnutrition.booking.model.BookedPackage;
import com.liquidnutrition.customer.model.Client;
import com.liquidnutrition.food.model.Package;
import com.liquidnutrition.customer.model.User;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.util.ArrayList;

/**
 * DAO xu ly nghiep vu Dat lich, Sua lich va cung cap du lieu cho Thiet lap thuc don / Thanh toan.
 * (Phan trung tam thuoc pham vi cua thanh vien Toan.)
 */
public class BookingDAO extends DAO {
    public BookingDAO() {
        super();
    }

    /**
     * Kiem tra khung gio cua mot chuyen gia da co lich hieu luc chua (chong trung lich).
     * @param excludeBookingId truyen id booking dang sua de bo qua chinh no; truyen 0 khi tao moi.
     * @return true neu KHUNG GIO BAN (da co lich khac).
     */
    public boolean isSlotTaken(int userId, Date bookDate, Time bookTime, int excludeBookingId) {
        String sql = "SELECT 1 FROM tblBooking WHERE user_id = ? AND bookDate = ? AND bookTime = ? "
                + "AND status <> ? AND id <> ?";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, userId);
            ps.setDate(2, bookDate);
            ps.setTime(3, bookTime);
            ps.setString(4, Booking.STATUS_CANCELLED);
            ps.setInt(5, excludeBookingId);
            return ps.executeQuery().next();
        } catch (SQLException e) {
            e.printStackTrace();
            return true; // an toan: coi nhu ban khi loi
        }
    }

    /** Them lich hen moi (transaction: tblBooking + tblBookedPackage). */
    public boolean addBooking(Booking b) {
        String sqlBooking = "INSERT INTO tblBooking(client_id, user_id, bookDate, bookTime, healthGoal, status, totalAmount) "
                + "VALUES(?,?,?,?,?,?,?)";
        String sqlItem = "INSERT INTO tblBookedPackage(booking_id, package_id, quantity, price) VALUES(?,?,?,?)";
        try {
            con.setAutoCommit(false);
            b.calculateTotal();

            PreparedStatement ps = con.prepareStatement(sqlBooking, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, b.getClient().getId());
            ps.setInt(2, b.getUser().getId());
            ps.setDate(3, b.getBookDate());
            ps.setTime(4, b.getBookTime());
            ps.setString(5, b.getHealthGoal());
            ps.setString(6, b.getStatus());
            ps.setDouble(7, b.getTotalAmount());
            ps.executeUpdate();

            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                b.setId(keys.getInt(1));
            }

            PreparedStatement psItem = con.prepareStatement(sqlItem);
            for (BookedPackage bp : b.getBookedPackages()) {
                psItem.setInt(1, b.getId());
                psItem.setInt(2, bp.getConsultationPackage().getId());
                psItem.setInt(3, bp.getQuantity());
                psItem.setDouble(4, bp.getPrice());
                psItem.addBatch();
            }
            psItem.executeBatch();

            con.commit();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            try { con.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            return false;
        } finally {
            try { con.setAutoCommit(true); } catch (SQLException ex) { ex.printStackTrace(); }
        }
    }

    /** Tim kiem lich hen theo SDT khach hang. */
    public ArrayList<Booking> searchBookingByPhone(String phone) {
        String sql = baseSelect() + " WHERE c.phoneNumber LIKE ? ORDER BY b.bookDate DESC, b.bookTime DESC";
        return query(sql, "%" + phone + "%");
    }

    /** Lay danh sach lich hen dang cho xu ly (chua thanh toan, chua huy). */
    public ArrayList<Booking> getPendingBookings() {
        String sql = baseSelect() + " WHERE b.status = ? ORDER BY b.bookDate, b.bookTime";
        return queryStatus(sql, Booking.STATUS_PENDING);
    }

    /** Cap nhat ngay/gio/muc tieu cua lich hen (Sua thong tin dat lich). */
    public boolean updateBooking(Booking b) {
        String sql = "UPDATE tblBooking SET bookDate = ?, bookTime = ?, healthGoal = ?, user_id = ? WHERE id = ?";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setDate(1, b.getBookDate());
            ps.setTime(2, b.getBookTime());
            ps.setString(3, b.getHealthGoal());
            ps.setInt(4, b.getUser().getId());
            ps.setInt(5, b.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /** Cap nhat trang thai lich hen (vd: chuyen sang "Da thanh toan"). */
    public boolean updateStatus(int bookingId, String status) {
        String sql = "UPDATE tblBooking SET status = ? WHERE id = ?";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, status);
            ps.setInt(2, bookingId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ---------- helpers ----------
    private String baseSelect() {
        return "SELECT b.id, b.bookDate, b.bookTime, b.healthGoal, b.status, b.totalAmount, "
                + "c.id AS cid, c.fullName AS cname, c.phoneNumber AS cphone, "
                + "u.id AS uid, u.fullName AS uname, u.role AS urole "
                + "FROM tblBooking b "
                + "JOIN tblClient c ON b.client_id = c.id "
                + "JOIN tblUser u ON b.user_id = u.id";
    }

    private ArrayList<Booking> query(String sql, String param) {
        ArrayList<Booking> list = new ArrayList<>();
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, param);
            collect(ps, list);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    private ArrayList<Booking> queryStatus(String sql, String status) {
        ArrayList<Booking> list = new ArrayList<>();
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, status);
            collect(ps, list);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    private void collect(PreparedStatement ps, ArrayList<Booking> list) throws SQLException {
        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            Booking b = new Booking();
            b.setId(rs.getInt("id"));
            b.setBookDate(rs.getDate("bookDate"));
            b.setBookTime(rs.getTime("bookTime"));
            b.setHealthGoal(rs.getString("healthGoal"));
            b.setStatus(rs.getString("status"));
            b.setTotalAmount(rs.getDouble("totalAmount"));

            Client c = new Client();
            c.setId(rs.getInt("cid"));
            c.setFullName(rs.getString("cname"));
            c.setPhoneNumber(rs.getString("cphone"));
            b.setClient(c);

            User u = new User();
            u.setId(rs.getInt("uid"));
            u.setFullName(rs.getString("uname"));
            u.setRole(rs.getString("urole"));
            b.setUser(u);

            loadPackages(b);
            list.add(b);
        }
    }

    /** Nap danh sach goi da dat cho mot booking. */
    private void loadPackages(Booking b) throws SQLException {
        String sql = "SELECT bp.id, bp.quantity, bp.price, p.id AS pid, p.packageCode, p.name, p.price AS pprice "
                + "FROM tblBookedPackage bp JOIN tblPackage p ON bp.package_id = p.id WHERE bp.booking_id = ?";
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setInt(1, b.getId());
        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            Package p = new Package();
            p.setId(rs.getInt("pid"));
            p.setPackageCode(rs.getString("packageCode"));
            p.setName(rs.getString("name"));
            p.setPrice(rs.getDouble("pprice"));

            BookedPackage bp = new BookedPackage(p, rs.getInt("quantity"), rs.getDouble("price"));
            bp.setId(rs.getInt("id"));
            b.addBookedPackage(bp);
        }
    }
}
