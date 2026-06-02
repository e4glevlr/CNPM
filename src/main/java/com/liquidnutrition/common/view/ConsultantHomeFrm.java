package com.liquidnutrition.common.view;
import com.liquidnutrition.payment.view.PaymentListFrm;
import com.liquidnutrition.booking.view.SearchBookingFrm;
import com.liquidnutrition.booking.view.BookSessionFrm;

import com.liquidnutrition.customer.model.User;
import com.liquidnutrition.common.view.LoginFrm;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/** Man hinh chinh cua Nhan vien tu van (Consultant). */
public class ConsultantHomeFrm extends JFrame implements ActionListener {
    private final User user;
    private final JButton btnBook = new JButton("Nhận đặt lịch tư vấn");
    private final JButton btnEdit = new JButton("Sửa thông tin đặt lịch");
    private final JButton btnPayment = new JButton("Thanh toán hóa đơn");
    private final JButton btnLogout = new JButton("Đăng xuất");

    public ConsultantHomeFrm(User user) {
        super("Liquid Nutrition - Trang chủ Tư vấn");
        this.user = user;

        JPanel panel = new JPanel(new GridLayout(5, 1, 8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        JLabel welcome = new JLabel("Xin chào, " + user.getFullName() + " (Tư vấn)");
        welcome.setFont(welcome.getFont().deriveFont(Font.BOLD, 16f));
        panel.add(welcome);
        panel.add(btnBook);
        panel.add(btnEdit);
        panel.add(btnPayment);
        panel.add(btnLogout);

        for (JButton b : new JButton[]{btnBook, btnEdit, btnPayment, btnLogout}) {
            b.addActionListener(this);
        }

        add(panel);
        pack();
        setSize(360, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object s = e.getSource();
        if (s == btnBook) {
            open(new BookSessionFrm(user));
        } else if (s == btnEdit) {
            open(new SearchBookingFrm(user));
        } else if (s == btnPayment) {
            open(new PaymentListFrm(user));
        } else if (s == btnLogout) {
            open(new LoginFrm());
        }
    }

    private void open(JFrame frame) {
        frame.setVisible(true);
        dispose();
    }
}
