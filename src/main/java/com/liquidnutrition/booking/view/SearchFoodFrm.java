package com.liquidnutrition.booking.view;

import com.liquidnutrition.food.dao.FoodDAO;
import com.liquidnutrition.food.model.Food;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

/** Popup tra cuu thu vien thuc pham; tra ve mon an duoc chon cho AssignMenuFrm. */
public class SearchFoodFrm extends JDialog implements ActionListener {
    private final FoodDAO foodDAO = new FoodDAO();

    private final JTextField txtKeyword = new JTextField(18);
    private final JButton btnSearch = new JButton("Tìm");
    private final JButton btnChoose = new JButton("Chọn món này");

    private final String[] cols = {"Mã món", "Loại", "Tên món", "Calo/khẩu phần", "Protein", "Carbs", "Fat", "Fiber"};
    private final DefaultTableModel model = new DefaultTableModel(cols, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private ArrayList<Food> foods = new ArrayList<>();

    private Food selectedFood; // ket qua tra ve

    public SearchFoodFrm(Window parent) {
        super(parent, "Tra cứu thực phẩm", ModalityType.APPLICATION_MODAL);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Tên món:"));
        top.add(txtKeyword);
        top.add(btnSearch);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.add(btnChoose);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        btnSearch.addActionListener(this);
        btnChoose.addActionListener(this);

        setSize(760, 360);
        setLocationRelativeTo(parent);
        load("");
    }

    private void load(String keyword) {
        foods = foodDAO.searchFood(keyword);
        model.setRowCount(0);
        for (Food f : foods) {
            model.addRow(new Object[]{f.getFoodCode(), f.getCategory(), f.getName(),
                    f.getCalories(), f.getProtein(), f.getCarbs(), f.getFat(), f.getFiber()});
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnSearch) {
            load(txtKeyword.getText().trim());
        } else {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn một món ăn!");
                return;
            }
            selectedFood = foods.get(row);
            dispose();
        }
    }

    /** Mo popup va tra ve mon an duoc chon (null neu khong chon). */
    public Food chooseFood() {
        setVisible(true);
        return selectedFood;
    }
}
