package com.liquidnutrition.common.view;
import com.liquidnutrition.booking.view.SearchProfileFrm;

import com.liquidnutrition.customer.model.User;
import com.liquidnutrition.common.view.LoginFrm;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/** Man hinh chinh cua Chuyen gia dinh duong (Nutritionist). */
public class NutritionistHomeFrm extends JFrame implements ActionListener {
    private final User user;
    private final JButton btnAssign = new JButton("Thiết lập thực đơn");
    private final JButton btnLogout = new JButton("Đăng xuất");

    public NutritionistHomeFrm(User user) {
        super("Liquid Nutrition - Trang chủ Chuyên gia");
        this.user = user;

        JPanel panel = new JPanel(new GridLayout(3, 1, 8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        JLabel welcome = new JLabel("Xin chào, " + user.getFullName() + " (Chuyên gia)");
        welcome.setFont(welcome.getFont().deriveFont(Font.BOLD, 16f));
        panel.add(welcome);
        panel.add(btnAssign);
        panel.add(btnLogout);

        btnAssign.addActionListener(this);
        btnLogout.addActionListener(this);

        add(panel);
        pack();
        setSize(360, 220);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnAssign) {
            open(new SearchProfileFrm(user));
        } else {
            open(new LoginFrm());
        }
    }

    private void open(JFrame frame) {
        frame.setVisible(true);
        dispose();
    }
}
