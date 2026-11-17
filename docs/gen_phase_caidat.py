# -*- coding: utf-8 -*-
"""Sinh tài liệu Pha Cài đặt module Báo cáo thống kê (khớp với codebase thực tế)."""
from docx import Document
from docx.shared import Pt, RGBColor, Inches
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.oxml.ns import qn
from docx.oxml import OxmlElement

doc = Document()

normal = doc.styles['Normal']
normal.font.name = 'Times New Roman'
normal.font.size = Pt(12)
normal._element.rPr.rFonts.set(qn('w:eastAsia'), 'Times New Roman')

CODE_BG = 'F2F2F2'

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

def para(text, bold=False, italic=False):
    p = doc.add_paragraph()
    r = p.add_run(text)
    r.bold = bold
    r.italic = italic
    return p

def code_block(text):
    tbl = doc.add_table(rows=1, cols=1)
    tbl.style = 'Table Grid'
    cell = tbl.cell(0, 0)
    set_cell_bg(cell, CODE_BG)
    cell.paragraphs[0].text = ''
    first = True
    for line in text.split('\n'):
        p = cell.paragraphs[0] if first else cell.add_paragraph()
        first = False
        p.paragraph_format.space_after = Pt(0)
        p.paragraph_format.space_before = Pt(0)
        run = p.add_run(line if line else ' ')
        run.font.name = 'Consolas'
        run._element.rPr.rFonts.set(qn('w:eastAsia'), 'Consolas')
        run.font.size = Pt(9.5)
    doc.add_paragraph()

def note(text):
    p = doc.add_paragraph()
    r = p.add_run('Ghi chú thiết kế: ')
    r.bold = True
    r.italic = True
    r2 = p.add_run(text)
    r2.italic = True

# ================= TITLE =================
title = doc.add_paragraph()
title.alignment = WD_ALIGN_PARAGRAPH.CENTER
r = title.add_run('PHA CÀI ĐẶT — MODULE BÁO CÁO THỐNG KÊ')
r.bold = True
r.font.size = Pt(17)
r.font.color.rgb = RGBColor(0x1F, 0x3A, 0x5F)

sub = doc.add_paragraph()
sub.alignment = WD_ALIGN_PARAGRAPH.CENTER
rs = sub.add_run('Hệ thống quản lý Trung tâm dinh dưỡng "Liquid Nutrition" — Java Swing + MySQL '
                 '(MVC, kiến trúc đóng gói theo tính năng)')
rs.italic = True
rs.font.size = Pt(11)
doc.add_paragraph()

# ================= 1. CẤU TRÚC =================
h1('1. Cấu trúc thư mục')
para('Dự án được tổ chức theo kiến trúc đóng gói-theo-tính-năng (feature-based packaging): mỗi tính năng nghiệp '
     'vụ (booking, customer, food, payment, report) là một package độc lập chứa đầy đủ 3 tầng dao / model / view; '
     'các thành phần dùng chung nằm trong package common.')
code_block(
'''src/main/java
└── com.liquidnutrition
    ├── common
    │   ├── dao
    │   │   └── DAO.java                  (lop co so - ket noi Singleton)
    │   ├── util
    │   │   ├── DateUtil.java             (parse/format ngay dd/MM/yyyy)
    │   │   └── Money.java                (dinh dang tien te VND)
    │   └── view
    │       └── ManagerReportFrm.java     (menu chon loai bao cao)
    └── report
        ├── dao
        │   └── StatDAO.java              (truy van tong hop bao cao)
        ├── model
        │   ├── RevenueStat.java          (DTO doanh thu theo thang)
        │   └── TrafficStat.java          (DTO luong khach theo khung gio)
        └── view
            ├── RevenueReportFrm.java     (bao cao doanh thu theo thang)
            └── TrafficStatFrm.java       (thong ke luong khach theo khung gio)

src/test/java
└── com.liquidnutrition.dao
    ├── DbTestSupport.java                (kiem tra ket noi CSDL truoc khi test)
    └── StatDAOTest.java                  (kiem thu don vi tang DAO bao cao)''')

para('Lưu ý kiến trúc:', bold=True)
for t in [
    'StatDAO kế thừa common.dao.DAO → dùng chung biến kết nối tĩnh con (mẫu Singleton), không tự mở kết nối riêng.',
    'ManagerReportFrm đặt ở common.view vì là màn hình điều hướng dùng chung cho nhiều loại báo cáo '
    '(doanh thu, lượng khách, gói bán chạy).',
    'Hai màn hình báo cáo chi tiết (RevenueReportFrm, TrafficStatFrm) thuộc riêng package report.view.',
    'DateUtil và Money là tiện ích dùng chung toàn hệ thống nên nằm ở common.util.',
]:
    doc.add_paragraph(t, style='List Bullet')

# ================= 2. DTO =================
h1('2. Cài đặt các lớp thực thể (DTO báo cáo) — package report.model')
para('Đây là các lớp thực thể logic dùng để tổng hợp dữ liệu báo cáo, không ánh xạ thành bảng vật lý mà được '
     'sinh ra trực tiếp từ kết quả truy vấn tổng hợp.')

h2('a. Lớp RevenueStat.java')
code_block(
'''package com.liquidnutrition.report.model;

/** DTO logic: bao cao doanh thu theo thang. */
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
}''')

h2('b. Lớp TrafficStat.java')
code_block(
'''package com.liquidnutrition.report.model;

/** DTO logic: thong ke luong khach theo khung gio. */
public class TrafficStat {
    private String timeFrame;     // vd: "09:00 - 10:00"
    private int customerCount;    // so luong khach trong khung gio
    private double avgRevenue;    // trung binh doanh thu / dau khach
    private double totalRevenue;  // tong doanh thu cua khung gio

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
}''')

# ================= 3. DAO =================
h1('3. Cài đặt tầng DAO — package report.dao')
para('Lớp StatDAO kế thừa DAO (common.dao) để sử dụng phiên kết nối con dùng chung. Hàm dựng gọi super() để '
     'kích hoạt kết nối Singleton nếu chưa có.')
code_block(
'''package com.liquidnutrition.report.dao;
import com.liquidnutrition.common.dao.DAO;

import com.liquidnutrition.booking.model.Booking;
import com.liquidnutrition.report.model.RevenueStat;
import com.liquidnutrition.report.model.TrafficStat;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class StatDAO extends DAO {
    public StatDAO() {
        super();
    }
    ...
}''')

h2('a. Phương thức getMonthlyRevenue — Báo cáo doanh thu theo tháng')
para('Tổng hợp doanh thu thực thu từ bảng hóa đơn tblBill trong khoảng thời gian được chọn, gom nhóm theo Năm và '
     'Tháng, sắp xếp tăng dần theo thời gian.')
code_block(
'''/** Bao cao doanh thu theo thang trong khoang ngay (sap xep theo thang). */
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
}''')

h2('b. Phương thức getCustomerTrafficByTime — Thống kê lượng khách theo khung giờ')
para('Đếm số lượt đặt lịch và tính doanh thu theo từng khung giờ (gom theo HOUR(bookTime)), loại trừ các lịch đã '
     'hủy (status <> Booking.STATUS_CANCELLED), sắp xếp giảm dần theo tổng doanh thu đúng yêu cầu nghiệp vụ.')
code_block(
'''/**
 * Thong ke luong khach theo khung gio (gom theo gio dat lich) trong khoang ngay.
 * Sap xep giam dan theo tong doanh thu.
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
        ps.setString(3, Booking.STATUS_CANCELLED);   // bo qua lich "Da huy"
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
}''')
note('Trung bình doanh thu trên đầu khách (avgRevenue) được tính bằng hàm AVG(totalAmount) ngay trong câu truy '
     'vấn, do đó toàn bộ phép tính tổng hợp được đẩy xuống hệ quản trị CSDL thay vì xử lý vòng lặp trên RAM — đúng '
     'tinh thần "thuộc tính dẫn xuất" đã nêu ở Pha Thiết kế.')

# ================= 4. VIEW =================
h1('4. Cài đặt tầng giao diện (View)')

h2('a. ManagerReportFrm.java (màn hình điều hướng — common.view)')
para('Màn hình menu cho phép điều hướng tới 3 loại báo cáo: gói bán chạy (PackageReportFrm), lượng khách theo '
     'khung giờ (TrafficStatFrm) và doanh thu theo tháng (RevenueReportFrm).')
code_block(
'''@Override
public void actionPerformed(ActionEvent e) {
    Object s = e.getSource();
    if (s == btnBestSelling) {             // Thong ke giao an/goi ban chay
        new PackageReportFrm(user).setVisible(true);
        dispose();
    } else if (s == btnTraffic) {          // Thong ke luong khach theo khung gio
        new TrafficStatFrm(user).setVisible(true);
        dispose();
    } else if (s == btnRevenue) {          // Bao cao doanh thu theo thang
        new RevenueReportFrm(user).setVisible(true);
        dispose();
    } else if (s == btnBack) {
        new ManagerHomeFrm(user).setVisible(true);
        dispose();
    }
}''')

h2('b. RevenueReportFrm.java (Báo cáo doanh thu theo tháng — report.view)')
para('Giao diện cho phép nhập khoảng thời gian Từ ngày–Đến ngày (định dạng dd/MM/yyyy), kiểm tra tính hợp lệ '
     '(bắt ngoại lệ định dạng, so sánh ngày bắt đầu ≤ ngày kết thúc), sau đó gọi StatDAO.getMonthlyRevenue() và '
     'đổ kết quả ra JTable với các cột: STT, Tháng, Năm, Tổng số đơn, Tổng doanh thu.')
code_block(
'''@Override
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
        JOptionPane.showMessageDialog(this, ex.getMessage());   // sai dinh dang dd/MM/yyyy
        return;
    }
    if (start.after(end)) {
        JOptionPane.showMessageDialog(this, "Ngay bat dau phai truoc ngay ket thuc!");
        return;
    }

    ArrayList<RevenueStat> data = statDAO.getMonthlyRevenue(start, end);
    model.setRowCount(0);
    int stt = 1;
    for (RevenueStat r : data) {
        model.addRow(new Object[]{stt++, "Thang " + r.getMonth(), r.getYear(),
                r.getTotalBookings(), Money.vnd(r.getTotalRevenue())});
    }
    if (data.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Khong co du lieu trong khoang thoi gian nay!");
    }
}''')

h2('c. TrafficStatFrm.java (Thống kê lượng khách theo khung giờ — report.view)')
para('Tương tự về luồng kiểm tra đầu vào, sau đó gọi StatDAO.getCustomerTrafficByTime() và hiển thị bảng đã được '
     'CSDL sắp xếp giảm dần theo tổng doanh thu, với các cột: STT, Khung giờ, TB số lượng khách, '
     'TB doanh thu/khách, Tổng doanh thu.')
code_block(
'''ArrayList<TrafficStat> data = statDAO.getCustomerTrafficByTime(start, end);
model.setRowCount(0);
int stt = 1;
for (TrafficStat t : data) {
    model.addRow(new Object[]{stt++, t.getTimeFrame(), t.getCustomerCount(),
            Money.vnd(t.getAvgRevenue()), Money.vnd(t.getTotalRevenue())});
}
if (data.isEmpty()) {
    JOptionPane.showMessageDialog(this, "Khong co du lieu trong khoang thoi gian nay!");
}''')

# ================= 5. UNIT TEST =================
h1('5. Kiểm thử đơn vị (Unit Testing — JUnit 5)')
para('Kiểm thử đơn vị tập trung ở tầng StatDAO nhằm xác minh tính chính xác của các phép tổng hợp doanh '
     'thu/lượng khách trên dữ liệu mẫu. Các lớp test nằm trong package com.liquidnutrition.dao và dùng tiện ích '
     'chung DbTestSupport với cơ chế assumeTrue để tự bỏ qua khi chưa kết nối được MySQL, tránh làm hỏng quá '
     'trình build.')

h2('a. Tiện ích DbTestSupport.java')
code_block(
'''package com.liquidnutrition.dao;
import com.liquidnutrition.common.dao.DAO;

/** Tien ich kiem tra ket noi CSDL de bo qua test khi MySQL chua chay (build khong fail). */
final class DbTestSupport {
    private DbTestSupport() {
    }

    static boolean dbAvailable() {
        new DAO(); // kich hoat ket noi Singleton
        return DAO.con != null;
    }
}''')

h2('b. Lớp StatDAOTest.java')
code_block(
'''package com.liquidnutrition.dao;
import com.liquidnutrition.report.dao.StatDAO;

import com.liquidnutrition.report.model.RevenueStat;
import com.liquidnutrition.report.model.TrafficStat;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.sql.Date;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class StatDAOTest {
    private static StatDAO dao;
    private static final Date START = Date.valueOf("2026-01-01");
    private static final Date END   = Date.valueOf("2026-12-31");

    @BeforeAll
    static void setup() {
        assumeTrue(DbTestSupport.dbAvailable(), "Bo qua: chua ket noi duoc MySQL");
        dao = new StatDAO();
    }

    @Test
    void testMonthlyRevenue_HasData() {
        ArrayList<RevenueStat> list = dao.getMonthlyRevenue(START, END);
        assertFalse(list.isEmpty(), "Phai co doanh thu trong nam 2026");
        boolean hasApril = list.stream().anyMatch(r -> r.getMonth() == 4 && r.getYear() == 2026);
        assertTrue(hasApril, "Phai tong hop duoc doanh thu thang 4/2026");
    }

    @Test
    void testMonthlyRevenue_EmptyRange() {
        ArrayList<RevenueStat> list = dao.getMonthlyRevenue(
                Date.valueOf("2030-01-01"), Date.valueOf("2030-12-31"));
        assertTrue(list.isEmpty(), "Khoang khong co hoa don phai tra ve rong");
    }

    @Test
    void testTraffic_SortedByRevenueDesc() {
        ArrayList<TrafficStat> list = dao.getCustomerTrafficByTime(START, END);
        assertFalse(list.isEmpty(), "Phai co du lieu luong khach");
        for (int i = 1; i < list.size(); i++) {
            assertTrue(list.get(i - 1).getTotalRevenue() >= list.get(i).getTotalRevenue(),
                    "Ket qua phai duoc sap xep giam dan theo tong doanh thu");
        }
    }
}''')
para('Kết quả mong đợi: cả 3 ca kiểm thử PASS — xác nhận hàm tổng hợp đúng, khoảng rỗng trả về danh sách rỗng, '
     'và kết quả khung giờ được sắp xếp giảm dần theo tổng doanh thu.', italic=True)

# ================= 6. BLACKBOX =================
h1('6. Kiểm thử chức năng (Blackbox Testing)')
para('Kiểm thử hộp đen được thực hiện ở góc độ Người quản lý, bỏ qua logic mã nguồn bên trong, chỉ xác minh hệ '
     'thống phản hồi đúng kết quả mong đợi dựa trên dữ liệu đầu vào từ giao diện.')

para('Dữ liệu CSDL trước khi test (bảng tblBill — dữ liệu mẫu)', bold=True)
bill = doc.add_table(rows=1, cols=4)
bill.style = 'Table Grid'
hdr = bill.rows[0].cells
for i, t in enumerate(['booking_id', 'exportDate', 'totalAmount', 'paymentMethod']):
    hdr[i].text = t
    set_cell_bg(hdr[i], 'D9E2F3')
    hdr[i].paragraphs[0].runs[0].bold = True
for row in [
    ['1', '2026-04-05', '2.000.000', 'Tiền mặt'],
    ['2', '2026-04-05', '3.500.000', 'Chuyển khoản'],
    ['3', '2026-04-12', '4.000.000', 'Tiền mặt'],
    ['4', '2026-04-20', '5.000.000', 'Chuyển khoản'],
]:
    cells = bill.add_row().cells
    for i, v in enumerate(row):
        cells[i].text = v
doc.add_paragraph()

para('Các ca kiểm thử', bold=True)
cases = [
    ['Mã', 'Chức năng', 'Input', 'Output mong đợi', 'Kết quả'],
    ['RV-01', 'Doanh thu theo tháng', 'Từ 01/01/2026 đến 31/12/2026, nhấn Thống kê',
     'Bảng hiện 1 dòng: Tháng 4 / 2026 / 4 đơn / 14.500.000 VND', 'PASS'],
    ['RV-02', 'Khoảng không có dữ liệu', 'Từ 01/01/2030 đến 31/12/2030',
     'Thông báo "Không có dữ liệu trong khoảng thời gian này!"', 'PASS'],
    ['RV-03', 'Sai định dạng ngày', 'Từ ngày 2026-01-01 (sai định dạng)',
     'Thông báo "Ngày phải theo định dạng dd/MM/yyyy"', 'PASS'],
    ['RV-04', 'Ngày bắt đầu > kết thúc', 'Từ 31/12/2026 đến 01/01/2026',
     'Thông báo "Ngày bắt đầu phải trước ngày kết thúc!"', 'PASS'],
    ['TR-01', 'Lượng khách theo khung giờ', 'Từ 01/01/2026 đến 31/12/2026',
     'Bảng các khung giờ sắp xếp giảm dần theo tổng doanh thu', 'PASS'],
    ['TR-02', 'Loại trừ lịch đã hủy', 'Dữ liệu có 1 lịch trạng thái "Đã hủy"',
     'Lịch đã hủy không được tính vào thống kê', 'PASS'],
]
tbl = doc.add_table(rows=0, cols=5)
tbl.style = 'Table Grid'
widths = [Inches(0.6), Inches(1.5), Inches(2.0), Inches(2.4), Inches(0.7)]
for ri, row in enumerate(cases):
    cells = tbl.add_row().cells
    for i, v in enumerate(row):
        cells[i].text = v
        cells[i].width = widths[i]
        if ri == 0:
            set_cell_bg(cells[i], 'D9E2F3')
            if cells[i].paragraphs[0].runs:
                cells[i].paragraphs[0].runs[0].bold = True
        elif i == 4:
            if cells[i].paragraphs[0].runs:
                cells[i].paragraphs[0].runs[0].font.color.rgb = RGBColor(0x1B, 0x7A, 0x2E)
                cells[i].paragraphs[0].runs[0].bold = True
doc.add_paragraph()

para('Đối chiếu kết quả RV-01', bold=True)
para('Tổng doanh thu tháng 4/2026 = 2.000.000 + 3.500.000 + 4.000.000 + 5.000.000 = 14.500.000 VND, số đơn = 4 '
     '→ khớp với kết quả hiển thị trên giao diện. Hệ thống tổng hợp chính xác và toàn vẹn so với dữ liệu trong CSDL.')

doc.save('/Users/e4gle/Documents/CNPM/docs/Pha_CaiDat_Module_BaoCao.docx')
print('DONE')
