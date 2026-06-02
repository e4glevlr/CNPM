package com.liquidnutrition.booking.dao;
import com.liquidnutrition.common.dao.DAO;

import com.liquidnutrition.booking.model.AssignedMenu;
import com.liquidnutrition.booking.model.MenuItem;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * DAO luu thuc don da chi dinh (transaction: tblAssignedMenu + tblMenuItem).
 * (Thuoc pham vi Thiet lap thuc don - thanh vien Toan.)
 */
public class AssignedMenuDAO extends DAO {
    public AssignedMenuDAO() {
        super();
    }

    public boolean addAssignedMenu(AssignedMenu menu) {
        String sqlMenu = "INSERT INTO tblAssignedMenu(booking_id, user_id, totalCalories) VALUES(?,?,?)";
        String sqlItem = "INSERT INTO tblMenuItem(menu_id, food_id, quantity, currentCalories) VALUES(?,?,?,?)";
        try {
            con.setAutoCommit(false);
            menu.calculateTotalCalories();

            PreparedStatement ps = con.prepareStatement(sqlMenu, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, menu.getBooking().getId());
            ps.setInt(2, menu.getUser().getId());
            ps.setDouble(3, menu.getTotalCalories());
            ps.executeUpdate();

            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                menu.setId(keys.getInt(1));
            }

            PreparedStatement psItem = con.prepareStatement(sqlItem);
            for (MenuItem item : menu.getMenuItems()) {
                psItem.setInt(1, menu.getId());
                psItem.setInt(2, item.getFood().getId());
                psItem.setFloat(3, item.getQuantity());
                psItem.setDouble(4, item.getCurrentCalories());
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
}
