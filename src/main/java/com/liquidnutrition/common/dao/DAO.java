package com.liquidnutrition.common.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Lop co so (Base class) chua bien ket noi tinh {@code Connection con}.
 * Ap dung mau Singleton: toan he thong dung chung mot phien ket noi MySQL.
 *
 * Cau hinh ket noi co the ghi de qua bien moi truong:
 *   DB_URL, DB_USER, DB_PASSWORD
 * Mac dinh tro toi CSDL liquid_nutrition tren localhost (xem docker-compose.yml).
 */
public class DAO {
    public static Connection con;

    private static String env(String key, String fallback) {
        String v = System.getenv(key);
        return (v == null || v.isBlank()) ? fallback : v;
    }

    public DAO() {
        if (con == null) {
            String dbUrl = env("DB_URL",
                    "jdbc:mysql://localhost:3306/liquid_nutrition"
                            + "?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true&characterEncoding=UTF-8");
            String dbClass = "com.mysql.cj.jdbc.Driver";
            String username = env("DB_USER", "root");
            String password = env("DB_PASSWORD", "root");

            try {
                Class.forName(dbClass);
                con = DriverManager.getConnection(dbUrl, username, password);
                System.out.println("Ket noi CSDL Liquid Nutrition thanh cong!");
            } catch (ClassNotFoundException | SQLException e) {
                System.out.println("Loi ket noi CSDL: " + e.getMessage());
            }
        }
    }
}
