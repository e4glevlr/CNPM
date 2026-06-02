package com.liquidnutrition.booking.view;
import com.liquidnutrition.common.view.NutritionistHomeFrm;

import com.liquidnutrition.booking.dao.BookingDAO;
import com.liquidnutrition.booking.model.Booking;
import com.liquidnutrition.customer.model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

/** Danh sach ho so khach hang dang cho thiet lap thuc don. */
public class SearchProfileFrm extends JFrame implements ActionListener {
    private final User nutritionist;
    private final BookingDAO bookingDAO = new BookingDAO();

    private final JButton btnRefresh = new JButton("Làm mới");
    private final JButton btnAssign = new JButton("Thiết lập thực đơn");
    private final JButton btnBack = new JButton("Quay lại");

    private final String[] cols = {"Mã ĐK", "Khách hàng", "SĐT", "Chuyên gia", "Ngày", "Giờ", "Mục tiêu"};
    private final DefaultTableModel model = new DefaultTableModel(cols, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private ArrayList<Booking> bookings = new ArrayList<>();

    public SearchProfileFrm(User nutritionist) {
        super("Hồ sơ chờ tư vấn");
        this.nutritionist = nutritionist;

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Danh sách lịch hẹn đang chờ tư vấn"));
        top.add(btnRefresh);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.add(btnAssign);
        bottom.add(btnBack);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        btnRefresh.addActionListener(this);
        btnAssign.addActionListener(this);
        btnBack.addActionListener(this);

        setSize(880, 440);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        load();
    }

    private void load() {
        bookings = bookingDAO.getPendingBookings();
        model.setRowCount(0);
        for (Booking b : bookings) {
            model.addRow(new Object[]{b.getId(), b.getClient().getFullName(), b.getClient().getPhoneNumber(),
                    b.getUser().getFullName(), b.getBookDate(), b.getBookTime(), b.getHealthGoal()});
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object s = e.getSource();
        if (s == btnRefresh) {
            load();
        } else if (s == btnAssign) {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn một hồ sơ khách hàng!");
                return;
            }
            new AssignMenuFrm(nutritionist, bookings.get(row)).setVisible(true);
            dispose();
        } else if (s == btnBack) {
            new NutritionistHomeFrm(nutritionist).setVisible(true);
            dispose();
        }
    }
}
