package com.liquidnutrition.customer.view;

import com.liquidnutrition.customer.dao.UserDAO;
import com.liquidnutrition.customer.model.User;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/** Form them/sua nhan vien. Khi them moi: nhap username (kiem tra trung), mat khau mac dinh 123456. */
public class StaffInfoFrm extends JDialog implements ActionListener {
    private final SearchStaffFrm parent;
    private final UserDAO userDAO = new UserDAO();
    private final User current;

    private final JTextField txtUsername = new JTextField(16);
    private final JTextField txtFullName = new JTextField(16);
    private final JComboBox<String> cbRole = new JComboBox<>(
            new String[]{User.ROLE_MANAGER, User.ROLE_CONSULTANT, User.ROLE_NUTRITIONIST});
    private final JTextField txtPhone = new JTextField(16);
    private final JTextField txtEmail = new JTextField(16);
    private final JTextField txtNote = new JTextField(16);
    private final JButton btnSave = new JButton("Lưu");
    private final JButton btnCancel = new JButton("Hủy");

    public StaffInfoFrm(SearchStaffFrm parent, User staff) {
        super(parent, staff == null ? "Thêm nhân viên" : "Sửa nhân viên", true);
        this.parent = parent;
        this.current = staff;

        JPanel form = new JPanel(new GridLayout(6, 2, 6, 6));
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        form.add(new JLabel("Tài khoản:")); form.add(txtUsername);
        form.add(new JLabel("Họ tên:")); form.add(txtFullName);
        form.add(new JLabel("Vai trò:")); form.add(cbRole);
        form.add(new JLabel("SĐT:")); form.add(txtPhone);
        form.add(new JLabel("Email:")); form.add(txtEmail);
        form.add(new JLabel("Ghi chú:")); form.add(txtNote);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(btnSave);
        buttons.add(btnCancel);

        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        if (staff != null) {
            txtUsername.setText(staff.getUsername());
            txtUsername.setEditable(false); // tai khoan la dinh danh - khoa khi sua
            txtFullName.setText(staff.getFullName());
            cbRole.setSelectedItem(staff.getRole());
            txtPhone.setText(staff.getPhoneNumber());
            txtEmail.setText(staff.getEmail());
            txtNote.setText(staff.getNote());
        }

        btnSave.addActionListener(this);
        btnCancel.addActionListener(this);
        pack();
        setLocationRelativeTo(parent);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnCancel) {
            dispose();
            return;
        }
        if (txtUsername.getText().trim().isEmpty() || txtFullName.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tài khoản và Họ tên không được để trống!");
            return;
        }

        if (current == null) {
            String username = txtUsername.getText().trim();
            if (userDAO.isUsernameExists(username)) {
                JOptionPane.showMessageDialog(this, "Tài khoản đã tồn tại, vui lòng chọn tên khác!");
                return;
            }
            User u = new User();
            u.setUsername(username);
            u.setPassword("123456");
            fill(u);
            if (userDAO.addStaff(u)) {
                JOptionPane.showMessageDialog(this, "Thêm nhân viên thành công! Mật khẩu mặc định: 123456");
                parent.reload();
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Thêm thất bại!");
            }
        } else {
            fill(current);
            if (userDAO.updateStaff(current)) {
                JOptionPane.showMessageDialog(this, "Cập nhật nhân viên thành công!");
                parent.reload();
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Cập nhật thất bại!");
            }
        }
    }

    private void fill(User u) {
        u.setFullName(txtFullName.getText().trim());
        u.setRole((String) cbRole.getSelectedItem());
        u.setPhoneNumber(txtPhone.getText().trim());
        u.setEmail(txtEmail.getText().trim());
        u.setNote(txtNote.getText().trim());
    }
}
