package com.liquidnutrition.dao;
import com.liquidnutrition.common.dao.DAO;

/** Tien ich kiem tra ket noi CSDL de bo qua test khi MySQL chua chay (build khong fail). */
final class DbTestSupport {
    private DbTestSupport() {
    }

    static boolean dbAvailable() {
        new DAO(); // kich hoat ket noi Singleton
        return DAO.con != null;
    }
}
