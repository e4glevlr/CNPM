package com.liquidnutrition.common.view;
import com.liquidnutrition.customer.view.SearchStaffFrm;
import com.liquidnutrition.customer.view.SearchClientFrm;
import com.liquidnutrition.food.view.PackageManageFrm;
import com.liquidnutrition.food.view.FoodManageFrm;

import com.liquidnutrition.customer.model.User;
import com.liquidnutrition.common.view.LoginFrm;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/** Man hinh chinh cua Nguoi quan ly (Manager). */
public class ManagerHomeFrm extends JFrame implements ActionListener {
    private final User user;
    private final JButton btnFood = new JButton("Quản lý món ăn");
    private final JButton btnPackage = new JButton("Quản lý gói tư vấn");
    private final JButton btnClient = new JButton("Quản lý khách hàng");
    private final JButton btnStaff = new JButton("Quản lý nhân viên");
    private final JButton btnReport = new JButton("Xem báo cáo thống kê");
    private final JButton btnLogout = new JButton("Đăng xuất");

    public ManagerHomeFrm(User user) {
        super("Liquid Nutrition - Trang chủ Quản lý");
        this.user = user;

        JPanel panel = new JPanel(new GridLayout(7, 1, 8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        JLabel welcome = new JLabel("Xin chào, " + user.getFullName() + " (Quản lý)");
        welcome.setFont(welcome.getFont().deriveFont(Font.BOLD, 16f));
        panel.add(welcome);
        panel.add(btnFood);
        panel.add(btnPackage);
        panel.add(btnClient);
        panel.add(btnStaff);
        panel.add(btnReport);
        panel.add(btnLogout);

        for (JButton b : new JButton[]{btnFood, btnPackage, btnClient, btnStaff, btnReport, btnLogout}) {
            b.addActionListener(this);
        }

        add(panel);
        pack();
        setSize(360, 360);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object s = e.getSource();
        if (s == btnFood) {
            open(new FoodManageFrm(user));
        } else if (s == btnPackage) {
            open(new PackageManageFrm(user));
        } else if (s == btnClient) {
            open(new SearchClientFrm(user));
        } else if (s == btnStaff) {
            open(new SearchStaffFrm(user));
        } else if (s == btnReport) {
            open(new ManagerReportFrm(user));
        } else if (s == btnLogout) {
            open(new LoginFrm());
        }
    }

    private void open(JFrame frame) {
        frame.setVisible(true);
        dispose();
    }
}
