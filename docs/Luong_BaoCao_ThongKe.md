# Giải thích luồng — Báo cáo doanh thu & Thống kê khách

> Ứng dụng **Liquid Nutrition** (Java Swing + MySQL, mô hình MVC/BCE)
> Hai chức năng: **Báo cáo doanh thu theo tháng** và **Thống kê lượng khách theo khung giờ**

---

## 0. Luồng điều hướng chung

Cả hai chức năng đều thuộc quyền **Manager** và đi qua cùng một đường dẫn màn hình:

```
App.java
   ↓ khởi động
LoginFrm  ── đăng nhập (UserDAO.checkLogin) ──► xác định role
   ↓ role = Manager
ManagerHomeFrm
   ↓ click "Xem báo cáo thống kê"
ManagerReportFrm  (menu chọn loại báo cáo)
   ├── click "Báo cáo doanh thu theo tháng"      ──► RevenueReportFrm
   └── click "Thống kê lượng khách theo khung giờ" ──► TrafficStatFrm
```

**Phân quyền:** `LoginFrm` đọc `role` từ DB; chỉ `Manager` mới mở được `ManagerHomeFrm` → mới thấy nút báo cáo. Consultant/Nutritionist vào màn hình riêng, không truy cập được báo cáo.

Cả hai màn hình báo cáo tuân theo cùng một khuôn mẫu xử lý 3 lớp:

```
VIEW (Frm)  →  DAO (StatDAO)  →  MODEL (DTO)
nhập liệu       truy vấn SQL       chứa kết quả
+ validate      GROUP BY           1 dòng = 1 object
+ hiển thị
```

---

## 1. Luồng: Báo cáo doanh thu theo tháng

### Các thành phần tham gia
| Lớp | File |
|---|---|
| View | `report/view/RevenueReportFrm.java` |
| DAO | `report/dao/StatDAO.java` → `getMonthlyRevenue(start, end)` |
| Model | `report/model/RevenueStat.java` |
| Tiện ích | `common/util/DateUtil.java`, `common/util/Money.java` |
| Bảng DB | `tblBill` (hóa đơn) |

### Luồng từng bước

```
1. User nhập [Từ ngày] [Đến ngày] (dd/MM/yyyy), click "Thống kê"
        │
2. RevenueReportFrm.actionPerformed()
        │
3. DateUtil.parse(txtStart), DateUtil.parse(txtEnd)
        ├─ sai định dạng → JOptionPane báo lỗi → DỪNG
        │
4. Kiểm tra start < end
        ├─ sai → JOptionPane "Ngày bắt đầu phải trước ngày kết thúc" → DỪNG
        │
5. StatDAO.getMonthlyRevenue(start, end)
        │   chạy SQL trên tblBill:
        │
        │   SELECT YEAR(exportDate) AS y, MONTH(exportDate) AS m,
        │          COUNT(id) AS cnt, SUM(totalAmount) AS revenue
        │   FROM tblBill
        │   WHERE exportDate BETWEEN ? AND ?
        │   GROUP BY YEAR(exportDate), MONTH(exportDate)
        │   ORDER BY y, m;
        │
6. Mỗi dòng ResultSet → tạo 1 RevenueStat(month, year, totalBookings, totalRevenue)
        │   → trả về ArrayList<RevenueStat>
        │
7. View: model.setRowCount(0) (xóa bảng cũ) rồi đổ từng dòng:
        │   [STT, "Tháng " + month, year, totalBookings, Money.vnd(totalRevenue)]
        │
8. Nếu danh sách rỗng → JOptionPane "Không có dữ liệu"
```

### Điểm cốt lõi cần hiểu
- **Nguồn dữ liệu là `tblBill`** — tức hóa đơn đã xuất, là **doanh thu thực đã thu**, không phải đơn đặt lịch.
- Mốc lọc thời gian là `exportDate` (ngày xuất hóa đơn).
- Việc tổng hợp (đếm đơn, cộng tiền) làm **ngay trong SQL bằng `GROUP BY`**, ứng dụng chỉ nhận kết quả đã gộp → nhẹ và nhanh.
- Sắp xếp theo `năm, tháng` tăng dần để bảng đọc theo trình tự thời gian.

---

## 2. Luồng: Thống kê lượng khách theo khung giờ

### Các thành phần tham gia
| Lớp | File |
|---|---|
| View | `report/view/TrafficStatFrm.java` |
| DAO | `report/dao/StatDAO.java` → `getCustomerTrafficByTime(start, end)` |
| Model | `report/model/TrafficStat.java` |
| Tiện ích | `common/util/DateUtil.java`, `common/util/Money.java` |
| Hằng số | `booking/model/Booking.STATUS_CANCELLED` = "Đã hủy" |
| Bảng DB | `tblBooking` (đặt lịch) |

### Luồng từng bước

```
1. User nhập [Từ ngày] [Đến ngày] (dd/MM/yyyy), click "Thống kê"
        │
2. TrafficStatFrm.actionPerformed()
        │
3. DateUtil.parse(...) cho cả 2 ô
        ├─ sai định dạng → JOptionPane báo lỗi → DỪNG
        │
4. Kiểm tra start < end
        ├─ sai → JOptionPane cảnh báo → DỪNG
        │
5. StatDAO.getCustomerTrafficByTime(start, end)
        │   chạy SQL trên tblBooking (loại đơn đã hủy):
        │
        │   SELECT HOUR(bookTime) AS h, COUNT(id) AS cnt,
        │          SUM(totalAmount) AS revenue, AVG(totalAmount) AS avgRev
        │   FROM tblBooking
        │   WHERE bookDate BETWEEN ? AND ? AND status <> ?   -- ? = "Đã hủy"
        │   GROUP BY HOUR(bookTime)
        │   ORDER BY revenue DESC;
        │
6. Mỗi dòng ResultSet:
        │   h = giờ (0..23)
        │   frame = String.format("%02d:00 - %02d:00", h, h+1)  → vd "09:00 - 10:00"
        │   → tạo TrafficStat(frame, customerCount, avgRevenue, totalRevenue)
        │   → trả về ArrayList<TrafficStat>
        │
7. View: model.setRowCount(0) rồi đổ từng dòng:
        │   [STT, timeFrame, customerCount, Money.vnd(avgRevenue), Money.vnd(totalRevenue)]
        │
8. Nếu danh sách rỗng → JOptionPane "Không có dữ liệu"
```

### Điểm cốt lõi cần hiểu
- **Nguồn dữ liệu là `tblBooking`** — đếm theo **lượt khách đặt lịch**, không phải hóa đơn.
- Điều kiện `status <> "Đã hủy"` **loại bỏ đơn hủy** → phản ánh đúng lưu lượng khách thực.
- Gom nhóm theo `HOUR(bookTime)` để biết khách tập trung vào giờ nào trong ngày.
- **Sắp xếp `ORDER BY revenue DESC`** → khung giờ "vàng" (doanh thu cao nhất) luôn ở đầu bảng, giúp quản lý ra quyết định bố trí nhân sự.
- Chuỗi khung giờ được **ghép ở tầng Java** (`%02d:00 - %02d:00`), không phải trong SQL.

---

## 3. So sánh nhanh 2 luồng

| Tiêu chí | Doanh thu tháng | Khách theo khung giờ |
|---|---|---|
| View | `RevenueReportFrm` | `TrafficStatFrm` |
| Method DAO | `getMonthlyRevenue` | `getCustomerTrafficByTime` |
| Model | `RevenueStat` | `TrafficStat` |
| Bảng nguồn | `tblBill` (hóa đơn) | `tblBooking` (đặt lịch) |
| Cột lọc thời gian | `exportDate` | `bookDate` |
| Gom nhóm theo | `YEAR + MONTH` | `HOUR(bookTime)` |
| Sắp xếp | năm, tháng ↑ | tổng doanh thu ↓ |
| Lọc đặc biệt | (không) | loại `status = "Đã hủy"` |
| Ý nghĩa | Tiền thật đã thu theo tháng | Lưu lượng khách theo giờ |

**Điểm chung của cả hai luồng:**
1. Validate input (định dạng ngày + logic start < end) trước khi truy vấn.
2. Tổng hợp dữ liệu bằng SQL `GROUP BY` ngay tại DB.
3. Mỗi dòng kết quả ánh xạ thành 1 đối tượng Model (DTO).
4. View đổ Model ra `JTable`, tiền định dạng qua `Money.vnd()`.
5. Tách lớp rõ ràng theo MVC (View / DAO / Model) → dễ test, dễ bảo trì.
