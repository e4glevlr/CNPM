package com.liquidnutrition.food.view;
import com.liquidnutrition.common.view.ManagerHomeFrm;

import com.liquidnutrition.food.dao.FoodDAO;
import com.liquidnutrition.food.model.Food;
import com.liquidnutrition.customer.model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

/** Quan ly danh muc thuc pham: tim kiem, them, sua, xoa. */
public class FoodManageFrm extends JFrame implements ActionListener {
    private final User user;
    private final FoodDAO foodDAO = new FoodDAO();

    private final JTextField txtKeyword = new JTextField(20);
    private final JButton btnSearch = new JButton("Tìm kiếm");
    private final JButton btnAdd = new JButton("Thêm mới");
    private final JButton btnEdit = new JButton("Sửa");
    private final JButton btnDelete = new JButton("Xóa");
    private final JButton btnBack = new JButton("Quay lại");

    private final String[] cols = {"Mã món", "Loại TP", "Tên món", "Calo", "Protein", "Carbs", "Fat", "Fiber"};
    private final DefaultTableModel model = new DefaultTableModel(cols, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private ArrayList<Food> listFood = new ArrayList<>();

    public FoodManageFrm(User user) {
        super("Quản lý danh mục Thực phẩm");
        this.user = user;

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Từ khóa:"));
        top.add(txtKeyword);
        top.add(btnSearch);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.add(btnAdd);
        bottom.add(btnEdit);
        bottom.add(btnDelete);
        bottom.add(btnBack);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        for (JButton b : new JButton[]{btnSearch, btnAdd, btnEdit, btnDelete, btnBack}) {
            b.addActionListener(this);
        }

        setSize(820, 460);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        loadData("");
    }

    private void loadData(String keyword) {
        listFood = foodDAO.searchFood(keyword);
        model.setRowCount(0);
        for (Food f : listFood) {
            model.addRow(new Object[]{f.getFoodCode(), f.getCategory(), f.getName(),
                    f.getCalories(), f.getProtein(), f.getCarbs(), f.getFat(), f.getFiber()});
        }
    }

    private Food selected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một món ăn trong bảng!");
            return null;
        }
        return listFood.get(row);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object s = e.getSource();
        if (s == btnSearch) {
            loadData(txtKeyword.getText().trim());
        } else if (s == btnAdd) {
            new FoodInfoFrm(this, null).setVisible(true);
        } else if (s == btnEdit) {
            Food f = selected();
            if (f != null) new FoodInfoFrm(this, f).setVisible(true);
        } else if (s == btnDelete) {
            Food f = selected();
            if (f == null) return;
            int ok = JOptionPane.showConfirmDialog(this, "Xóa món \"" + f.getName() + "\"?",
                    "Xác nhận", JOptionPane.YES_NO_OPTION);
            if (ok == JOptionPane.YES_OPTION) {
                if (foodDAO.deleteFood(f.getId())) {
                    reload();
                } else {
                    JOptionPane.showMessageDialog(this, "Xóa thất bại!");
                }
            }
        } else if (s == btnBack) {
            new ManagerHomeFrm(user).setVisible(true);
            dispose();
        }
    }

    /** Goi lai sau khi them/sua tu FoodInfoFrm. */
    void reload() {
        loadData(txtKeyword.getText().trim());
    }
}
