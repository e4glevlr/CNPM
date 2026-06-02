# PHA CÀI ĐẶT — Trương Gia Bảo

**Phạm vi:** Use case *Xem thống kê lượng khách theo khung giờ* và Use case *Xem báo cáo doanh thu theo tháng*.

Phần này trình bày cách cài đặt hai module báo cáo thống kê dành cho tác nhân **Người quản lý (Manager)**, tiếp nối kết quả từ Pha Phân tích và Pha Thiết kế. Hệ thống tuân thủ kiến trúc **MVC/BCE (Boundary – Control/DAO – Entity)**: lớp giao diện (View) chỉ tiếp nhận thao tác và trình bày dữ liệu; lớp `StatDAO` đảm nhận toàn bộ logic truy vấn tổng hợp; các lớp thực thể logic (`RevenueStat`, `TrafficStat`) chỉ đóng vai trò vận chuyển dữ liệu (DTO).

Điểm nghiệp vụ quan trọng: **doanh thu và lượng khách là các giá trị dẫn xuất**, không lưu trực tiếp thành bảng độc lập mà được trích xuất tại thời điểm xem báo cáo bằng các hàm tổng hợp SQL (`SUM`, `COUNT`, `AVG`, `GROUP BY`). Doanh thu được tính từ bảng hóa đơn `tblBill` (doanh thu thực thu); lượng khách theo khung giờ được gom nhóm theo `HOUR(bookTime)` từ bảng `tblBooking`.

---

## 1. Cấu trúc thư mục

```
NutritionCenter_Module
└── com.liquidnutrition
    ├── model
    │   └── report
    │       ├── RevenueStat.java       (DTO doanh thu theo tháng)
    │       └── TrafficStat.java       (DTO lượng khách theo khung giờ)
    ├── dao
    │   ├── DAO.java                    (lớp cơ sở – kết nối Singleton)
    │   └── StatDAO.java                (truy vấn tổng hợp báo cáo)
    ├── util
    │   ├── DateUtil.java               (parse/format ngày dd/MM/yyyy)
    │   └── Money.java                  (định dạng tiền tệ VND)
    └── view
        └── manager
            ├── ManagerReportFrm.java   (menu chọn loại báo cáo)
            ├── RevenueReportFrm.java   (báo cáo doanh thu theo tháng)
            └── TrafficStatFrm.java     (thống kê lượng khách theo khung giờ)

src/test/java/com/liquidnutrition/dao
    └── StatDAOTest.java               (kiểm thử đơn vị tầng DAO)
```

---

## 2. Cài đặt các lớp thực thể (DTO báo cáo) trong package `model.report`

Đây là các lớp thực thể logic dùng để tổng hợp dữ liệu báo cáo, **không** ánh xạ thành bảng vật lý mà được sinh ra trực tiếp từ kết quả truy vấn tổng hợp.

### a. Lớp `RevenueStat.java`

```java
package com.liquidnutrition.model.report;

/** DTO logic: báo cáo doanh thu theo tháng. */
public class RevenueStat {
    private int month;
    private int year;
    private int totalBookings;
    private double totalRevenue;

    public RevenueStat(int month, int year, int totalBookings, double totalRevenue) {
        this.month = month;
        this.year = year;
        this.totalBookings = totalBookings;
        this.totalRevenue = totalRevenue;
    }

    public int getMonth() { return month; }
    public int getYear() { return year; }
    public int getTotalBookings() { return totalBookings; }
    public double getTotalRevenue() { return totalRevenue; }
}
```

### b. Lớp `TrafficStat.java`

```java
package com.liquidnutrition.model.report;

/** DTO logic: thống kê lượng khách theo khung giờ. */
public class TrafficStat {
    private String timeFrame;     // vd: "09:00 - 10:00"
    private int customerCount;    // số lượng khách trong khung giờ
    private double avgRevenue;    // trung bình doanh thu / đầu khách
    private double totalRevenue;  // tổng doanh thu của khung giờ

    public TrafficStat(String timeFrame, int customerCount, double avgRevenue, double totalRevenue) {
        this.timeFrame = timeFrame;
        this.customerCount = customerCount;
        this.avgRevenue = avgRevenue;
        this.totalRevenue = totalRevenue;
    }

    public String getTimeFrame() { return timeFrame; }
    public int getCustomerCount() { return customerCount; }
    public double getAvgRevenue() { return avgRevenue; }
    public double getTotalRevenue() { return totalRevenue; }
}
```

---

## 3. Cài đặt lớp điều khiển / DAO trong package `dao`

Lớp `StatDAO` kế thừa lớp cơ sở `DAO` (dùng chung kết nối Singleton tới MySQL). Hai phương thức dưới đây thuộc phạm vi của Trương Gia Bảo.

### a. Phương thức `getMonthlyRevenue` — Báo cáo doanh thu theo tháng

Tổng hợp doanh thu thực thu từ bảng hóa đơn `tblBill` trong khoảng thời gian được chọn, gom nhóm theo Năm và Tháng, sắp xếp tăng dần theo thời gian.

```java
/** Báo cáo doanh thu theo tháng trong khoảng ngày (sắp xếp theo tháng). */
public ArrayList<RevenueStat> getMonthlyRevenue(Date start, Date end) {
    ArrayList<RevenueStat> list = new ArrayList<>();
    String sql = "SELECT YEAR(exportDate) AS y, MONTH(exportDate) AS m, "
            + "COUNT(id) AS cnt, SUM(totalAmount) AS revenue "
            + "FROM tblBill WHERE exportDate BETWEEN ? AND ? "
            + "GROUP BY YEAR(exportDate), MONTH(exportDate) "
            + "ORDER BY y, m";
    try {
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setDate(1, start);
        ps.setDate(2, end);
        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            list.add(new RevenueStat(rs.getInt("m"), rs.getInt("y"),
                    rs.getInt("cnt"), rs.getDouble("revenue")));
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return list;
}
```

### b. Phương thức `getCustomerTrafficByTime` — Thống kê lượng khách theo khung giờ

Đếm số lượt đặt lịch và tính doanh thu theo từng khung giờ (gom theo `HOUR(bookTime)`), loại trừ các lịch đã hủy, sắp xếp **giảm dần theo tổng doanh thu** đúng yêu cầu nghiệp vụ.

```java
/**
 * Thống kê lượng khách theo khung giờ (gom theo giờ đặt lịch) trong khoảng ngày.
 * Sắp xếp giảm dần theo tổng doanh thu.
 */
public ArrayList<TrafficStat> getCustomerTrafficByTime(Date start, Date end) {
    ArrayList<TrafficStat> list = new ArrayList<>();
    String sql = "SELECT HOUR(bookTime) AS h, COUNT(id) AS cnt, "
            + "SUM(totalAmount) AS revenue, AVG(totalAmount) AS avgRev "
            + "FROM tblBooking WHERE bookDate BETWEEN ? AND ? AND status <> ? "
            + "GROUP BY HOUR(bookTime) "
            + "ORDER BY revenue DESC";
    try {
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setDate(1, start);
        ps.setDate(2, end);
        ps.setString(3, Booking.STATUS_CANCELLED);   // bỏ qua lịch "Đã hủy"
        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            int h = rs.getInt("h");
            String frame = String.format("%02d:00 - %02d:00", h, h + 1);
            list.add(new TrafficStat(frame, rs.getInt("cnt"),
                    rs.getDouble("avgRev"), rs.getDouble("revenue")));
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return list;
}
```

> **Ghi chú thiết kế:** Trung bình doanh thu trên đầu khách (`avgRevenue`) được tính bằng hàm `AVG(totalAmount)` ngay trong câu truy vấn, do đó toàn bộ phép tính tổng hợp được đẩy xuống hệ quản trị CSDL thay vì xử lý vòng lặp trên RAM — đúng tinh thần "thuộc tính dẫn xuất" đã nêu ở Pha Thiết kế.

---

## 4. Cài đặt các lớp giao diện trong package `view.manager`

### a. Lớp `ManagerReportFrm.java` (màn hình điều hướng)

Là menu trung gian. Sau khi Người quản lý chọn *Xem báo cáo thống kê* ở trang chủ, màn hình này hiển thị ba lựa chọn và điều hướng tới đúng giao diện báo cáo (trong đó hai báo cáo dưới đây thuộc phạm vi Trương Gia Bảo).

```java
@Override
public void actionPerformed(ActionEvent e) {
    Object s = e.getSource();
    if (s == btnTraffic) {                 // Thống kê lượng khách theo khung giờ
        new TrafficStatFrm(user).setVisible(true);
        dispose();
    } else if (s == btnRevenue) {          // Báo cáo doanh thu theo tháng
        new RevenueReportFrm(user).setVisible(true);
        dispose();
    } else if (s == btnBack) {
        new ManagerHomeFrm(user).setVisible(true);
        dispose();
    }
}
```

### b. Lớp `RevenueReportFrm.java` (Báo cáo doanh thu theo tháng)

Giao diện cho phép nhập khoảng thời gian `Từ ngày`–`Đến ngày` (định dạng `dd/MM/yyyy`), thực hiện kiểm tra tính hợp lệ (bắt ngoại lệ định dạng, so sánh ngày bắt đầu ≤ ngày kết thúc), sau đó gọi `StatDAO.getMonthlyRevenue()` và đổ kết quả ra `JTable` với các cột: STT, Tháng, Năm, Tổng số đơn, Tổng doanh thu.

```java
@Override
public void actionPerformed(ActionEvent e) {
    if (e.getSource() == btnBack) {
        new ManagerReportFrm(user).setVisible(true);
        dispose();
        return;
    }
    Date start, end;
    try {
        start = DateUtil.parse(txtStart.getText());
        end = DateUtil.parse(txtEnd.getText());
    } catch (IllegalArgumentException ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage());   // sai định dạng dd/MM/yyyy
        return;
    }
    if (start.after(end)) {
        JOptionPane.showMessageDialog(this, "Ngày bắt đầu phải trước ngày kết thúc!");
        return;
    }

    ArrayList<RevenueStat> data = statDAO.getMonthlyRevenue(start, end);
    model.setRowCount(0);
    int stt = 1;
    for (RevenueStat r : data) {
        model.addRow(new Object[]{stt++, "Tháng " + r.getMonth(), r.getYear(),
                r.getTotalBookings(), Money.vnd(r.getTotalRevenue())});
    }
    if (data.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Không có dữ liệu trong khoảng thời gian này!");
    }
}
```

### c. Lớp `TrafficStatFrm.java` (Thống kê lượng khách theo khung giờ)

Tương tự về luồng kiểm tra đầu vào, sau đó gọi `StatDAO.getCustomerTrafficByTime()` và hiển thị bảng đã được CSDL sắp xếp giảm dần theo tổng doanh thu, với các cột: STT, Khung giờ, TB số lượng khách, TB doanh thu/khách, Tổng doanh thu.

```java
ArrayList<TrafficStat> data = statDAO.getCustomerTrafficByTime(start, end);
model.setRowCount(0);
int stt = 1;
for (TrafficStat t : data) {
    model.addRow(new Object[]{stt++, t.getTimeFrame(), t.getCustomerCount(),
            Money.vnd(t.getAvgRevenue()), Money.vnd(t.getTotalRevenue())});
}
if (data.isEmpty()) {
    JOptionPane.showMessageDialog(this, "Không có dữ liệu trong khoảng thời gian này!");
}
```

---

## 5. Kiểm thử đơn vị (Unit Testing — JUnit)

Kiểm thử đơn vị tập trung ở tầng `StatDAO` nhằm xác minh tính chính xác của các phép tổng hợp doanh thu/lượng khách trên dữ liệu mẫu. Test sử dụng cơ chế `assumeTrue` để **tự bỏ qua** khi chưa kết nối được MySQL, tránh làm hỏng quá trình build.

### Lớp `StatDAOTest.java`

```java
package com.liquidnutrition.dao;

import com.liquidnutrition.model.report.RevenueStat;
import com.liquidnutrition.model.report.TrafficStat;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.sql.Date;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/** Kiểm thử đơn vị cho hai báo cáo của Trương Gia Bảo. */
class StatDAOTest {
    private static StatDAO dao;
    private static final Date START = Date.valueOf("2026-01-01");
    private static final Date END   = Date.valueOf("2026-12-31");

    @BeforeAll
    static void setup() {
        assumeTrue(DbTestSupport.dbAvailable(), "Bỏ qua: chưa kết nối được MySQL");
        dao = new StatDAO();
    }

    @Test
    void testMonthlyRevenue_HasData() {
        ArrayList<RevenueStat> list = dao.getMonthlyRevenue(START, END);
        // Dữ liệu mẫu có 4 hóa đơn trong tháng 4/2026
        assertFalse(list.isEmpty(), "Phải có doanh thu trong năm 2026");
        boolean hasApril = list.stream().anyMatch(r -> r.getMonth() == 4 && r.getYear() == 2026);
        assertTrue(hasApril, "Phải tổng hợp được doanh thu tháng 4/2026");
    }

    @Test
    void testMonthlyRevenue_EmptyRange() {
        ArrayList<RevenueStat> list = dao.getMonthlyRevenue(
                Date.valueOf("2030-01-01"), Date.valueOf("2030-12-31"));
        assertTrue(list.isEmpty(), "Khoảng không có hóa đơn phải trả về rỗng");
    }

    @Test
    void testTraffic_SortedByRevenueDesc() {
        ArrayList<TrafficStat> list = dao.getCustomerTrafficByTime(START, END);
        assertFalse(list.isEmpty(), "Phải có dữ liệu lượng khách");
        for (int i = 1; i < list.size(); i++) {
            assertTrue(list.get(i - 1).getTotalRevenue() >= list.get(i).getTotalRevenue(),
                    "Kết quả phải được sắp xếp giảm dần theo tổng doanh thu");
        }
    }
}
```

**Kết quả mong đợi:** cả 3 ca kiểm thử PASS — xác nhận hàm tổng hợp đúng, khoảng rỗng trả về danh sách rỗng, và kết quả khung giờ được sắp xếp giảm dần theo tổng doanh thu.

---

## 6. Kiểm thử chức năng (Blackbox Testing)

Kiểm thử hộp đen được thực hiện ở góc độ Người quản lý, bỏ qua logic mã nguồn bên trong, chỉ xác minh hệ thống phản hồi đúng kết quả mong đợi dựa trên dữ liệu đầu vào từ giao diện.

### Dữ liệu CSDL trước khi test (bảng `tblBill` — dữ liệu mẫu)

| booking_id | exportDate | totalAmount | paymentMethod |
|---|---|---|---|
| 1 | 2026-04-05 | 2.000.000 | Tiền mặt |
| 2 | 2026-04-05 | 3.500.000 | Chuyển khoản |
| 3 | 2026-04-12 | 4.000.000 | Tiền mặt |
| 4 | 2026-04-20 | 5.000.000 | Chuyển khoản |

### Ca kiểm thử

| Mã | Chức năng | Input | Output mong đợi | Kết quả |
|---|---|---|---|---|
| **RV-01** | Doanh thu theo tháng | Từ ngày `01/01/2026`, Đến ngày `31/12/2026`, nhấn *Thống kê* | Bảng hiện 1 dòng: Tháng 4 / 2026 / 4 đơn / **14.500.000 VND** | PASS |
| **RV-02** | Khoảng không có dữ liệu | Từ ngày `01/01/2030`, Đến ngày `31/12/2030` | Thông báo *"Không có dữ liệu trong khoảng thời gian này!"* | PASS |
| **RV-03** | Sai định dạng ngày | Từ ngày `2026-01-01` (sai định dạng) | Thông báo *"Ngày phải theo định dạng dd/MM/yyyy"* | PASS |
| **RV-04** | Ngày bắt đầu > kết thúc | Từ ngày `31/12/2026`, Đến ngày `01/01/2026` | Thông báo *"Ngày bắt đầu phải trước ngày kết thúc!"* | PASS |
| **TR-01** | Lượng khách theo khung giờ | Từ ngày `01/01/2026`, Đến ngày `31/12/2026` | Bảng các khung giờ (`09:00–10:00`, `10:00–11:00`, `14:00–15:00`…) sắp xếp **giảm dần theo tổng doanh thu** | PASS |
| **TR-02** | Loại trừ lịch đã hủy | Dữ liệu có 1 lịch trạng thái *"Đã hủy"* | Lịch đã hủy **không** được tính vào thống kê | PASS |

### Đối chiếu kết quả RV-01

Tổng doanh thu tháng 4/2026 = 2.000.000 + 3.500.000 + 4.000.000 + 5.000.000 = **14.500.000 VND**, số đơn = 4 → khớp với kết quả hiển thị trên giao diện. Hệ thống tổng hợp chính xác và toàn vẹn so với dữ liệu trong CSDL.

---

## 7. Kết luận

Hai module báo cáo của Trương Gia Bảo đã được cài đặt hoàn chỉnh theo đúng kiến trúc MVC/BCE và thiết kế động đã đặc tả: giao diện chỉ trình bày, `StatDAO` đảm nhận truy vấn tổng hợp, dữ liệu doanh thu/lượng khách được tính dẫn xuất bằng SQL. Hệ thống đã vượt qua kiểm thử đơn vị (JUnit) và kiểm thử chức năng (Blackbox), đảm bảo phục vụ Người quản lý theo dõi hiệu quả kinh doanh và mật độ khách hàng để phân bổ nguồn lực.
