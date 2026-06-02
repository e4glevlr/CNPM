package com.liquidnutrition.food.dao;
import com.liquidnutrition.common.dao.DAO;

import com.liquidnutrition.food.model.Package;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

/** DAO quan ly goi tu van / giao an dinh duong. */
public class PackageDAO extends DAO {
    public PackageDAO() {
        super();
    }

    public ArrayList<Package> searchPackage(String keyword) {
        ArrayList<Package> list = new ArrayList<>();
        String sql = "SELECT * FROM tblPackage WHERE name LIKE ? OR packageCode LIKE ? ORDER BY name";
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

    /** Lay tat ca goi (phuc vu man hinh dat lich). */
    public ArrayList<Package> findAll() {
        return searchPackage("");
    }

    public Package getById(int id) {
        String sql = "SELECT * FROM tblPackage WHERE id = ?";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return map(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean addPackage(Package p) {
        String sql = "INSERT INTO tblPackage(packageCode, name, maxDuration, description, price) VALUES(?,?,?,?,?)";
        try {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            bind(ps, p);
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                p.setId(keys.getInt(1));
            }
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updatePackage(Package p) {
        String sql = "UPDATE tblPackage SET packageCode = ?, name = ?, maxDuration = ?, description = ?, price = ? WHERE id = ?";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            bind(ps, p);
            ps.setInt(6, p.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deletePackage(int id) {
        String sql = "DELETE FROM tblPackage WHERE id = ?";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private void bind(PreparedStatement ps, Package p) throws SQLException {
        ps.setString(1, p.getPackageCode());
        ps.setString(2, p.getName());
        ps.setInt(3, p.getMaxDuration());
        ps.setString(4, p.getDescription());
        ps.setDouble(5, p.getPrice());
    }

    private Package map(ResultSet rs) throws SQLException {
        Package p = new Package();
        p.setId(rs.getInt("id"));
        p.setPackageCode(rs.getString("packageCode"));
        p.setName(rs.getString("name"));
        p.setMaxDuration(rs.getInt("maxDuration"));
        p.setDescription(rs.getString("description"));
        p.setPrice(rs.getDouble("price"));
        return p;
    }
}
