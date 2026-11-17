# -*- coding: utf-8 -*-
"""Sinh tài liệu Pha Thiết kế - Trương Gia Bảo (khớp codebase thực tế)."""
from docx import Document
from docx.shared import Pt, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.oxml.ns import qn
from docx.oxml import OxmlElement

doc = Document()

normal = doc.styles['Normal']
normal.font.name = 'Times New Roman'
normal.font.size = Pt(12)
normal._element.rPr.rFonts.set(qn('w:eastAsia'), 'Times New Roman')

HDR_BG = 'DCE9F7'


def set_cell_bg(cell, hex_color):
    tcPr = cell._tc.get_or_add_tcPr()
    shd = OxmlElement('w:shd')
    shd.set(qn('w:val'), 'clear')
    shd.set(qn('w:fill'), hex_color)
    tcPr.append(shd)


def h1(text):
    p = doc.add_heading(text, level=1)
    for r in p.runs:
        r.font.color.rgb = RGBColor(0x1F, 0x3A, 0x5F)
    return p


def h2(text):
    p = doc.add_heading(text, level=2)
    for r in p.runs:
        r.font.color.rgb = RGBColor(0x2E, 0x5A, 0x88)
    return p


def h3(text):
    p = doc.add_heading(text, level=3)
    for r in p.runs:
        r.font.color.rgb = RGBColor(0x2E, 0x5A, 0x88)
    return p


def para(text, bold=False, italic=False):
    p = doc.add_paragraph()
    # hỗ trợ **đậm** inline đơn giản
    parts = text.split('**')
    for i, seg in enumerate(parts):
        if not seg:
            continue
        r = p.add_run(seg)
        r.bold = bold or (i % 2 == 1)
        r.italic = italic
    return p


def bullet(text, italic=False):
    p = doc.add_paragraph(style='List Bullet')
    parts = text.split('**')
    for i, seg in enumerate(parts):
        if not seg:
            continue
        r = p.add_run(seg)
        r.bold = (i % 2 == 1)
        r.italic = italic
    return p


def numbered(text):
    p = doc.add_paragraph(style='List Number')
    parts = text.split('**')
    for i, seg in enumerate(parts):
        if not seg:
            continue
        r = p.add_run(seg)
        r.bold = (i % 2 == 1)
    return p


def note(text):
    p = doc.add_paragraph()
    r = p.add_run('Ghi chú thiết kế: ')
    r.bold = True
    r.italic = True
    r2 = p.add_run(text)
    r2.italic = True
    return p


def table(headers, rows):
    tbl = doc.add_table(rows=1, cols=len(headers))
    tbl.style = 'Table Grid'
    hdr = tbl.rows[0].cells
    for i, htext in enumerate(headers):
        set_cell_bg(hdr[i], HDR_BG)
        hdr[i].paragraphs[0].text = ''
        run = hdr[i].paragraphs[0].add_run(htext)
        run.bold = True
    for row in rows:
        cells = tbl.add_row().cells
        for i, val in enumerate(row):
            cells[i].text = val
    doc.add_paragraph()
    return tbl


# ===================== NỘI DUNG =====================
title = doc.add_heading('PHA THIẾT KẾ', level=0)
title.alignment = WD_ALIGN_PARAGRAPH.CENTER
sub = doc.add_paragraph()
sub.alignment = WD_ALIGN_PARAGRAPH.CENTER
r = sub.add_run('HỆ THỐNG QUẢN LÝ TƯ VẤN DINH DƯỠNG LIQUID NUTRITION')
r.bold = True
r.font.size = Pt(14)

para('Phạm vi phụ trách: Use case Xem báo cáo doanh thu theo tháng và Use case '
     'Xem thống kê lượng khách theo khung giờ.', bold=False)
p = doc.add_paragraph()
p.add_run('Thành viên: ').bold = True
p.add_run('Trương Gia Bảo')

# ---------- I ----------
h1('I. THIẾT KẾ LỚP THỰC THỂ')

h3('1.1. Lớp User (Nhân viên)')
para('Lưu trữ thông tin nhân sự nội bộ thực hiện thao tác trên hệ thống. Trong phạm vi hai '
     'use case này, tác nhân là Người quản lý (Manager) đăng nhập để xem báo cáo.')
para('Thuộc tính: id (int), username (String), password (String), fullName (String), '
     'role (String), phoneNumber (String).')

h3('1.2. Lớp Client (Khách hàng)')
para('Lưu trữ thông tin khách hàng. Là tác nhân phát sinh lượt đặt lịch — nguồn dữ liệu để '
     'thống kê lượng khách.')
para('Thuộc tính: id (int), fullName (String), phoneNumber (String), email (String), '
     'address (String), weight (float), height (float).')

h3('1.3. Lớp Booking (Đặt lịch tư vấn)')
para('Lưu trữ thông tin khách hàng đăng ký gói dịch vụ. Là nguồn dữ liệu cho thống kê lượng '
     'khách theo khung giờ (gom nhóm theo giờ đặt lịch bookTime, loại trừ lịch đã hủy).')
para('Thuộc tính: id (int), bookDate (Date), bookTime (Time), healthGoal (String), '
     'status (String), totalAmount (double), client (Client), user (User).')
para('Hằng trạng thái: STATUS_PENDING = "Chờ tư vấn", STATUS_PAID = "Đã thanh toán", '
     'STATUS_CANCELLED = "Đã hủy".')

h3('1.4. Lớp Bill (Hóa đơn)')
para('Lưu trữ thông tin giao dịch tài chính sau khi khách thanh toán thành công cho một đơn '
     'đặt lịch. Là nguồn dữ liệu cho báo cáo doanh thu theo tháng (gom nhóm theo YEAR/MONTH '
     'của exportDate).')
para('Thuộc tính: id (int), exportDate (Date), totalAmount (double), paymentMethod (String), '
     'booking (Booking), user (User).')

h3('1.5. Lớp RevenueStat (Thống kê doanh thu theo tháng)')
para('Lớp thực thể logic dùng để tổng hợp dữ liệu báo cáo, không lưu trực tiếp thành bảng độc '
     'lập mà được trích xuất từ dữ liệu hóa đơn bằng các hàm tổng hợp SQL (SUM, COUNT, GROUP BY).')
para('Thuộc tính: month (int), year (int), totalBookings (int), totalRevenue (double).')

h3('1.6. Lớp TrafficStat (Thống kê lượng khách theo khung giờ)')
para('Lớp thực thể logic dùng để tổng hợp dữ liệu báo cáo, không lưu trực tiếp thành bảng độc '
     'lập mà được trích xuất từ dữ liệu đặt lịch bằng các hàm tổng hợp SQL (COUNT, SUM, AVG, '
     'GROUP BY HOUR).')
para('Thuộc tính: timeFrame (String), customerCount (int), avgRevenue (double), '
     'totalRevenue (double).')

note('Doanh thu và lượng khách là các giá trị dẫn xuất — được tính tại thời điểm xem báo cáo, '
     'không lưu thành bảng vật lý. Hai lớp RevenueStat, TrafficStat chỉ đóng vai trò DTO vận '
     'chuyển kết quả truy vấn tổng hợp từ tầng DAO lên tầng giao diện.')

# ---------- II ----------
h1('II. THIẾT KẾ CƠ SỞ DỮ LIỆU')
para('Hai use case của Trương Gia Bảo không sinh thêm bảng mới mà truy vấn tổng hợp (read-only) '
     'trên các bảng nghiệp vụ sẵn có. Hai bảng nguồn trực tiếp là tblBill (doanh thu) và '
     'tblBooking (lượng khách).')

para('Bảng tblBill: Lưu thông tin hóa đơn giao dịch tài chính (nguồn của báo cáo doanh thu)',
     bold=True)
table(['Cột', 'Kiểu dữ liệu', 'Ghi chú'], [
    ['id', 'int', 'Khóa chính, tự động tăng'],
    ['booking_id', 'int', 'Khóa ngoại (liên kết duy nhất đến tblBooking)'],
    ['user_id', 'int', 'Khóa ngoại (nhân viên lập hóa đơn, liên kết tblUser)'],
    ['exportDate', 'date', 'Ngày xuất hóa đơn — trục thời gian gom nhóm theo tháng'],
    ['totalAmount', 'decimal(18,2)', 'Số tiền thực thu — giá trị được SUM để tính doanh thu'],
    ['paymentMethod', 'varchar', 'Phương thức thanh toán (Tiền mặt, Chuyển khoản)'],
])

para('Bảng tblBooking: Lưu thông tin khách đăng ký đặt lịch (nguồn của thống kê lượng khách)',
     bold=True)
table(['Cột', 'Kiểu dữ liệu', 'Ghi chú'], [
    ['id', 'int', 'Khóa chính, tự động tăng'],
    ['client_id', 'int', 'Khóa ngoại (liên kết đến tblClient)'],
    ['user_id', 'int', 'Khóa ngoại (nhân viên phụ trách, liên kết tblUser)'],
    ['bookDate', 'date', 'Ngày đặt lịch — dùng lọc khoảng thời gian báo cáo'],
    ['bookTime', 'time', 'Giờ đặt lịch — gom nhóm theo HOUR(bookTime) để chia khung giờ'],
    ['healthGoal', 'varchar', 'Mục tiêu sức khỏe của khách'],
    ['status', 'varchar', 'Trạng thái đơn — loại trừ "Đã hủy" khi thống kê'],
    ['totalAmount', 'decimal(18,2)', 'Tổng tạm tính — dùng SUM/AVG doanh thu theo khung giờ'],
])

para('Bảng tblUser: Lưu thông tin nhân sự nội bộ (tác nhân Manager đăng nhập xem báo cáo)',
     bold=True)
table(['Cột', 'Kiểu dữ liệu', 'Ghi chú'], [
    ['id', 'int', 'Khóa chính, tự động tăng'],
    ['username', 'varchar', 'Tên tài khoản đăng nhập'],
    ['password', 'varchar', 'Mật khẩu tài khoản'],
    ['fullName', 'varchar', 'Họ và tên nhân viên'],
    ['role', 'varchar', 'Vai trò/Chức vụ (Consultant, Manager)'],
    ['phoneNumber', 'varchar', 'Số điện thoại nhân viên'],
])
para('Hai báo cáo chỉ đọc dữ liệu, không INSERT/UPDATE/DELETE. Vì vậy không phát sinh bảng '
     'tblRevenueStat hay tblTrafficStat — kết quả là giá trị dẫn xuất, sinh ra tại thời điểm '
     'truy vấn.', italic=True)

# ---------- III ----------
h1('III. THIẾT KẾ CHI TIẾT CÁC MODULE')

# Module 1
h2('1. Thiết kế chi tiết module Báo cáo doanh thu theo tháng')
h3('1.1. Thiết kế tĩnh')
para('1) Tầng Giao diện (Boundary Classes)', bold=True)
bullet('ManagerHomeFrm: Màn hình chính của Người quản lý. Thành phần: btnReport (Xem báo cáo '
       'thống kê), btnLogout.')
bullet('ManagerReportFrm: Menu điều hướng chọn loại báo cáo. Thành phần: btnRevenue, btnTraffic, '
       'btnBack.')
bullet('RevenueReportFrm: Nhập khoảng thời gian và hiển thị bảng doanh thu theo tháng. Thành '
       'phần cần vẽ: cboType, txtStart, txtEnd, btnView (Thống kê), btnBack, table (JTable).')
para('2) Tầng Điều khiển / Truy xuất dữ liệu (Control/DAO Classes)', bold=True)
bullet('StatDAO (kế thừa DAO – kết nối Singleton tới MySQL): '
       '+ getMonthlyRevenue(Date start, Date end): ArrayList<RevenueStat> — tổng hợp doanh thu '
       'từ tblBill, gom nhóm theo YEAR(exportDate), MONTH(exportDate), sắp xếp tăng dần.')
bullet('DateUtil: + parse(String): Date — kiểm tra ngày định dạng dd/MM/yyyy.')
bullet('Money: + vnd(double): String — định dạng tiền tệ VND.')
para('3) Tầng Thực thể (Entity Classes)', bold=True)
bullet('RevenueStat: month, year, totalBookings, totalRevenue.')
bullet('Bill (nguồn dữ liệu): id, exportDate, totalAmount, paymentMethod.')
bullet('User: id, username, fullName.')

h3('1.2. Thiết kế động (Scenario chức năng Xem báo cáo doanh thu theo tháng)')
numbered('Người quản lý đăng nhập, tại ManagerHomeFrm nhấn "Xem báo cáo thống kê".')
numbered('ManagerReportFrm hiển thị, Người quản lý nhấn "Báo cáo doanh thu theo tháng".')
numbered('RevenueReportFrm hiển thị với loại báo cáo = Doanh thu theo tháng. Người quản lý nhập '
         'Từ ngày – Đến ngày (dd/MM/yyyy) rồi nhấn "Thống kê".')
numbered('actionPerformed() gọi DateUtil.parse() kiểm tra định dạng và điều kiện ngày bắt đầu ≤ '
         'ngày kết thúc; nếu sai → thông báo lỗi và dừng.')
numbered('Nếu hợp lệ, gọi StatDAO.getMonthlyRevenue(start, end).')
numbered('StatDAO chạy truy vấn tổng hợp trên tblBill: SUM(totalAmount), COUNT(id), '
         'GROUP BY YEAR(exportDate), MONTH(exportDate), ORDER BY year, month.')
numbered('Kết quả đóng gói thành danh sách RevenueStat và đổ ra JTable: STT, Tháng, Năm, Tổng số '
         'đơn, Tổng doanh thu (định dạng VND qua Money.vnd).')
numbered('Nếu danh sách rỗng → hiển thị "Không có dữ liệu trong khoảng thời gian này!".')

# Module 2
h2('2. Thiết kế chi tiết module Thống kê lượng khách theo khung giờ')
h3('2.1. Thiết kế tĩnh')
para('1) Tầng Giao diện (Boundary Classes)', bold=True)
bullet('ManagerHomeFrm: Màn hình chính của Người quản lý (btnReport, btnLogout).')
bullet('ManagerReportFrm: Menu chọn báo cáo (btnTraffic, btnRevenue, btnBack).')
bullet('TrafficStatFrm: Nhập khoảng thời gian và hiển thị bảng lượng khách theo khung giờ. '
       'Thành phần cần vẽ: txtStart, txtEnd, btnView (Thống kê), btnBack, table (JTable).')
para('2) Tầng Điều khiển / Truy xuất dữ liệu (Control/DAO Classes)', bold=True)
bullet('StatDAO: + getCustomerTrafficByTime(Date start, Date end): ArrayList<TrafficStat> — '
       'đếm lượt đặt lịch và tính doanh thu theo từng khung giờ (GROUP BY HOUR(bookTime)), loại '
       'trừ lịch "Đã hủy", sắp xếp giảm dần theo tổng doanh thu.')
bullet('DateUtil, Money: tiện ích parse ngày và định dạng tiền tệ.')
para('3) Tầng Thực thể (Entity Classes)', bold=True)
bullet('TrafficStat: timeFrame, customerCount, avgRevenue, totalRevenue.')
bullet('Booking (nguồn dữ liệu): id, bookDate, bookTime, status, totalAmount.')

h3('2.2. Thiết kế động (Scenario chức năng Xem thống kê lượng khách theo khung giờ)')
numbered('Người quản lý tại ManagerHomeFrm nhấn "Xem báo cáo thống kê".')
numbered('ManagerReportFrm hiển thị, Người quản lý nhấn "Thống kê lượng khách theo khung giờ".')
numbered('TrafficStatFrm hiển thị. Người quản lý nhập Từ ngày – Đến ngày rồi nhấn "Thống kê".')
numbered('actionPerformed() gọi DateUtil.parse() kiểm tra định dạng và điều kiện ngày; nếu sai → '
         'thông báo lỗi và dừng.')
numbered('Nếu hợp lệ, gọi StatDAO.getCustomerTrafficByTime(start, end).')
numbered('StatDAO chạy truy vấn trên tblBooking: COUNT(id), SUM(totalAmount), AVG(totalAmount), '
         'GROUP BY HOUR(bookTime), điều kiện status <> "Đã hủy", ORDER BY revenue DESC.')
numbered('Mỗi dòng kết quả chuyển thành khung giờ "HH:00 - HH:00", đóng gói thành TrafficStat; '
         'đổ ra JTable: STT, Khung giờ, TB số lượng khách, TB doanh thu/khách, Tổng doanh thu.')
numbered('Bảng đã được CSDL sắp xếp giảm dần theo tổng doanh thu → nhận biết ngay khung giờ cao '
         'điểm để phân bổ nguồn lực.')
numbered('Nếu danh sách rỗng → hiển thị "Không có dữ liệu trong khoảng thời gian này!".')

out = '/Users/e4gle/Documents/CNPM/docs/Pha_ThietKe_TruongGiaBao.docx'
doc.save(out)
print('Saved:', out)
