package com.liquidnutrition.food.dao;
import com.liquidnutrition.common.dao.DAO;

import com.liquidnutrition.food.model.Food;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

/** DAO quan ly danh muc thuc pham. */
public class FoodDAO extends DAO {
    public FoodDAO() {
        super();
    }

    public boolean addFood(Food f) {
        String sql = "INSERT INTO tblFood(foodCode, category, name, description, calories, protein, carbs, fat, fiber) "
                + "VALUES(?,?,?,?,?,?,?,?,?)";
        try {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            bind(ps, f);
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                f.setId(keys.getInt(1));
            }
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public ArrayList<Food> searchFood(String keyword) {
        ArrayList<Food> list = new ArrayList<>();
        String sql = "SELECT * FROM tblFood WHERE name LIKE ? OR foodCode LIKE ? ORDER BY name";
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

    public boolean updateFood(Food f) {
        String sql = "UPDATE tblFood SET foodCode = ?, category = ?, name = ?, description = ?, "
                + "calories = ?, protein = ?, carbs = ?, fat = ?, fiber = ? WHERE id = ?";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            bind(ps, f);
            ps.setInt(10, f.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteFood(int id) {
        String sql = "DELETE FROM tblFood WHERE id = ?";
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private void bind(PreparedStatement ps, Food f) throws SQLException {
        ps.setString(1, f.getFoodCode());
        ps.setString(2, f.getCategory());
        ps.setString(3, f.getName());
        ps.setString(4, f.getDescription());
        ps.setDouble(5, f.getCalories());
        ps.setDouble(6, f.getProtein());
        ps.setDouble(7, f.getCarbs());
        ps.setDouble(8, f.getFat());
        ps.setDouble(9, f.getFiber());
    }

    private Food map(ResultSet rs) throws SQLException {
        Food f = new Food();
        f.setId(rs.getInt("id"));
        f.setFoodCode(rs.getString("foodCode"));
        f.setCategory(rs.getString("category"));
        f.setName(rs.getString("name"));
        f.setDescription(rs.getString("description"));
        f.setCalories(rs.getDouble("calories"));
        f.setProtein(rs.getDouble("protein"));
        f.setCarbs(rs.getDouble("carbs"));
        f.setFat(rs.getDouble("fat"));
        f.setFiber(rs.getDouble("fiber"));
        return f;
    }
}
