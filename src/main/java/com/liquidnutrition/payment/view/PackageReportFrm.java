package com.liquidnutrition.payment.view;
import com.liquidnutrition.common.view.ManagerReportFrm;

import com.liquidnutrition.payment.dao.PackageStatDAO;
import com.liquidnutrition.customer.model.User;
import com.liquidnutrition.payment.model.PackageStat;
import com.liquidnutrition.common.util.DateUtil;
import com.liquidnutrition.common.util.Money;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Date;
import java.util.ArrayList;

/** Thong ke giao an / goi tu van ban chay theo khoang ngay (sap xep giam dan theo doanh thu). */
public class PackageReportFrm extends JFrame implements ActionListener {
    private final User user;
    private final PackageStatDAO statDAO = new PackageStatDAO();

    private final JTextField txtStart = new JTextField("01/01/2026", 10);
    private final JTextField txtEnd = new JTextField("31/12/2026", 10);
    private final JButton btnView = new JButton("Thống kê");
    private final JButton btnBack = new JButton("Quay lại");

    private final String[] cols = {"STT", "Mã gói", "Tên gói tư vấn", "Số lượt đăng ký", "Tổng doanh thu"};
    private final DefaultTableModel model = new DefaultTableModel(cols, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);

    public PackageReportFrm(User user) {
        super("Thống kê gói tư vấn bán chạy");
        this.user = user;

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Từ ngày:"));
        top.add(txtStart);
        top.add(new JLabel("Đến ngày:"));
        top.add(txtEnd);
        top.add(btnView);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.add(btnBack);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        btnView.addActionListener(this);
        btnBack.addActionListener(this);

        setSize(720, 440);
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

        ArrayList<PackageStat> data = statDAO.getBestSellingPackages(start, end);
        model.setRowCount(0);
        int stt = 1;
        for (PackageStat ps : data) {
            model.addRow(new Object[]{stt++, ps.getPackageCode(), ps.getPackageName(),
                    ps.getTotalSales(), Money.vnd(ps.getTotalRevenue())});
        }
        if (data.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Không có dữ liệu trong khoảng thời gian này!");
        }
    }
}
