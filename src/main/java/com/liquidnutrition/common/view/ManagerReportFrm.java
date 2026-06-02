package com.liquidnutrition.common.view;
import com.liquidnutrition.report.view.RevenueReportFrm;
import com.liquidnutrition.report.view.TrafficStatFrm;
import com.liquidnutrition.payment.view.PackageReportFrm;

import com.liquidnutrition.customer.model.User;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/** Menu chon loai bao cao thong ke. */
public class ManagerReportFrm extends JFrame implements ActionListener {
    private final User user;
    private final JButton btnBestSelling = new JButton("Thống kê giáo án/gói bán chạy");
    private final JButton btnTraffic = new JButton("Thống kê lượng khách theo khung giờ");
    private final JButton btnRevenue = new JButton("Báo cáo doanh thu theo tháng");
    private final JButton btnBack = new JButton("Quay lại");

    public ManagerReportFrm(User user) {
        super("Xem báo cáo thống kê");
        this.user = user;

        JPanel panel = new JPanel(new GridLayout(5, 1, 8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        JLabel title = new JLabel("CHỌN LOẠI BÁO CÁO");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 15f));
        panel.add(title);
        panel.add(btnBestSelling);
        panel.add(btnTraffic);
        panel.add(btnRevenue);
        panel.add(btnBack);

        for (JButton b : new JButton[]{btnBestSelling, btnTraffic, btnRevenue, btnBack}) {
            b.addActionListener(this);
        }

        add(panel);
        pack();
        setSize(420, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object s = e.getSource();
        if (s == btnBestSelling) {
            new PackageReportFrm(user).setVisible(true);
            dispose();
        } else if (s == btnTraffic) {
            new TrafficStatFrm(user).setVisible(true);
            dispose();
        } else if (s == btnRevenue) {
            new RevenueReportFrm(user).setVisible(true);
            dispose();
        } else if (s == btnBack) {
            new ManagerHomeFrm(user).setVisible(true);
            dispose();
        }
    }
}
