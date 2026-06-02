package com.liquidnutrition.food.view;

import com.liquidnutrition.food.dao.PackageDAO;
import com.liquidnutrition.food.model.Package;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/** Form them/sua goi tu van (mode ADD khi pkg == null). */
public class PackageInfoFrm extends JDialog implements ActionListener {
    private final PackageManageFrm parent;
    private final PackageDAO packageDAO = new PackageDAO();
    private final Package currentPackage;

    private final JTextField txtCode = new JTextField(15);
    private final JTextField txtName = new JTextField(15);
    private final JTextField txtDuration = new JTextField(15);
    private final JTextField txtPrice = new JTextField(15);
    private final JTextField txtDesc = new JTextField(15);
    private final JButton btnSave = new JButton("Lưu");
    private final JButton btnCancel = new JButton("Hủy");

    public PackageInfoFrm(PackageManageFrm parent, Package pkg) {
        super(parent, pkg == null ? "Thêm gói tư vấn" : "Sửa gói tư vấn", true);
        this.parent = parent;
        this.currentPackage = pkg;

        JPanel form = new JPanel(new GridLayout(5, 2, 6, 6));
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        form.add(new JLabel("Mã gói:")); form.add(txtCode);
        form.add(new JLabel("Tên gói:")); form.add(txtName);
        form.add(new JLabel("Thời lượng (ngày):")); form.add(txtDuration);
        form.add(new JLabel("Giá tiền (VND):")); form.add(txtPrice);
        form.add(new JLabel("Mô tả:")); form.add(txtDesc);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(btnSave);
        buttons.add(btnCancel);

        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        if (pkg != null) {
            txtCode.setText(pkg.getPackageCode());
            txtCode.setEditable(false);
            txtName.setText(pkg.getName());
            txtDuration.setText(String.valueOf(pkg.getMaxDuration()));
            txtPrice.setText(String.valueOf(pkg.getPrice()));
            txtDesc.setText(pkg.getDescription());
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
        if (txtCode.getText().trim().isEmpty() || txtName.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Mã gói và Tên gói không được để trống!");
            return;
        }
        Package p = currentPackage == null ? new Package() : currentPackage;
        try {
            p.setPackageCode(txtCode.getText().trim());
            p.setName(txtName.getText().trim());
            p.setMaxDuration(txtDuration.getText().trim().isEmpty() ? 0 : Integer.parseInt(txtDuration.getText().trim()));
            p.setPrice(txtPrice.getText().trim().isEmpty() ? 0 : Double.parseDouble(txtPrice.getText().trim()));
            p.setDescription(txtDesc.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Thời lượng và Giá tiền phải là số!");
            return;
        }

        boolean ok = currentPackage == null ? packageDAO.addPackage(p) : packageDAO.updatePackage(p);
        if (ok) {
            JOptionPane.showMessageDialog(this, currentPackage == null
                    ? "Thêm gói tư vấn thành công!" : "Cập nhật gói tư vấn thành công!");
            parent.reload();
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Lỗi hệ thống! Vui lòng thử lại (kiểm tra trùng Mã gói).");
        }
    }
}
