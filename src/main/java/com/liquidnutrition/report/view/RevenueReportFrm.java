package com.liquidnutrition.report.view;
import com.liquidnutrition.common.view.ManagerReportFrm;

import com.liquidnutrition.report.dao.StatDAO;
import com.liquidnutrition.customer.model.User;
import com.liquidnutrition.report.model.RevenueStat;
import com.liquidnutrition.report.model.TrafficStat;
import com.liquidnutrition.common.util.DateUtil;
import com.liquidnutrition.common.util.Money;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Date;
import java.util.ArrayList;

/** Bao cao thong ke: chon giua doanh thu theo thang va luong khach theo khung gio. */
public class RevenueReportFrm extends JFrame implements ActionListener {
    public static final String OPT_REVENUE = "Báo cáo doanh thu theo tháng";
    public static final String OPT_TRAFFIC = "Thống kê lượng khách theo khung giờ";

    private final User user;
    private final StatDAO statDAO = new StatDAO();

    private final JComboBox<String> cboType = new JComboBox<>(new String[]{OPT_TRAFFIC, OPT_REVENUE});
    private final JTextField txtStart = new JTextField("01/01/2026", 10);
    private final JTextField txtEnd = new JTextField("31/12/2026", 10);
    private final JButton btnView = new JButton("Thống kê");
    private final JButton btnBack = new JButton("Quay lại");

    private final DefaultTableModel model = new DefaultTableModel() {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);

    public RevenueReportFrm(User user) {
        this(user, OPT_TRAFFIC);
    }

    public RevenueReportFrm(User user, String initialType) {
        super("Báo cáo thống kê");
        this.user = user;
        cboType.setSelectedItem(initialType);

        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row1.add(new JLabel("Loại báo cáo:"));
        row1.add(cboType);

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row2.add(new JLabel("Từ ngày:"));
        row2.add(txtStart);
        row2.add(new JLabel("Đến ngày:"));
        row2.add(txtEnd);
        row2.add(btnView);

        JPanel top = new JPanel(new GridLayout(2, 1));
        top.add(row1);
        top.add(row2);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.add(btnBack);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        btnView.addActionListener(this);
        btnBack.addActionListener(this);
        cboType.addActionListener(e -> model.setRowCount(0));

        setSize(720, 460);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }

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
            JOptionPane.showMessageDialog(this, ex.getMessage());
            return;
        }
        if (start.after(end)) {
            JOptionPane.showMessageDialog(this, "Ngày bắt đầu phải trước ngày kết thúc!");
            return;
        }

        boolean hasData = OPT_TRAFFIC.equals(cboType.getSelectedItem())
                ? loadTraffic(start, end)
                : loadRevenue(start, end);
        if (!hasData) {
            JOptionPane.showMessageDialog(this, "Không có dữ liệu trong khoảng thời gian này!");
        }
    }

    private boolean loadRevenue(Date start, Date end) {
        model.setColumnIdentifiers(new String[]{"STT", "Tháng", "Năm", "Tổng số đơn", "Tổng doanh thu"});
        model.setRowCount(0);
        ArrayList<RevenueStat> data = statDAO.getMonthlyRevenue(start, end);
        int stt = 1;
        for (RevenueStat r : data) {
            model.addRow(new Object[]{stt++, "Tháng " + r.getMonth(), r.getYear(),
                    r.getTotalBookings(), Money.vnd(r.getTotalRevenue())});
        }
        return !data.isEmpty();
    }

    private boolean loadTraffic(Date start, Date end) {
        model.setColumnIdentifiers(new String[]{"STT", "Khung giờ", "TB số lượng khách", "TB doanh thu/khách", "Tổng doanh thu"});
        model.setRowCount(0);
        ArrayList<TrafficStat> data = statDAO.getCustomerTrafficByTime(start, end);
        int stt = 1;
        for (TrafficStat t : data) {
            model.addRow(new Object[]{stt++, t.getTimeFrame(), t.getCustomerCount(),
                    Money.vnd(t.getAvgRevenue()), Money.vnd(t.getTotalRevenue())});
        }
        return !data.isEmpty();
    }
}
