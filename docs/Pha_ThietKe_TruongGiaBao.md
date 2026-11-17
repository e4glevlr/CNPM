# PHA THIẾT KẾ
# HỆ THỐNG QUẢN LÝ TƯ VẤN DINH DƯỠNG LIQUID NUTRITION

**Phạm vi phụ trách:** Use case *Xem báo cáo doanh thu theo tháng* và Use case *Xem thống kê lượng khách theo khung giờ*.

**Thành viên:** Trương Gia Bảo

---

## I. THIẾT KẾ LỚP THỰC THỂ

### 1.1. Lớp User (Nhân viên)
Lưu trữ thông tin nhân sự nội bộ thực hiện thao tác trên hệ thống. Trong phạm vi hai use case này, tác nhân là **Người quản lý (Manager)** đăng nhập để xem báo cáo.
Thuộc tính: id (int), username (String), password (String), fullName (String), role (String), phoneNumber (String).

### 1.2. Lớp Client (Khách hàng)
Lưu trữ thông tin khách hàng. Là tác nhân phát sinh lượt đặt lịch — nguồn dữ liệu để thống kê lượng khách.
Thuộc tính: id (int), fullName (String), phoneNumber (String), email (String), address (String), weight (float), height (float).

### 1.3. Lớp Booking (Đặt lịch tư vấn)
Lưu trữ thông tin khách hàng đăng ký gói dịch vụ. Là **nguồn dữ liệu** cho thống kê lượng khách theo khung giờ (gom nhóm theo giờ đặt lịch `bookTime`, loại trừ lịch đã hủy).
Thuộc tính: id (int), bookDate (Date), bookTime (Time), healthGoal (String), status (String), totalAmount (double), client (Client), user (User).
Hằng trạng thái: `STATUS_PENDING = "Chờ tư vấn"`, `STATUS_PAID = "Đã thanh toán"`, `STATUS_CANCELLED = "Đã hủy"`.

### 1.4. Lớp Bill (Hóa đơn)
Lưu trữ thông tin giao dịch tài chính sau khi khách thanh toán thành công cho một đơn đặt lịch. Là **nguồn dữ liệu** cho báo cáo doanh thu theo tháng (gom nhóm theo `YEAR/MONTH` của `exportDate`).
Thuộc tính: id (int), exportDate (Date), totalAmount (double), paymentMethod (String), booking (Booking), user (User).

### 1.5. Lớp RevenueStat (Thống kê doanh thu theo tháng)
Lớp thực thể **logic** dùng để tổng hợp dữ liệu báo cáo, **không** lưu trực tiếp thành bảng độc lập mà được trích xuất từ dữ liệu hóa đơn bằng các hàm tổng hợp SQL (`SUM`, `COUNT`, `GROUP BY`).
Thuộc tính: month (int), year (int), totalBookings (int), totalRevenue (double).

### 1.6. Lớp TrafficStat (Thống kê lượng khách theo khung giờ)
Lớp thực thể **logic** dùng để tổng hợp dữ liệu báo cáo, **không** lưu trực tiếp thành bảng độc lập mà được trích xuất từ dữ liệu đặt lịch bằng các hàm tổng hợp SQL (`COUNT`, `SUM`, `AVG`, `GROUP BY HOUR`).
Thuộc tính: timeFrame (String), customerCount (int), avgRevenue (double), totalRevenue (double).

> **Ghi chú thiết kế:** Doanh thu và lượng khách là các **giá trị dẫn xuất** — được tính tại thời điểm xem báo cáo, không lưu thành bảng vật lý. Hai lớp `RevenueStat`, `TrafficStat` chỉ đóng vai trò DTO vận chuyển kết quả truy vấn tổng hợp từ tầng DAO lên tầng giao diện.

---

## II. THIẾT KẾ CƠ SỞ DỮ LIỆU

Hai use case của Trương Gia Bảo **không sinh thêm bảng mới** mà truy vấn tổng hợp (read-only) trên các bảng nghiệp vụ sẵn có. Hai bảng nguồn trực tiếp là `tblBill` (doanh thu) và `tblBooking` (lượng khách).

### Bảng tblBill: Lưu thông tin hóa đơn giao dịch tài chính *(nguồn của báo cáo doanh thu)*

| Cột | Kiểu dữ liệu | Ghi chú |
|---|---|---|
| id | int | Khóa chính, tự động tăng |
| booking_id | int | Khóa ngoại (liên kết duy nhất đến tblBooking) |
| user_id | int | Khóa ngoại (nhân viên lập hóa đơn, liên kết tblUser) |
| exportDate | date | Ngày xuất hóa đơn — **trục thời gian để gom nhóm theo tháng** |
| totalAmount | decimal(18,2) | Số tiền thực thu — **giá trị được SUM để tính doanh thu** |
| paymentMethod | varchar | Phương thức thanh toán (Tiền mặt, Chuyển khoản) |

### Bảng tblBooking: Lưu thông tin khách đăng ký đặt lịch *(nguồn của thống kê lượng khách)*

| Cột | Kiểu dữ liệu | Ghi chú |
|---|---|---|
| id | int | Khóa chính, tự động tăng |
| client_id | int | Khóa ngoại (liên kết đến tblClient) |
| user_id | int | Khóa ngoại (chuyên gia/nhân viên phụ trách, liên kết tblUser) |
| bookDate | date | Ngày đặt lịch — dùng lọc khoảng thời gian báo cáo |
| bookTime | time | Giờ đặt lịch — **gom nhóm theo `HOUR(bookTime)` để chia khung giờ** |
| healthGoal | varchar | Mục tiêu sức khỏe của khách |
| status | varchar | Trạng thái đơn (Chờ tư vấn / Đã thanh toán / Đã hủy) — **loại trừ "Đã hủy" khi thống kê** |
| totalAmount | decimal(18,2) | Tổng tạm tính của đơn — dùng SUM/AVG doanh thu theo khung giờ |

### Bảng tblUser: Lưu thông tin nhân sự nội bộ *(tác nhân Manager đăng nhập xem báo cáo)*

| Cột | Kiểu dữ liệu | Ghi chú |
|---|---|---|
| id | int | Khóa chính, tự động tăng |
| username | varchar | Tên tài khoản đăng nhập |
| password | varchar | Mật khẩu tài khoản |
| fullName | varchar | Họ và tên nhân viên |
| role | varchar | Vai trò/Chức vụ (Consultant, Manager) |
| phoneNumber | varchar | Số điện thoại nhân viên |

> Hai báo cáo chỉ **đọc** dữ liệu, không INSERT/UPDATE/DELETE. Vì vậy không phát sinh bảng `tblRevenueStat` hay `tblTrafficStat` — kết quả là giá trị dẫn xuất, sinh ra tại thời điểm truy vấn.

---

## III. THIẾT KẾ CHI TIẾT CÁC MODULE

### 1. Thiết kế chi tiết module Báo cáo doanh thu theo tháng

#### 1.1. Thiết kế tĩnh

**1) Tầng Giao diện (Boundary Classes)**

- **ManagerHomeFrm:**
  - Chức năng: Màn hình chính của Người quản lý.
  - Thành phần: btnReport (Xem báo cáo thống kê), btnLogout.
- **ManagerReportFrm:**
  - Chức năng: Menu điều hướng, cho chọn loại báo cáo cần xem.
  - Thành phần: btnRevenue (Báo cáo doanh thu theo tháng), btnTraffic (Thống kê lượng khách theo khung giờ), btnBack.
- **RevenueReportFrm:**
  - Chức năng: Nhập khoảng thời gian và hiển thị bảng doanh thu theo tháng.
  - Thành phần cần vẽ: cboType (loại báo cáo), txtStart (Từ ngày), txtEnd (Đến ngày), btnView (Thống kê), btnBack, table (JTable kết quả).

**2) Tầng Điều khiển / Truy xuất dữ liệu (Control/DAO Classes)**

- **StatDAO** (kế thừa lớp cơ sở `DAO` — dùng chung kết nối Singleton tới MySQL):
  - `+ getMonthlyRevenue(Date start, Date end): ArrayList<RevenueStat>`
    Tổng hợp doanh thu thực thu từ `tblBill` trong khoảng ngày, gom nhóm theo `YEAR(exportDate), MONTH(exportDate)`, sắp xếp tăng dần theo thời gian.
- **DateUtil** (tiện ích): `+ parse(String): Date` — đọc/kiểm tra ngày định dạng `dd/MM/yyyy`.
- **Money** (tiện ích): `+ vnd(double): String` — định dạng tiền tệ VND để hiển thị.

**3) Tầng Thực thể (Entity Classes)**

- **RevenueStat:** month, year, totalBookings, totalRevenue.
- **Bill** (nguồn dữ liệu): id, exportDate, totalAmount, paymentMethod.
- **User:** id, username, fullName.

#### 1.2. Thiết kế động (Scenario chức năng Xem báo cáo doanh thu theo tháng)

1. Người quản lý đăng nhập, tại **ManagerHomeFrm** nhấn "Xem báo cáo thống kê".
2. **ManagerReportFrm** hiển thị, Người quản lý nhấn "Báo cáo doanh thu theo tháng".
3. **RevenueReportFrm** hiển thị với loại báo cáo = *Doanh thu theo tháng*. Người quản lý nhập **Từ ngày** – **Đến ngày** (dd/MM/yyyy) rồi nhấn "Thống kê".
4. Phương thức `actionPerformed()` của RevenueReportFrm gọi `DateUtil.parse()` kiểm tra định dạng và điều kiện *ngày bắt đầu ≤ ngày kết thúc*; nếu sai → hiển thị thông báo lỗi và dừng.
5. Nếu hợp lệ, gọi `StatDAO.getMonthlyRevenue(start, end)`.
6. **StatDAO** chạy truy vấn tổng hợp trên `tblBill`: `SUM(totalAmount)`, `COUNT(id)`, `GROUP BY YEAR(exportDate), MONTH(exportDate)`, `ORDER BY year, month`.
7. Kết quả được đóng gói thành danh sách `RevenueStat` và đổ ra **JTable** với các cột: STT, Tháng, Năm, Tổng số đơn, Tổng doanh thu (định dạng VND qua `Money.vnd`).
8. Nếu danh sách rỗng → hiển thị "Không có dữ liệu trong khoảng thời gian này!".

---

### 2. Thiết kế chi tiết module Thống kê lượng khách theo khung giờ

#### 2.1. Thiết kế tĩnh

**1) Tầng Giao diện (Boundary Classes)**

- **ManagerHomeFrm:** Màn hình chính của Người quản lý (btnReport, btnLogout).
- **ManagerReportFrm:** Menu chọn báo cáo (btnTraffic, btnRevenue, btnBack).
- **TrafficStatFrm:** Giao diện nhập khoảng thời gian và hiển thị bảng lượng khách theo khung giờ.
  - Thành phần cần vẽ: txtStart (Từ ngày), txtEnd (Đến ngày), btnView (Thống kê), btnBack, table (JTable kết quả).

**2) Tầng Điều khiển / Truy xuất dữ liệu (Control/DAO Classes)**

- **StatDAO:**
  - `+ getCustomerTrafficByTime(Date start, Date end): ArrayList<TrafficStat>`
    Đếm số lượt đặt lịch và tính doanh thu theo từng khung giờ (`GROUP BY HOUR(bookTime)`), **loại trừ** lịch trạng thái "Đã hủy", **sắp xếp giảm dần theo tổng doanh thu**.
- **DateUtil**, **Money** (tiện ích như trên).

**3) Tầng Thực thể (Entity Classes)**

- **TrafficStat:** timeFrame, customerCount, avgRevenue, totalRevenue.
- **Booking** (nguồn dữ liệu): id, bookDate, bookTime, status, totalAmount.

#### 2.2. Thiết kế động (Scenario chức năng Xem thống kê lượng khách theo khung giờ)

1. Người quản lý tại **ManagerHomeFrm** nhấn "Xem báo cáo thống kê".
2. **ManagerReportFrm** hiển thị, Người quản lý nhấn "Thống kê lượng khách theo khung giờ".
3. **TrafficStatFrm** hiển thị. Người quản lý nhập **Từ ngày** – **Đến ngày** rồi nhấn "Thống kê".
4. Phương thức `actionPerformed()` của TrafficStatFrm gọi `DateUtil.parse()` kiểm tra định dạng và điều kiện ngày; nếu sai → thông báo lỗi và dừng.
5. Nếu hợp lệ, gọi `StatDAO.getCustomerTrafficByTime(start, end)`.
6. **StatDAO** chạy truy vấn trên `tblBooking`: `COUNT(id)`, `SUM(totalAmount)`, `AVG(totalAmount)`, `GROUP BY HOUR(bookTime)`, điều kiện `status <> 'Đã hủy'`, `ORDER BY revenue DESC`.
7. Mỗi dòng kết quả được chuyển thành khung giờ dạng `"HH:00 - HH:00"` và đóng gói thành `TrafficStat`; danh sách đổ ra **JTable** với các cột: STT, Khung giờ, TB số lượng khách, TB doanh thu/khách, Tổng doanh thu.
8. Bảng đã được CSDL sắp xếp **giảm dần theo tổng doanh thu** → Người quản lý nhận biết ngay khung giờ cao điểm để phân bổ nguồn lực.
9. Nếu danh sách rỗng → hiển thị "Không có dữ liệu trong khoảng thời gian này!".
