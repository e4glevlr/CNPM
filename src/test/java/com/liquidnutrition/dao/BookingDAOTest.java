package com.liquidnutrition.dao;
import com.liquidnutrition.booking.dao.BookingDAO;

import com.liquidnutrition.booking.model.Booking;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.sql.Date;
import java.sql.Time;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Kiem thu don vi cho nghiep vu dat lich - trong tam la quy tac chong trung lich.
 * (Pha cai dat bo sung cho module cua Toan.)
 */
class BookingDAOTest {
    private static BookingDAO dao;

    @BeforeAll
    static void setup() {
        assumeTrue(DbTestSupport.dbAvailable(), "Bo qua: chua ket noi duoc MySQL");
        dao = new BookingDAO();
    }

    @Test
    void testIsSlotTaken_DetectsConflict() {
        // Du lieu mau: chuyen gia id=4 da co lich 2026-04-05 09:00
        boolean taken = dao.isSlotTaken(4, Date.valueOf("2026-04-05"), Time.valueOf("09:00:00"), 0);
        assertTrue(taken, "Phai phat hien trung lich voi du lieu mau");
    }

    @Test
    void testIsSlotTaken_FreeSlot() {
        boolean taken = dao.isSlotTaken(4, Date.valueOf("2030-01-01"), Time.valueOf("06:00:00"), 0);
        assertFalse(taken, "Khung gio tuong lai phai con trong");
    }

    @Test
    void testGetPendingBookings_NotPaid() {
        for (Booking b : dao.getPendingBookings()) {
            assertEquals(Booking.STATUS_PENDING, b.getStatus(),
                    "Danh sach cho chi chua booking trang thai 'Cho tu van'");
        }
    }
}
