package com.liquidnutrition.customer.view;

import com.liquidnutrition.customer.dao.ClientDAO;
import com.liquidnutrition.customer.model.Client;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/** Form them/sua ho so khach hang. */
public class ClientInfoFrm extends JDialog implements ActionListener {
    private final SearchClientFrm parent;
    private final ClientDAO clientDAO = new ClientDAO();
    private final Client current;

    private final JTextField txtName = new JTextField(18);
    private final JTextField txtPhone = new JTextField(18);
    private final JTextField txtEmail = new JTextField(18);
    private final JTextField txtAddress = new JTextField(18);
    private final JTextField txtWeight = new JTextField(18);
    private final JTextField txtHeight = new JTextField(18);
    private final JTextField txtHealth = new JTextField(18);
    private final JButton btnSave = new JButton("Lưu");
    private final JButton btnCancel = new JButton("Hủy");

    public ClientInfoFrm(SearchClientFrm parent, Client client) {
        super(parent, client == null ? "Thêm khách hàng" : "Sửa khách hàng", true);
        this.parent = parent;
        this.current = client;

        JPanel form = new JPanel(new GridLayout(7, 2, 6, 6));
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        form.add(new JLabel("Họ tên:")); form.add(txtName);
        form.add(new JLabel("SĐT:")); form.add(txtPhone);
        form.add(new JLabel("Email:")); form.add(txtEmail);
        form.add(new JLabel("Địa chỉ:")); form.add(txtAddress);
        form.add(new JLabel("Cân nặng (kg):")); form.add(txtWeight);
        form.add(new JLabel("Chiều cao (cm):")); form.add(txtHeight);
        form.add(new JLabel("Bệnh lý / ghi chú:")); form.add(txtHealth);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(btnSave);
        buttons.add(btnCancel);

        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        if (client != null) {
            txtName.setText(client.getFullName());
            txtPhone.setText(client.getPhoneNumber());
            txtEmail.setText(client.getEmail());
            txtAddress.setText(client.getAddress());
            txtWeight.setText(String.valueOf(client.getWeight()));
            txtHeight.setText(String.valueOf(client.getHeight()));
            txtHealth.setText(client.getHealthNote());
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
        if (txtName.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Họ tên không được để trống!");
            return;
        }
        Client c = current == null ? new Client() : current;
        try {
            c.setFullName(txtName.getText().trim());
            c.setPhoneNumber(txtPhone.getText().trim());
            c.setEmail(txtEmail.getText().trim());
            c.setAddress(txtAddress.getText().trim());
            c.setWeight(parseFloat(txtWeight.getText()));
            c.setHeight(parseFloat(txtHeight.getText()));
            c.setHealthNote(txtHealth.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Cân nặng và Chiều cao phải là số!");
            return;
        }

        boolean ok = current == null ? clientDAO.addClient(c) : clientDAO.updateClient(c);
        if (ok) {
            JOptionPane.showMessageDialog(this, current == null
                    ? "Thêm khách hàng thành công!" : "Cập nhật hồ sơ thành công!");
            parent.reload();
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Thao tác thất bại!");
        }
    }

    private float parseFloat(String s) {
        s = s.trim();
        return s.isEmpty() ? 0 : Float.parseFloat(s);
    }
}
