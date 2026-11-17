# Script thuyết trình demo — Module Báo cáo & Thống kê

> Ứng dụng **Liquid Nutrition** (Java Swing + MySQL, MVC/BCE)
> Phạm vi: **Báo cáo doanh thu theo tháng** & **Thống kê lượng khách theo khung giờ**
> Tài khoản demo: `manager01` / `123456`

---

## 0. Mở đầu (30 giây)

> "Xin chào thầy/cô và các bạn. Em xin demo module Báo cáo & Thống kê của hệ thống quản lý trung tâm dinh dưỡng Liquid Nutrition.
> Module này phục vụ cho **người quản lý (Manager)** — giúp họ nắm được doanh thu theo từng tháng và biết được khung giờ nào đông khách nhất để bố trí nhân sự.
> Hệ thống được xây dựng bằng Java Swing và MySQL, theo mô hình MVC — tách rõ giao diện, xử lý dữ liệu và mô hình dữ liệu."

---

## 1. Đăng nhập & phân quyền (30 giây)

**Thao tác:** Nhập `manager01` / `123456` → Đăng nhập.

> "Đầu tiên em đăng nhập bằng tài khoản quản lý. Hệ thống có 3 vai trò: Quản lý, Tư vấn viên và Chuyên gia dinh dưỡng.
> Mỗi vai trò vào một màn hình chính khác nhau — và **chỉ tài khoản Quản lý mới có quyền xem báo cáo thống kê**. Đây là điểm phân quyền của hệ thống."

**Thao tác:** Tại màn hình chính, click **"Xem báo cáo thống kê"** → hiện menu 3 nút.

> "Sau khi đăng nhập, em vào mục Xem báo cáo thống kê. Ở đây có 3 loại báo cáo, em sẽ demo 2 báo cáo chính."

---

## 2. Báo cáo doanh thu theo tháng (1.5 phút)

**Thao tác:** Click **"Báo cáo doanh thu theo tháng"**.

> "Báo cáo đầu tiên là doanh thu theo tháng. Quản lý nhập khoảng thời gian muốn xem."

**Thao tác:** Nhập `Từ ngày: 01/01/2026` — `Đến ngày: 31/12/2026` → click **"Thống kê"**.

> "Em chọn cả năm 2026 rồi bấm Thống kê. Hệ thống tổng hợp và hiển thị: mỗi dòng là một tháng, gồm tổng số đơn và tổng doanh thu.
> Ví dụ **Tháng 4/2026 có 4 đơn, tổng 14.500.000 đồng**.
> Điểm quan trọng: doanh thu này lấy từ **hóa đơn đã xuất thực tế** — tức là tiền đã thu, chứ không phải từ đơn đặt lịch. Nên con số là doanh thu thật."

**(Tùy chọn) Demo kiểm tra dữ liệu nhập:**

> "Hệ thống cũng kiểm tra dữ liệu đầu vào. Nếu em nhập ngày bắt đầu lớn hơn ngày kết thúc..."

**Thao tác:** Nhập `Từ ngày: 31/12/2026` — `Đến ngày: 01/01/2026` → Thống kê → hiện cảnh báo.

> "...hệ thống báo lỗi 'Ngày bắt đầu phải trước ngày kết thúc'. Còn nếu nhập sai định dạng ngày thì cũng được báo ngay. Điều này tránh truy vấn sai."

**Thao tác:** Click **"Quay lại"**.

---

## 3. Thống kê lượng khách theo khung giờ (1.5 phút)

**Thao tác:** Click **"Thống kê lượng khách theo khung giờ"**.

> "Báo cáo thứ hai giúp quản lý biết khung giờ nào đông khách và mang lại nhiều doanh thu nhất."

**Thao tác:** Nhập `Từ ngày: 01/01/2026` — `Đến ngày: 31/12/2026` → click **"Thống kê"**.

> "Em vẫn chọn năm 2026 rồi bấm Thống kê. Hệ thống nhóm các lượt đặt lịch theo từng khung giờ trong ngày — ví dụ 09:00–10:00, 14:00–15:00.
> Với mỗi khung giờ, ta thấy: số lượng khách, doanh thu trung bình mỗi khách, và tổng doanh thu.
> Bảng được **sắp xếp giảm dần theo tổng doanh thu**, nên khung giờ 'vàng' luôn nằm trên cùng.
> Lưu ý: thống kê này **đã loại bỏ các đơn đã hủy**, nên phản ánh đúng lượng khách thực tế."

> "Ý nghĩa thực tế: quản lý nhìn vào đây sẽ biết nên tăng cường nhân viên tư vấn vào khung giờ cao điểm nào."

**Thao tác:** Click **"Quay lại"**.

---

## 4. Chốt lại — điểm kỹ thuật (45 giây)

> "Tóm lại, cả hai báo cáo dùng chung một quy trình xử lý:
> 1. **Kiểm tra dữ liệu nhập** — định dạng ngày và logic ngày bắt đầu/kết thúc.
> 2. **Truy vấn tổng hợp** — dùng câu lệnh SQL GROUP BY để gom nhóm và tính tổng ngay trên cơ sở dữ liệu, hiệu quả hơn xử lý ở phía ứng dụng.
> 3. **Hiển thị** — đổ kết quả ra bảng, định dạng tiền theo chuẩn VND.
>
> Về mặt thiết kế, code được tách theo mô hình MVC: lớp **View** lo giao diện, lớp **DAO** lo truy vấn, lớp **Model** chứa dữ liệu kết quả. Nhờ vậy dễ bảo trì và mở rộng.
> Em xin kết thúc phần demo. Em cảm ơn thầy/cô và các bạn đã lắng nghe."

---

## Phụ lục — Bảng tra nhanh khi demo

| Hạng mục | Doanh thu tháng | Khách theo khung giờ |
|---|---|---|
| Màn hình | `RevenueReportFrm` | `TrafficStatFrm` |
| Bảng dữ liệu nguồn | `tblBill` (hóa đơn) | `tblBooking` (đặt lịch) |
| Mốc thời gian lọc | `exportDate` | `bookDate` |
| Gom nhóm theo | Năm + Tháng | Giờ (`HOUR(bookTime)`) |
| Sắp xếp | Theo năm, tháng tăng dần | Tổng doanh thu giảm dần |
| Đặc biệt | Doanh thu đã thu thật | Loại bỏ đơn "Đã hủy" |
| Kết quả mẫu (2026) | Tháng 4: 4 đơn / 14.500.000đ | 09:00–10:00 là khung cao nhất |

> **Mẹo:** Trước khi demo, chạy `db/init.sql` để chắc chắn có dữ liệu mẫu tháng 4/2026.
> Khoảng ngày demo nên để rộng (`01/01/2026` → `31/12/2026`) để chắc chắn ra số liệu.
