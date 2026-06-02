package com.liquidnutrition.booking.view;

import com.liquidnutrition.booking.dao.AssignedMenuDAO;
import com.liquidnutrition.booking.model.AssignedMenu;
import com.liquidnutrition.booking.model.Booking;
import com.liquidnutrition.food.model.Food;
import com.liquidnutrition.booking.model.MenuItem;
import com.liquidnutrition.customer.model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

/**
 * Khong gian lam viec thiet lap thuc don: them mon (qua popup tra cuu), nhap khau phan,
 * tu dong tinh calo, gom vao danh sach tam tren RAM truoc khi luu xuong CSDL.
 */
public class AssignMenuFrm extends JFrame implements ActionListener {
    private final User nutritionist;
    private final Booking booking;
    private final AssignedMenuDAO menuDAO = new AssignedMenuDAO();
    private final ArrayList<MenuItem> tempList = new ArrayList<>();

    private final JButton btnAddFood = new JButton("Thêm món ăn");
    private final JButton btnRemove = new JButton("Xóa món");
    private final JButton btnConfirm = new JButton("Xác nhận lưu thực đơn");
    private final JButton btnBack = new JButton("Quay lại");

    private final String[] cols = {"Mã món", "Tên món", "Số khẩu phần", "Calo/phần", "Calo thực tế"};
    private final DefaultTableModel model = new DefaultTableModel(cols, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private final JLabel lblTotal = new JLabel("Tổng calo: 0");

    public AssignMenuFrm(User nutritionist, Booking booking) {
        super("Thiết lập thực đơn - " + booking.getClient().getFullName());
        this.nutritionist = nutritionist;
        this.booking = booking;

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Khách hàng: " + booking.getClient().getFullName()
                + "  |  Mục tiêu: " + (booking.getHealthGoal() == null ? "" : booking.getHealthGoal())));

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.add(btnAddFood);
        bottom.add(btnRemove);
        bottom.add(lblTotal);
        bottom.add(btnConfirm);
        bottom.add(btnBack);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        for (JButton b : new JButton[]{btnAddFood, btnRemove, btnConfirm, btnBack}) {
            b.addActionListener(this);
        }

        setSize(820, 460);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object s = e.getSource();
        if (s == btnAddFood) {
            addFood();
        } else if (s == btnRemove) {
            int row = table.getSelectedRow();
            if (row >= 0) {
                tempList.remove(row);
                refreshTable();
            }
        } else if (s == btnConfirm) {
            confirm();
        } else if (s == btnBack) {
            new SearchProfileFrm(nutritionist).setVisible(true);
            dispose();
        }
    }

    private void addFood() {
        Food food = new SearchFoodFrm(this).chooseFood();
        if (food == null) return;

        String input = JOptionPane.showInputDialog(this,
                "Nhập số lượng khẩu phần cho \"" + food.getName() + "\":", "1");
        if (input == null) return;
        float qty;
        try {
            qty = Float.parseFloat(input.trim());
            if (qty <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Số khẩu phần phải là số dương!");
            return;
        }

        tempList.add(new MenuItem(food, qty));
        refreshTable();
    }

    private void refreshTable() {
        model.setRowCount(0);
        double total = 0;
        for (MenuItem item : tempList) {
            model.addRow(new Object[]{item.getFood().getFoodCode(), item.getFood().getName(),
                    item.getQuantity(), item.getFood().getCalories(), item.getCurrentCalories()});
            total += item.getCurrentCalories();
        }
        lblTotal.setText(String.format("Tổng calo: %.1f", total));
    }

    private void confirm() {
        if (tempList.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Thực đơn đang trống, vui lòng thêm món ăn!");
            return;
        }
        AssignedMenu menu = new AssignedMenu();
        menu.setBooking(booking);
        menu.setUser(nutritionist);
        for (MenuItem item : tempList) {
            menu.addMenuItem(item);
        }

        if (menuDAO.addAssignedMenu(menu)) {
            JOptionPane.showMessageDialog(this, "Đã lưu thực đơn! Tổng calo: "
                    + String.format("%.1f", menu.getTotalCalories()));
            new SearchProfileFrm(nutritionist).setVisible(true);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Lưu thực đơn thất bại!");
        }
    }
}
