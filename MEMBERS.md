# Phân chia code theo nhiệm vụ thành viên

Mã nguồn được tổ chức thành **5 module theo nhiệm vụ từng thành viên** + 1 package `common` cho các thành phần dùng chung. Vẫn là **một project thống nhất, build & chạy được** (`make run`).

Mỗi module có cấu trúc con `model / dao / view` tương ứng với kiến trúc MVC.

```
com.liquidnutrition
├── App.java                 ← điểm khởi chạy
├── common      (DÙNG CHUNG)
├── food        ← Lưu Đức Anh
├── customer    ← Nguyễn Gia Bách
├── booking     ← Toản
├── report      ← Trương Gia Bảo
└── payment     ← Phan Anh
```

---

## 0. `common` — Thành phần dùng chung (nhiều thành viên cùng dùng)

| File | Vai trò |
|---|---|
| `dao/DAO.java` | Lớp cơ sở kết nối CSDL (Singleton) |
| `model/User.java` | Thực thể tài khoản/nhân sự (dùng ở mọi module) |
| `model/Client.java` | Thực thể khách hàng (dùng ở booking, payment) |
| `util/Money.java`, `util/DateUtil.java` | Tiện ích định dạng tiền/ngày |
| `view/LoginFrm.java` | Màn hình đăng nhập |
| `view/ManagerHomeFrm.java` | Trang chủ Quản lý (hub điều hướng 5 nút) |
| `view/ConsultantHomeFrm.java` | Trang chủ Tư vấn (hub) |
| `view/NutritionistHomeFrm.java` | Trang chủ Chuyên gia (hub) |
| `view/ManagerReportFrm.java` | Menu chọn loại báo cáo (hub) |

> Các màn hình "home/menu" là điểm điều hướng chung tới nhiều module nên đặt ở `common`.

---

## 1. `food` — **Lưu Đức Anh** — Quản lý món ăn & gói tư vấn

| Lớp | Loại |
|---|---|
| `model/Food.java`, `model/Package.java` | Entity |
| `dao/FoodDAO.java`, `dao/PackageDAO.java` | DAO |
| `view/FoodManageFrm.java`, `view/FoodInfoFrm.java` | View (quản lý món ăn) |
| `view/PackageManageFrm.java`, `view/PackageInfoFrm.java` | View (quản lý gói) |

## 2. `customer` — **Nguyễn Gia Bách** — Quản lý khách hàng & nhân viên

| Lớp | Loại |
|---|---|
| `dao/ClientDAO.java`, `dao/UserDAO.java` | DAO (entity `User`/`Client` ở `common`) |
| `view/SearchClientFrm.java`, `view/ClientInfoFrm.java` | View (khách hàng) |
| `view/SearchStaffFrm.java`, `view/StaffInfoFrm.java` | View (nhân viên) |

## 3. `booking` — **Toản** — Đặt lịch, Sửa lịch, Thiết lập thực đơn

| Lớp | Loại |
|---|---|
| `model/Booking.java`, `model/BookedPackage.java` | Entity (đặt lịch) |
| `model/AssignedMenu.java`, `model/MenuItem.java` | Entity (thực đơn) |
| `dao/BookingDAO.java` | DAO đặt lịch + chống trùng lịch + sửa lịch |
| `dao/AssignedMenuDAO.java` | DAO lưu thực đơn |
| `view/BookSessionFrm.java` | Đặt lịch tư vấn |
| `view/SearchBookingFrm.java`, `view/EditBookingFrm.java` | Sửa thông tin đặt lịch |
| `view/SearchProfileFrm.java`, `view/AssignMenuFrm.java`, `view/SearchFoodFrm.java` | Thiết lập thực đơn |

## 4. `report` — **Trương Gia Bảo** — Báo cáo khung giờ & doanh thu tháng

| Lớp | Loại |
|---|---|
| `model/RevenueStat.java`, `model/TrafficStat.java` | DTO báo cáo |
| `dao/StatDAO.java` | `getMonthlyRevenue()`, `getCustomerTrafficByTime()` |
| `view/RevenueReportFrm.java` | Báo cáo doanh thu theo tháng |
| `view/TrafficStatFrm.java` | Thống kê lượng khách theo khung giờ |

## 5. `payment` — **Phan Anh** — Thanh toán & báo cáo gói bán chạy

| Lớp | Loại |
|---|---|
| `model/Bill.java` | Entity hóa đơn |
| `model/PackageStat.java` | DTO báo cáo gói bán chạy |
| `dao/BillDAO.java` | DAO lập hóa đơn |
| `dao/PackageStatDAO.java` | `getBestSellingPackages()` |
| `view/PaymentListFrm.java`, `view/BillDetailFrm.java` | Thanh toán |
| `view/PackageReportFrm.java` | Báo cáo gói tư vấn bán chạy |

---

## Phụ thuộc giữa các module

```
common  ← food, customer, booking, report, payment   (mọi module dùng DAO, User, Client, util)
food    ← booking (Food, Package), payment (Package)
booking ← report (Booking), payment (Booking)
```

Quan hệ một chiều, không có vòng lặp ở tầng nghiệp vụ (chỉ các màn hình hub ở `common` tham chiếu ngược tới view các module để điều hướng — hợp lệ trong cùng một project).

> Kiểm thử đơn vị nằm ở `src/test/java/com/liquidnutrition/dao/` (FoodDAOTest, PackageDAOTest, BookingDAOTest).
