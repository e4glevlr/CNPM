package com.liquidnutrition.customer.dao;
import com.liquidnutrition.common.dao.DAO;

import com.liquidnutrition.customer.model.User;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

/** DAO xu ly nghiep vu dang nhap va quan ly nhan vien. */
public class UserDAO extends DAO {
    public UserDAO() {
        super();
    }

    /** Kiem tra dang nhap. Neu hop le, dien thong tin profile vao {@code user}. */
    public boolean checkLogin(User user) {
        String sql = "SELECT id, fullName, role, phoneNumber, email, note "
                + "FROM tblUser WHERE username = ? AND password = ?";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPassword());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                user.setId(rs.getInt("id"));
                user.setFullName(rs.getString("fullName"));
                user.setRole(rs.getString("role"));
                user.setPhoneNumber(rs.getString("phoneNumber"));
                user.setEmail(rs.getString("email"));
                user.setNote(rs.getString("note"));
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /** Tim kiem nhan vien theo ten hoac vai tro. */
    public ArrayList<User> searchStaff(String keyword) {
        ArrayList<User> list = new ArrayList<>();
        String sql = "SELECT id, username, fullName, role, phoneNumber, email, note "
                + "FROM tblUser WHERE fullName LIKE ? OR role LIKE ? ORDER BY fullName";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(map(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /** Lay danh sach nhan su theo vai tro (vd: chi cac Nutritionist). */
    public ArrayList<User> findByRole(String role) {
        ArrayList<User> list = new ArrayList<>();
        String sql = "SELECT id, username, fullName, role, phoneNumber, email, note "
                + "FROM tblUser WHERE role = ? ORDER BY fullName";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, role);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(map(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean addStaff(User u) {
        String sql = "INSERT INTO tblUser(username, password, fullName, role, phoneNumber, email, note) "
                + "VALUES(?,?,?,?,?,?,?)";
        try {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, u.getUsername());
            ps.setString(2, u.getPassword() == null ? "123456" : u.getPassword());
            ps.setString(3, u.getFullName());
            ps.setString(4, u.getRole());
            ps.setString(5, u.getPhoneNumber());
            ps.setString(6, u.getEmail());
            ps.setString(7, u.getNote());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                u.setId(keys.getInt(1));
            }
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateStaff(User u) {
        String sql = "UPDATE tblUser SET fullName = ?, role = ?, phoneNumber = ?, email = ?, note = ? WHERE id = ?";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, u.getFullName());
            ps.setString(2, u.getRole());
            ps.setString(3, u.getPhoneNumber());
            ps.setString(4, u.getEmail());
            ps.setString(5, u.getNote());
            ps.setInt(6, u.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteStaff(int id) {
        String sql = "DELETE FROM tblUser WHERE id = ?";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /** Kiem tra trung username (phuc vu them moi nhan vien). */
    public boolean isUsernameExists(String username) {
        String sql = "SELECT 1 FROM tblUser WHERE username = ?";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, username);
            return ps.executeQuery().next();
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private User map(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getInt("id"));
        u.setUsername(rs.getString("username"));
        u.setFullName(rs.getString("fullName"));
        u.setRole(rs.getString("role"));
        u.setPhoneNumber(rs.getString("phoneNumber"));
        u.setEmail(rs.getString("email"));
        u.setNote(rs.getString("note"));
        return u;
    }
}
