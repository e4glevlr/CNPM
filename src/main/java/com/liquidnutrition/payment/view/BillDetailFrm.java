package com.liquidnutrition.payment.view;

import com.liquidnutrition.payment.dao.BillDAO;
import com.liquidnutrition.booking.dao.BookingDAO;
import com.liquidnutrition.payment.model.Bill;
import com.liquidnutrition.booking.model.Booking;
import com.liquidnutrition.booking.model.BookedPackage;
import com.liquidnutrition.customer.model.User;
import com.liquidnutrition.common.util.Money;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/** Chi tiet hoa don va xac nhan thanh toan (1 booking -> 1 hoa don). */
public class BillDetailFrm extends JDialog implements ActionListener {
    private final PaymentListFrm parent;
    private final User staff;
    private final Booking booking;
    private final BillDAO billDAO = new BillDAO();
    private final BookingDAO bookingDAO = new BookingDAO();

    private final JComboBox<String> cbMethod = new JComboBox<>(new String[]{"Tiền mặt", "Chuyển khoản", "Thẻ"});
    private final JButton btnConfirm = new JButton("Xác nhận thanh toán");
    private final JButton btnCancel = new JButton("Hủy");

    public BillDetailFrm(PaymentListFrm parent, User staff, Booking booking) {
        super(parent, "Hóa đơn thanh toán", true);
        this.parent = parent;
        this.staff = staff;
        this.booking = booking;

        JPanel info = new JPanel(new GridLayout(3, 1, 4, 4));
        info.setBorder(BorderFactory.createEmptyBorder(10, 14, 6, 14));
        info.add(new JLabel("Khách hàng: " + booking.getClient().getFullName()));
        info.add(new JLabel("Mã đặt lịch: #" + booking.getId()));
        info.add(new JLabel("Tổng thanh toán: " + Money.vnd(booking.getTotalAmount())));

        DefaultTableModel model = new DefaultTableModel(new String[]{"Mã gói", "Tên gói", "SL", "Đơn giá", "Thành tiền"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        for (BookedPackage bp : booking.getBookedPackages()) {
            model.addRow(new Object[]{bp.getConsultationPackage().getPackageCode(),
                    bp.getConsultationPackage().getName(), bp.getQuantity(),
                    Money.vnd(bp.getPrice()), Money.vnd(bp.getSubTotal())});
        }
        JTable table = new JTable(model);

        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        south.add(new JLabel("Phương thức:"));
        south.add(cbMethod);
        south.add(btnConfirm);
        south.add(btnCancel);

        add(info, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);

        btnConfirm.addActionListener(this);
        btnCancel.addActionListener(this);
        setSize(560, 320);
        setLocationRelativeTo(parent);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnCancel) {
            dispose();
            return;
        }

        Bill bill = new Bill();
        bill.setBooking(booking);
        bill.setUser(staff);
        bill.setTotalAmount(booking.getTotalAmount());
        bill.setPaymentMethod((String) cbMethod.getSelectedItem());

        if (billDAO.addBill(bill) && bookingDAO.updateStatus(booking.getId(), Booking.STATUS_PAID)) {
            JOptionPane.showMessageDialog(this, "Thanh toán thành công và đã xuất hóa đơn!");
            parent.reload();
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Thanh toán thất bại (có thể đơn đã được thanh toán)!");
        }
    }
}
