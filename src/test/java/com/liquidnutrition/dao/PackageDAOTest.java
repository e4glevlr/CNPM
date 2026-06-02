package com.liquidnutrition.dao;
import com.liquidnutrition.food.dao.PackageDAO;

import com.liquidnutrition.food.model.Package;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/** Kiem thu don vi cho nghiep vu tim kiem va sua goi tu van. */
class PackageDAOTest {
    private static PackageDAO dao;

    @BeforeAll
    static void setup() {
        assumeTrue(DbTestSupport.dbAvailable(), "Bo qua: chua ket noi duoc MySQL");
        dao = new PackageDAO();
    }

    @Test
    void testSearchPackage_Found() {
        ArrayList<Package> result = dao.searchPackage("giam can");
        assertFalse(result.isEmpty(), "Du lieu mau phai co goi giam can");
    }

    @Test
    void testUpdatePackage_Success() {
        ArrayList<Package> list = dao.searchPackage("GC01");
        assumeTrue(!list.isEmpty(), "Can du lieu mau GC01");
        Package p = list.get(0);

        int original = p.getMaxDuration();
        p.setMaxDuration(original + 5);
        assertTrue(dao.updatePackage(p), "Cap nhat goi phai thanh cong");

        // Khoi phuc gia tri goc
        p.setMaxDuration(original);
        dao.updatePackage(p);
    }
}
