# Liquid Nutrition — Hệ thống quản lý trung tâm dinh dưỡng

Ứng dụng desktop quản lý trung tâm tư vấn dinh dưỡng (đồ án Nhập môn CNPM), xây dựng từ tài liệu `design.txt`.

- **Ngôn ngữ / GUI:** Java (Swing)
- **CSDL:** MySQL 8 (qua JDBC `mysql-connector-j`)
- **Kiến trúc:** MVC (model / dao / view) — đúng theo thiết kế trong tài liệu
- **Build:** Maven
- **Test:** JUnit 5

## 1. Yêu cầu môi trường
- JDK 17+ (đã test với JDK 25)
- Maven 3.9+
- Docker (để chạy MySQL) — hoặc một MySQL server có sẵn

## 2. Chạy nhanh (1 lệnh)
```bash
./run.sh
```
Script sẽ: bật MySQL bằng Docker → nạp schema + dữ liệu mẫu (`db/init.sql`) → build → chạy app.

## 3. Chạy thủ công
```bash
# B1: Bật MySQL
docker compose up -d

# B2: Nạp schema + dữ liệu mẫu (Docker Desktop trên macOS không bind-mount được nên nạp bằng exec)
docker exec -i liquid_nutrition_mysql mysql -uroot -proot < db/init.sql

# B3: Build & chạy
mvn package -DskipTests
java -jar target/liquid-nutrition.jar

# Hoặc chạy trực tiếp khi phát triển:
mvn exec:java
```

### Cấu hình kết nối CSDL
Mặc định: `jdbc:mysql://localhost:3306/liquid_nutrition`, user `root`, mật khẩu `root`.
Có thể ghi đè qua biến môi trường: `DB_URL`, `DB_USER`, `DB_PASSWORD`.

## 4. Tài khoản đăng nhập mẫu (mật khẩu đều là `123456`)
| Tài khoản | Vai trò | Chức năng |
|---|---|---|
| `manager01` | Manager (Quản lý) | Quản lý món ăn, gói, khách hàng, nhân viên; xem 3 báo cáo |
| `tuvan01`, `tuvan02` | Consultant (Tư vấn) | Đặt lịch, sửa lịch, thanh toán |
| `chuyengia01`, `chuyengia02` | Nutritionist (Chuyên gia) | Thiết lập thực đơn |

## 5. Chạy kiểm thử (cần MySQL đang chạy)
```bash
mvn test
```
> Test ở tầng DAO. Nếu không kết nối được MySQL, các test tự **bỏ qua** (assumeTrue) để build không fail.

## 6. Cấu trúc dự án
```
src/main/java/com/liquidnutrition/
├── App.java                 # main → LoginFrm
├── model/                   # Entity: User, Client, Food, Package, Booking,
│   │                        #   BookedPackage, AssignedMenu, MenuItem, Bill
│   └── report/              # DTO báo cáo: PackageStat, RevenueStat, TrafficStat
├── dao/                     # DAO + lớp cơ sở kết nối (Singleton Connection)
│   └── DAO, UserDAO, ClientDAO, FoodDAO, PackageDAO,
│       BookingDAO, AssignedMenuDAO, BillDAO, StatDAO
├── util/                    # Money (VND), DateUtil (dd/MM/yyyy)
└── view/                    # Swing GUI, chia theo vai trò
    ├── LoginFrm
    ├── manager/             # Home + quản lý món/gói/khách/nhân viên + 3 báo cáo
    ├── consultant/          # Home + đặt lịch / sửa lịch / thanh toán
    └── nutritionist/        # Home + thiết lập thực đơn
db/init.sql                  # Schema hợp nhất + dữ liệu mẫu
docker-compose.yml           # MySQL 8
```

## 7. Bản đồ Use case → Module (theo các thành viên trong tài liệu)
| Use case | Actor | Lớp chính |
|---|---|---|
| Quản lý món ăn / gói tư vấn (Đức Anh) | Manager | `FoodManageFrm`, `PackageManageFrm`, `FoodDAO`, `PackageDAO` |
| Quản lý khách hàng / nhân viên (Bách) | Manager | `SearchClientFrm`, `SearchStaffFrm`, `ClientDAO`, `UserDAO` |
| **Đặt lịch / Sửa lịch / Thiết lập thực đơn (Toản)** | Consultant, Nutritionist | `BookSessionFrm`, `SearchBookingFrm`/`EditBookingFrm`, `AssignMenuFrm`, `BookingDAO`, `AssignedMenuDAO` |
| Báo cáo khung giờ / doanh thu tháng (Gia Bảo) | Manager | `TrafficStatFrm`, `RevenueReportFrm`, `StatDAO` |
| Thanh toán / báo cáo gói bán chạy (Phan Anh) | Consultant, Manager | `PaymentListFrm`, `BillDetailFrm`, `PackageReportFrm`, `BillDAO`, `StatDAO` |

## 8. Ghi chú về "pha chưa xong" đã được bổ sung
Trong `design.txt`, thành viên **Toản** có đầy đủ Pha Phân tích và Pha Thiết kế cho 3 use case
**Đặt lịch / Sửa lịch / Thiết lập thực đơn**, nhưng **thiếu Pha Cài đặt** (các thành viên khác đều có code).
Dự án này đã **cài đặt đầy đủ** phần còn thiếu đó:

- `BookingDAO` — `addBooking` (transaction Booking + BookedPackage), `isSlotTaken` (quy tắc nghiệp vụ
  *một chuyên gia tối đa một lịch tại một thời điểm*), `searchBookingByPhone`, `updateBooking`,
  `getPendingBookings`, `updateStatus`.
- `AssignedMenuDAO` — `addAssignedMenu` (transaction AssignedMenu + MenuItem, tự tính tổng calo).
- Giao diện: `BookSessionFrm`, `SearchBookingFrm`, `EditBookingFrm`, `SearchProfileFrm`,
  `AssignMenuFrm`, `SearchFoodFrm`.
- Kiểm thử: `BookingDAOTest` (chống trùng lịch, danh sách chờ).

## 9. Một số quyết định hợp nhất (tài liệu có mâu thuẫn giữa các thành viên)
- **CSDL:** dùng MySQL (`liquid_nutrition`) — đúng cấu hình trong phần của Bách (phần Đức Anh viết SQL Server).
- **Trạng thái booking** thống nhất: `Cho tu van` → `Da thanh toan` / `Da huy`.
- **Nguồn doanh thu báo cáo:** tính từ hóa đơn `tblBill` (doanh thu thực thu) để báo cáo nhất quán.
- **Thực thể User** gộp tài khoản đăng nhập + nhân sự (Staff), phân biệt bằng `role`.
- Dữ liệu trong `db/init.sql` không dùng dấu tiếng Việt để tránh lỗi font ở các bước nạp dòng lệnh.
