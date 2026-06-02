package com.liquidnutrition.booking.view;

import com.liquidnutrition.booking.dao.BookingDAO;
import com.liquidnutrition.customer.dao.UserDAO;
import com.liquidnutrition.booking.model.Booking;
import com.liquidnutrition.customer.model.User;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Date;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/** Sua ngay/gio/chuyen gia/muc tieu cua lich hen; kiem tra chong trung lich truoc khi luu. */
public class EditBookingFrm extends JFrame implements ActionListener {
    private static final DateTimeFormatter D = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter T = DateTimeFormatter.ofPattern("HH:mm");

    private final User staff;
    private final Booking booking;
    private final BookingDAO bookingDAO = new BookingDAO();
    private final UserDAO userDAO = new UserDAO();

    private final JComboBox<User> cbNutritionist = new JComboBox<>();
    private final JTextField txtDate = new JTextField(10);
    private final JTextField txtTime = new JTextField(6);
    private final JTextField txtGoal = new JTextField(18);
    private final JButton btnUpdate = new JButton("Cập nhật");
    private final JButton btnBack = new JButton("Quay lại");

    public EditBookingFrm(User staff, Booking booking) {
        super("Sửa lịch hẹn #" + booking.getId());
        this.staff = staff;
        this.booking = booking;

        JPanel form = new JPanel(new GridLayout(5, 2, 6, 6));
        form.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        form.add(new JLabel("Khách hàng:"));
        form.add(new JLabel(booking.getClient().getFullName() + " - " + booking.getClient().getPhoneNumber()));
        form.add(new JLabel("Chuyên gia:")); form.add(cbNutritionist);
        form.add(new JLabel("Ngày (dd/MM/yyyy):")); form.add(txtDate);
        form.add(new JLabel("Giờ (HH:mm):")); form.add(txtTime);
        form.add(new JLabel("Mục tiêu:")); form.add(txtGoal);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(btnUpdate);
        buttons.add(btnBack);

        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        loadNutritionists();
        txtDate.setText(booking.getBookDate().toLocalDate().format(D));
        txtTime.setText(booking.getBookTime().toLocalTime().format(T));
        txtGoal.setText(booking.getHealthGoal());

        btnUpdate.addActionListener(this);
        btnBack.addActionListener(this);
        pack();
        setSize(440, 280);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }

    private void loadNutritionists() {
        for (User u : userDAO.findByRole(User.ROLE_NUTRITIONIST)) {
            cbNutritionist.addItem(u);
            if (u.getId() == booking.getUser().getId()) {
                cbNutritionist.setSelectedItem(u);
            }
        }
        cbNutritionist.setRenderer(new javax.swing.plaf.basic.BasicComboBoxRenderer() {
            @Override
            public Component getListCellRendererComponent(JList list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof User u) setText(u.getFullName());
                return this;
            }
        });
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnBack) {
            new SearchBookingFrm(staff).setVisible(true);
            dispose();
            return;
        }

        User nutritionist = (User) cbNutritionist.getSelectedItem();
        Date date;
        Time time;
        try {
            date = Date.valueOf(LocalDate.parse(txtDate.getText().trim(), D));
            time = Time.valueOf(LocalTime.parse(txtTime.getText().trim(), T));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Sai định dạng ngày/giờ!");
            return;
        }

        // Chong trung lich (bo qua chinh lich dang sua)
        if (bookingDAO.isSlotTaken(nutritionist.getId(), date, time, booking.getId())) {
            JOptionPane.showMessageDialog(this,
                    "Chuyên gia " + nutritionist.getFullName() + " đã có lịch khác vào khung giờ này!",
                    "Trùng lịch", JOptionPane.WARNING_MESSAGE);
            return;
        }

        booking.setUser(nutritionist);
        booking.setBookDate(date);
        booking.setBookTime(time);
        booking.setHealthGoal(txtGoal.getText().trim());

        if (bookingDAO.updateBooking(booking)) {
            JOptionPane.showMessageDialog(this, "Cập nhật lịch hẹn thành công!");
            new SearchBookingFrm(staff).setVisible(true);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Cập nhật thất bại!");
        }
    }
}
