package com.liquidnutrition.payment.view;
import com.liquidnutrition.common.view.ConsultantHomeFrm;

import com.liquidnutrition.booking.dao.BookingDAO;
import com.liquidnutrition.booking.model.Booking;
import com.liquidnutrition.customer.model.User;
import com.liquidnutrition.common.util.Money;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

/** Danh sach lich hen dang cho thanh toan. */
public class PaymentListFrm extends JFrame implements ActionListener {
    private final User staff;
    private final BookingDAO bookingDAO = new BookingDAO();

    private final JButton btnRefresh = new JButton("Làm mới");
    private final JButton btnCreateBill = new JButton("Lập hóa đơn");
    private final JButton btnBack = new JButton("Quay lại");

    private final String[] cols = {"Mã ĐK", "Khách hàng", "SĐT", "Ngày", "Giờ", "Tổng tiền (tạm tính)"};
    private final DefaultTableModel model = new DefaultTableModel(cols, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private ArrayList<Booking> bookings = new ArrayList<>();

    public PaymentListFrm(User staff) {
        super("Thanh toán hóa đơn");
        this.staff = staff;

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Danh sách khách đang chờ thanh toán"));
        top.add(btnRefresh);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.add(btnCreateBill);
        bottom.add(btnBack);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        btnRefresh.addActionListener(this);
        btnCreateBill.addActionListener(this);
        btnBack.addActionListener(this);

        setSize(820, 440);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        load();
    }

    private void load() {
        bookings = bookingDAO.getPendingBookings();
        model.setRowCount(0);
        for (Booking b : bookings) {
            model.addRow(new Object[]{b.getId(), b.getClient().getFullName(), b.getClient().getPhoneNumber(),
                    b.getBookDate(), b.getBookTime(), Money.vnd(b.getTotalAmount())});
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object s = e.getSource();
        if (s == btnRefresh) {
            load();
        } else if (s == btnCreateBill) {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn một đơn đặt lịch cần thanh toán!");
                return;
            }
            new BillDetailFrm(this, staff, bookings.get(row)).setVisible(true);
        } else if (s == btnBack) {
            new ConsultantHomeFrm(staff).setVisible(true);
            dispose();
        }
    }

    /** Goi lai sau khi thanh toan xong de xoa don khoi danh sach cho. */
    void reload() {
        load();
    }
}
