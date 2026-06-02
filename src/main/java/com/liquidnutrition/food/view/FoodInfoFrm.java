package com.liquidnutrition.food.view;

import com.liquidnutrition.food.dao.FoodDAO;
import com.liquidnutrition.food.model.Food;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/** Form them/sua thong tin mot mon an (mode ADD khi food == null). */
public class FoodInfoFrm extends JDialog implements ActionListener {
    private final FoodManageFrm parent;
    private final FoodDAO foodDAO = new FoodDAO();
    private final Food currentFood; // null => them moi

    private final JTextField txtCode = new JTextField(15);
    private final JTextField txtCategory = new JTextField(15);
    private final JTextField txtName = new JTextField(15);
    private final JTextField txtDesc = new JTextField(15);
    private final JTextField txtCalories = new JTextField(15);
    private final JTextField txtProtein = new JTextField(15);
    private final JTextField txtCarbs = new JTextField(15);
    private final JTextField txtFat = new JTextField(15);
    private final JTextField txtFiber = new JTextField(15);
    private final JButton btnSave = new JButton("Lưu");
    private final JButton btnCancel = new JButton("Hủy");

    public FoodInfoFrm(FoodManageFrm parent, Food food) {
        super(parent, food == null ? "Thêm món ăn" : "Sửa món ăn", true);
        this.parent = parent;
        this.currentFood = food;

        JPanel form = new JPanel(new GridLayout(9, 2, 6, 6));
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        addRow(form, "Mã món:", txtCode);
        addRow(form, "Loại TP:", txtCategory);
        addRow(form, "Tên món:", txtName);
        addRow(form, "Mô tả:", txtDesc);
        addRow(form, "Calo:", txtCalories);
        addRow(form, "Protein:", txtProtein);
        addRow(form, "Carbs:", txtCarbs);
        addRow(form, "Fat:", txtFat);
        addRow(form, "Fiber:", txtFiber);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(btnSave);
        buttons.add(btnCancel);

        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        if (food != null) {
            txtCode.setText(food.getFoodCode());
            txtCode.setEditable(false); // Ma mon la dinh danh - khoa
            txtCategory.setText(food.getCategory());
            txtName.setText(food.getName());
            txtDesc.setText(food.getDescription());
            txtCalories.setText(String.valueOf(food.getCalories()));
            txtProtein.setText(String.valueOf(food.getProtein()));
            txtCarbs.setText(String.valueOf(food.getCarbs()));
            txtFat.setText(String.valueOf(food.getFat()));
            txtFiber.setText(String.valueOf(food.getFiber()));
        }

        btnSave.addActionListener(this);
        btnCancel.addActionListener(this);
        pack();
        setLocationRelativeTo(parent);
    }

    private void addRow(JPanel p, String label, JComponent field) {
        p.add(new JLabel(label));
        p.add(field);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnCancel) {
            dispose();
            return;
        }
        if (txtCode.getText().trim().isEmpty() || txtName.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Mã món và Tên món không được để trống!");
            return;
        }
        Food f = currentFood == null ? new Food() : currentFood;
        try {
            f.setFoodCode(txtCode.getText().trim());
            f.setCategory(txtCategory.getText().trim());
            f.setName(txtName.getText().trim());
            f.setDescription(txtDesc.getText().trim());
            f.setCalories(parse(txtCalories.getText()));
            f.setProtein(parse(txtProtein.getText()));
            f.setCarbs(parse(txtCarbs.getText()));
            f.setFat(parse(txtFat.getText()));
            f.setFiber(parse(txtFiber.getText()));
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Các chỉ số dinh dưỡng phải là số!");
            return;
        }

        boolean ok = currentFood == null ? foodDAO.addFood(f) : foodDAO.updateFood(f);
        if (ok) {
            JOptionPane.showMessageDialog(this, currentFood == null
                    ? "Thêm thực phẩm thành công!" : "Cập nhật thực phẩm thành công!");
            parent.reload();
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Lỗi hệ thống! Vui lòng thử lại (kiểm tra trùng Mã món).");
        }
    }

    private double parse(String s) {
        s = s.trim();
        return s.isEmpty() ? 0 : Double.parseDouble(s);
    }
}
