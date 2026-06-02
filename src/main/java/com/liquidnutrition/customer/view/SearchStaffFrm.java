package com.liquidnutrition.customer.view;
import com.liquidnutrition.common.view.ManagerHomeFrm;

import com.liquidnutrition.customer.dao.UserDAO;
import com.liquidnutrition.customer.model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

/** Quan ly nhan vien: tim kiem, them, sua, xoa. */
public class SearchStaffFrm extends JFrame implements ActionListener {
    private final User manager;
    private final UserDAO userDAO = new UserDAO();

    private final JTextField txtKeyword = new JTextField(20);
    private final JButton btnSearch = new JButton("Tìm kiếm");
    private final JButton btnAdd = new JButton("Thêm mới");
    private final JButton btnEdit = new JButton("Sửa");
    private final JButton btnDelete = new JButton("Xóa");
    private final JButton btnBack = new JButton("Quay lại");

    private final String[] cols = {"ID", "Tài khoản", "Họ tên", "Vai trò", "SĐT", "Email", "Ghi chú"};
    private final DefaultTableModel model = new DefaultTableModel(cols, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private ArrayList<User> listStaff = new ArrayList<>();

    public SearchStaffFrm(User manager) {
        super("Quản lý Nhân viên");
        this.manager = manager;

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Tên / vai trò:"));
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

        setSize(880, 460);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        loadData("");
    }

    private void loadData(String keyword) {
        listStaff = userDAO.searchStaff(keyword);
        model.setRowCount(0);
        for (User u : listStaff) {
            model.addRow(new Object[]{u.getId(), u.getUsername(), u.getFullName(), u.getRole(),
                    u.getPhoneNumber(), u.getEmail(), u.getNote()});
        }
    }

    private User selected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một nhân viên!");
            return null;
        }
        return listStaff.get(row);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object s = e.getSource();
        if (s == btnSearch) {
            loadData(txtKeyword.getText().trim());
        } else if (s == btnAdd) {
            new StaffInfoFrm(this, null).setVisible(true);
        } else if (s == btnEdit) {
            User u = selected();
            if (u != null) new StaffInfoFrm(this, u).setVisible(true);
        } else if (s == btnDelete) {
            User u = selected();
            if (u == null) return;
            if (u.getId() == manager.getId()) {
                JOptionPane.showMessageDialog(this, "Không thể xóa tài khoản đang đăng nhập!");
                return;
            }
            int ok = JOptionPane.showConfirmDialog(this, "Xóa nhân viên \"" + u.getFullName() + "\"?",
                    "Xác nhận", JOptionPane.YES_NO_OPTION);
            if (ok == JOptionPane.YES_OPTION) {
                if (userDAO.deleteStaff(u.getId())) {
                    reload();
                } else {
                    JOptionPane.showMessageDialog(this, "Xóa thất bại (nhân viên đang có ràng buộc dữ liệu)!");
                }
            }
        } else if (s == btnBack) {
            new ManagerHomeFrm(manager).setVisible(true);
            dispose();
        }
    }

    void reload() {
        loadData(txtKeyword.getText().trim());
    }
}
