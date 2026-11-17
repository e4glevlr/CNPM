package com.liquidnutrition.dao;
import com.liquidnutrition.report.dao.StatDAO;

import com.liquidnutrition.report.model.RevenueStat;
import com.liquidnutrition.report.model.TrafficStat;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.sql.Date;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/** Kiem thu don vi tang DAO bao cao: tong hop doanh thu thang + luong khach theo khung gio. */
class StatDAOTest {
    private static StatDAO dao;
    private static final Date START = Date.valueOf("2026-01-01");
    private static final Date END   = Date.valueOf("2026-12-31");

    @BeforeAll
    static void setup() {
        assumeTrue(DbTestSupport.dbAvailable(), "Bo qua: chua ket noi duoc MySQL");
        dao = new StatDAO();
    }

    @Test
    void testMonthlyRevenue_HasData() {
        ArrayList<RevenueStat> list = dao.getMonthlyRevenue(START, END);
        assertFalse(list.isEmpty(), "Phai co doanh thu trong nam 2026");
        boolean hasApril = list.stream().anyMatch(r -> r.getMonth() == 4 && r.getYear() == 2026);
        assertTrue(hasApril, "Phai tong hop duoc doanh thu thang 4/2026");
    }

    @Test
    void testMonthlyRevenue_EmptyRange() {
        ArrayList<RevenueStat> list = dao.getMonthlyRevenue(
                Date.valueOf("2030-01-01"), Date.valueOf("2030-12-31"));
        assertTrue(list.isEmpty(), "Khoang khong co hoa don phai tra ve rong");
    }

    @Test
    void testTraffic_SortedByRevenueDesc() {
        ArrayList<TrafficStat> list = dao.getCustomerTrafficByTime(START, END);
        assertFalse(list.isEmpty(), "Phai co du lieu luong khach");
        for (int i = 1; i < list.size(); i++) {
            assertTrue(list.get(i - 1).getTotalRevenue() >= list.get(i).getTotalRevenue(),
                    "Ket qua phai duoc sap xep giam dan theo tong doanh thu");
        }
    }
}
