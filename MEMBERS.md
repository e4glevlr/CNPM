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

## 0. `common` — Hạ tầng dùng chung (không thuộc riêng ai)

```
common
├── dao/
│   └── DAO.java                  ← lớp nền kết nối CSDL (Singleton)
├── util/
│   ├── Money.java                ← định dạng tiền
│   └── DateUtil.java             ← định dạng ngày/giờ
└── view/
    ├── LoginFrm.java             ← màn hình đăng nhập
    ├── ManagerHomeFrm.java       ← trang chủ Quản lý (hub 5 nút)
    ├── ConsultantHomeFrm.java    ← trang chủ Tư vấn (hub)
    ├── NutritionistHomeFrm.java  ← trang chủ Chuyên gia (hub)
    └── ManagerReportFrm.java     ← menu chọn loại báo cáo (hub)
```

---

## 1. `food` — **Lưu Đức Anh** — Quản lý món ăn & gói tư vấn

```
food
├── model/
│   ├── Food.java                 ← entity món ăn
│   └── Package.java              ← entity gói tư vấn
├── dao/
│   ├── FoodDAO.java              ← CRUD món ăn
│   └── PackageDAO.java           ← CRUD gói tư vấn
└── view/
    ├── FoodManageFrm.java        ← quản lý món ăn
    ├── FoodInfoFrm.java          ← chi tiết/sửa món ăn
    ├── PackageManageFrm.java     ← quản lý gói
    └── PackageInfoFrm.java       ← chi tiết/sửa gói
```

## 2. `customer` — **Nguyễn Gia Bách** — Quản lý khách hàng & nhân viên

```
customer
├── model/
│   ├── User.java                 ← entity tài khoản/nhân sự  (các module khác dùng chung)
│   └── Client.java               ← entity khách hàng         (booking cũng dùng)
├── dao/
│   ├── UserDAO.java              ← CRUD nhân viên/tài khoản
│   └── ClientDAO.java            ← CRUD khách hàng
└── view/
    ├── SearchClientFrm.java      ← tìm khách hàng
    ├── ClientInfoFrm.java        ← chi tiết/sửa khách hàng
    ├── SearchStaffFrm.java       ← tìm nhân viên
    └── StaffInfoFrm.java         ← chi tiết/sửa nhân viên
```

## 3. `booking` — **Toản** — Đặt lịch, Sửa lịch, Thiết lập thực đơn

```
booking
├── model/
│   ├── Booking.java              ← entity đặt lịch
│   ├── BookedPackage.java        ← entity gói đã đặt
│   ├── AssignedMenu.java         ← entity thực đơn được giao
│   └── MenuItem.java             ← entity dòng món trong thực đơn
├── dao/
│   ├── BookingDAO.java           ← đặt lịch + chống trùng lịch + sửa lịch
│   └── AssignedMenuDAO.java      ← lưu thực đơn
└── view/
    ├── BookSessionFrm.java       ← đặt lịch tư vấn
    ├── SearchBookingFrm.java     ← tìm lịch để sửa
    ├── EditBookingFrm.java       ← sửa thông tin đặt lịch
    ├── SearchProfileFrm.java     ← chọn hồ sơ để thiết lập thực đơn
    ├── AssignMenuFrm.java        ← thiết lập thực đơn
    └── SearchFoodFrm.java        ← chọn món cho thực đơn
```

## 4. `report` — **Trương Gia Bảo** — Báo cáo khung giờ & doanh thu tháng

```
report
├── model/
│   ├── RevenueStat.java          ← DTO doanh thu
│   └── TrafficStat.java          ← DTO lượng khách
├── dao/
│   └── StatDAO.java              ← getMonthlyRevenue() + getCustomerTrafficByTime()
└── view/
    ├── RevenueReportFrm.java     ← báo cáo doanh thu theo tháng
    └── TrafficStatFrm.java       ← thống kê lượng khách theo khung giờ
```

## 5. `payment` — **Phan Anh** — Thanh toán & báo cáo gói bán chạy

```
payment
├── model/
│   ├── Bill.java                 ← entity hóa đơn
│   └── PackageStat.java          ← DTO gói bán chạy
├── dao/
│   ├── BillDAO.java              ← lập hóa đơn
│   └── PackageStatDAO.java       ← getBestSellingPackages()
└── view/
    ├── PaymentListFrm.java       ← danh sách thanh toán
    ├── BillDetailFrm.java        ← chi tiết hóa đơn
    └── PackageReportFrm.java     ← báo cáo gói tư vấn bán chạy
```

---

## Phụ thuộc giữa các module

```
common   ← food, customer, booking, report, payment   (mọi module dùng DAO nền + util)
customer ← food, booking, report, payment              (mọi module dùng entity User; booking dùng thêm Client)
food     ← booking (Food, Package), payment (Package)
booking  ← report (Booking), payment (Booking)
```

Quan hệ một chiều, không có vòng lặp ở tầng nghiệp vụ (chỉ các màn hình hub ở `common` tham chiếu ngược tới view các module để điều hướng — hợp lệ trong cùng một project).

> Kiểm thử đơn vị nằm ở `src/test/java/com/liquidnutrition/dao/` (FoodDAOTest, PackageDAOTest, BookingDAOTest).
