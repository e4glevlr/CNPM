package com.liquidnutrition.food.view;
import com.liquidnutrition.common.view.ManagerHomeFrm;

import com.liquidnutrition.food.dao.PackageDAO;
import com.liquidnutrition.food.model.Package;
import com.liquidnutrition.customer.model.User;
import com.liquidnutrition.common.util.Money;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

/** Quan ly goi tu van: tim kiem, them, sua, xoa. */
public class PackageManageFrm extends JFrame implements ActionListener {
    private final User user;
    private final PackageDAO packageDAO = new PackageDAO();

    private final JTextField txtKeyword = new JTextField(20);
    private final JButton btnSearch = new JButton("Tìm kiếm");
    private final JButton btnAdd = new JButton("Thêm mới");
    private final JButton btnEdit = new JButton("Sửa");
    private final JButton btnDelete = new JButton("Xóa");
    private final JButton btnBack = new JButton("Quay lại");

    private final String[] cols = {"Mã gói", "Tên gói", "Thời lượng (ngày)", "Giá tiền", "Mô tả"};
    private final DefaultTableModel model = new DefaultTableModel(cols, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private ArrayList<Package> listPackage = new ArrayList<>();

    public PackageManageFrm(User user) {
        super("Quản lý Gói tư vấn dinh dưỡng");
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
        listPackage = packageDAO.searchPackage(keyword);
        model.setRowCount(0);
        for (Package p : listPackage) {
            model.addRow(new Object[]{p.getPackageCode(), p.getName(), p.getMaxDuration(),
                    Money.vnd(p.getPrice()), p.getDescription()});
        }
    }

    private Package selected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một gói tư vấn!");
            return null;
        }
        return listPackage.get(row);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object s = e.getSource();
        if (s == btnSearch) {
            loadData(txtKeyword.getText().trim());
        } else if (s == btnAdd) {
            new PackageInfoFrm(this, null).setVisible(true);
        } else if (s == btnEdit) {
            Package p = selected();
            if (p != null) new PackageInfoFrm(this, p).setVisible(true);
        } else if (s == btnDelete) {
            Package p = selected();
            if (p == null) return;
            int ok = JOptionPane.showConfirmDialog(this, "Xóa gói \"" + p.getName() + "\"?",
                    "Xác nhận", JOptionPane.YES_NO_OPTION);
            if (ok == JOptionPane.YES_OPTION) {
                if (packageDAO.deletePackage(p.getId())) {
                    reload();
                } else {
                    JOptionPane.showMessageDialog(this, "Xóa thất bại (gói đang được sử dụng)!");
                }
            }
        } else if (s == btnBack) {
            new ManagerHomeFrm(user).setVisible(true);
            dispose();
        }
    }

    void reload() {
        loadData(txtKeyword.getText().trim());
    }
}
