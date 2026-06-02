package com.liquidnutrition.customer.dao;
import com.liquidnutrition.common.dao.DAO;

import com.liquidnutrition.customer.model.Client;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

/** DAO quan ly ho so khach hang. */
public class ClientDAO extends DAO {
    public ClientDAO() {
        super();
    }

    public ArrayList<Client> searchClient(String keyword) {
        ArrayList<Client> list = new ArrayList<>();
        String sql = "SELECT * FROM tblClient WHERE fullName LIKE ? OR phoneNumber LIKE ? ORDER BY fullName";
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

    public Client getById(int id) {
        String sql = "SELECT * FROM tblClient WHERE id = ?";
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

    public boolean addClient(Client c) {
        String sql = "INSERT INTO tblClient(fullName, phoneNumber, email, address, weight, height, healthNote) "
                + "VALUES(?,?,?,?,?,?,?)";
        try {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            bind(ps, c);
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                c.setId(keys.getInt(1));
            }
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateClient(Client c) {
        String sql = "UPDATE tblClient SET fullName = ?, phoneNumber = ?, email = ?, address = ?, "
                + "weight = ?, height = ?, healthNote = ? WHERE id = ?";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            bind(ps, c);
            ps.setInt(8, c.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteClient(int id) {
        String sql = "DELETE FROM tblClient WHERE id = ?";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private void bind(PreparedStatement ps, Client c) throws SQLException {
        ps.setString(1, c.getFullName());
        ps.setString(2, c.getPhoneNumber());
        ps.setString(3, c.getEmail());
        ps.setString(4, c.getAddress());
        ps.setFloat(5, c.getWeight());
        ps.setFloat(6, c.getHeight());
        ps.setString(7, c.getHealthNote());
    }

    private Client map(ResultSet rs) throws SQLException {
        Client c = new Client();
        c.setId(rs.getInt("id"));
        c.setFullName(rs.getString("fullName"));
        c.setPhoneNumber(rs.getString("phoneNumber"));
        c.setEmail(rs.getString("email"));
        c.setAddress(rs.getString("address"));
        c.setWeight(rs.getFloat("weight"));
        c.setHeight(rs.getFloat("height"));
        c.setHealthNote(rs.getString("healthNote"));
        return c;
    }
}
