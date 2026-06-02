package com.liquidnutrition.booking.view;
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

/** Tim kiem lich hen theo SDT khach hang de sua thong tin dat lich. */
public class SearchBookingFrm extends JFrame implements ActionListener {
    private final User staff;
    private final BookingDAO bookingDAO = new BookingDAO();

    private final JTextField txtPhone = new JTextField(16);
    private final JButton btnSearch = new JButton("Tìm kiếm");
    private final JButton btnEdit = new JButton("Sửa lịch đã chọn");
    private final JButton btnBack = new JButton("Quay lại");

    private final String[] cols = {"Mã ĐK", "Khách hàng", "SĐT", "Chuyên gia", "Ngày", "Giờ", "Trạng thái", "Tổng tiền"};
    private final DefaultTableModel model = new DefaultTableModel(cols, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private ArrayList<Booking> bookings = new ArrayList<>();

    public SearchBookingFrm(User staff) {
        super("Sửa thông tin đặt lịch");
        this.staff = staff;

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("SĐT khách hàng:"));
        top.add(txtPhone);
        top.add(btnSearch);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.add(btnEdit);
        bottom.add(btnBack);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        btnSearch.addActionListener(this);
        btnEdit.addActionListener(this);
        btnBack.addActionListener(this);

        setSize(900, 440);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }

    private void load() {
        bookings = bookingDAO.searchBookingByPhone(txtPhone.getText().trim());
        model.setRowCount(0);
        for (Booking b : bookings) {
            model.addRow(new Object[]{b.getId(), b.getClient().getFullName(), b.getClient().getPhoneNumber(),
                    b.getUser().getFullName(), b.getBookDate(), b.getBookTime(), b.getStatus(),
                    Money.vnd(b.getTotalAmount())});
        }
        if (bookings.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Không tìm thấy lịch hẹn!");
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object s = e.getSource();
        if (s == btnSearch) {
            load();
        } else if (s == btnEdit) {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn một lịch hẹn!");
                return;
            }
            Booking b = bookings.get(row);
            if (!Booking.STATUS_PENDING.equals(b.getStatus())) {
                JOptionPane.showMessageDialog(this, "Chỉ sửa được lịch đang ở trạng thái \"Chờ tư vấn\"!");
                return;
            }
            new EditBookingFrm(staff, b).setVisible(true);
            dispose();
        } else if (s == btnBack) {
            new ConsultantHomeFrm(staff).setVisible(true);
            dispose();
        }
    }
}
