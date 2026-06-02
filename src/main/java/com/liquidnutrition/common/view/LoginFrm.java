package com.liquidnutrition.common.view;

import com.liquidnutrition.customer.dao.UserDAO;
import com.liquidnutrition.customer.model.User;
import com.liquidnutrition.common.view.ConsultantHomeFrm;
import com.liquidnutrition.common.view.ManagerHomeFrm;
import com.liquidnutrition.common.view.NutritionistHomeFrm;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/** Man hinh dang nhap. Dieu huong toi Home tuong ung theo vai tro (role). */
public class LoginFrm extends JFrame implements ActionListener {
    private final JTextField txtUsername = new JTextField(16);
    private final JPasswordField txtPassword = new JPasswordField(16);
    private final JButton btnLogin = new JButton("Đăng nhập");

    public LoginFrm() {
        super("Liquid Nutrition - Đăng nhập");
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 6, 6, 6);
        g.anchor = GridBagConstraints.WEST;

        JLabel title = new JLabel("LIQUID NUTRITION");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));
        g.gridx = 0; g.gridy = 0; g.gridwidth = 2; panel.add(title, g);
        g.gridwidth = 1;

        g.gridx = 0; g.gridy = 1; panel.add(new JLabel("Tên đăng nhập:"), g);
        g.gridx = 1; panel.add(txtUsername, g);
        g.gridx = 0; g.gridy = 2; panel.add(new JLabel("Mật khẩu:"), g);
        g.gridx = 1; panel.add(txtPassword, g);
        g.gridx = 1; g.gridy = 3; panel.add(btnLogin, g);

        btnLogin.addActionListener(this);
        getRootPane().setDefaultButton(btnLogin);

        add(panel);
        pack();
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ tài khoản và mật khẩu!");
            return;
        }

        User user = new User(username, password);
        if (!new UserDAO().checkLogin(user)) {
            JOptionPane.showMessageDialog(this, "Sai tài khoản hoặc mật khẩu!",
                    "Lỗi đăng nhập", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JFrame home = switch (user.getRole()) {
            case User.ROLE_MANAGER -> new ManagerHomeFrm(user);
            case User.ROLE_CONSULTANT -> new ConsultantHomeFrm(user);
            case User.ROLE_NUTRITIONIST -> new NutritionistHomeFrm(user);
            default -> null;
        };

        if (home == null) {
            JOptionPane.showMessageDialog(this, "Vai trò không hợp lệ: " + user.getRole());
            return;
        }
        home.setVisible(true);
        dispose();
    }
}
