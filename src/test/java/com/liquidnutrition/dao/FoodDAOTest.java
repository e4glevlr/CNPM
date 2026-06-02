package com.liquidnutrition.dao;
import com.liquidnutrition.food.dao.FoodDAO;

import com.liquidnutrition.food.model.Food;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/** Kiem thu don vi cho nghiep vu quan ly thuc pham (tang DAO). */
class FoodDAOTest {
    private static FoodDAO dao;

    @BeforeAll
    static void setup() {
        assumeTrue(DbTestSupport.dbAvailable(), "Bo qua: chua ket noi duoc MySQL");
        dao = new FoodDAO();
    }

    @Test
    void testAddAndSearchFood_Success() {
        Food f = new Food();
        f.setFoodCode("JUNIT_TP");
        f.setCategory("Test");
        f.setName("Mon kiem thu JUnit");
        f.setCalories(123);
        f.setProtein(10);

        assertTrue(dao.addFood(f), "Them thuc pham phai thanh cong");
        assertTrue(f.getId() > 0, "Phai sinh ID tu tang");

        ArrayList<Food> result = dao.searchFood("JUnit");
        assertFalse(result.isEmpty(), "Phai tim thay mon vua them");

        // Don dep
        assertTrue(dao.deleteFood(f.getId()));
    }

    @Test
    void testSearchFood_NotFound() {
        ArrayList<Food> result = dao.searchFood("KHONG_TON_TAI_XYZ_123");
        assertTrue(result.isEmpty(), "Tu khoa khong khop phai tra ve danh sach rong");
    }
}
